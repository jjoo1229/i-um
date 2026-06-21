package com.ium.api.museum;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

@Component
class KcisaCollectionClient {
    private static final String REQUEST_PATH = "/openapi/API_CPM_003/request";
    private static final int MAX_ATTEMPTS = 3;

    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String serviceKey;

    KcisaCollectionClient(
            @Value("${app.museum.kcisa.base-url:https://api.kcisa.kr}") String baseUrl,
            @Value("${app.museum.kcisa.service-key:}") String serviceKey
    ) {
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.baseUrl = baseUrl;
        this.serviceKey = serviceKey;
    }

    KcisaCollectionResponse fetch(int pageNo, int numOfRows) {
        if (!StringUtils.hasText(serviceKey)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "KCISA_SERVICE_KEY is not configured");
        }

        String body = request(pageNo, numOfRows);
        KcisaCollectionResponse response = parse(body);
        if (!response.isSuccess()) {
            String message = response.header() == null ? "unknown" : response.header().resultMsg();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "KCISA request failed: " + message);
        }
        return response;
    }

    private String request(int pageNo, int numOfRows) {
        String url = "%s%s?serviceKey=%s&numOfRows=%d&pageNo=%d".formatted(
                baseUrl,
                REQUEST_PATH,
                URLEncoder.encode(serviceKey, StandardCharsets.UTF_8),
                numOfRows,
                pageNo
        );
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10_000);
                connection.setReadTimeout(30_000);
                connection.setRequestProperty("accept", "application/json");
                connection.setRequestProperty("User-Agent", "curl/8.7.1");

                int statusCode = connection.getResponseCode();
                String body = readBody(statusCode >= 200 && statusCode < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream());
                if (statusCode >= 200 && statusCode < 300) {
                    return body;
                }
                if (statusCode == 504 && attempt < MAX_ATTEMPTS) {
                    sleepBeforeRetry(attempt);
                    continue;
                }
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "KCISA request failed: HTTP %d %s".formatted(statusCode, preview(body))
                );
            } catch (IOException exception) {
                lastException = exception;
                if (attempt < MAX_ATTEMPTS) {
                    sleepBeforeRetry(attempt);
                    continue;
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "KCISA request failed: " + lastException.getMessage(), lastException);
    }

    private KcisaCollectionResponse parse(String body) {
        String trimmed = body == null ? "" : body.stripLeading();
        if (trimmed.startsWith("{")) {
            return parseJson(trimmed);
        }
        return parseXml(body);
    }

    private KcisaCollectionResponse parseJson(String json) {
        try {
            KcisaCollectionEnvelope envelope = objectMapper.readValue(json, KcisaCollectionEnvelope.class);
            if (envelope.response() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "KCISA JSON response was empty. Body preview: " + preview(json));
            }
            return envelope.response();
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "KCISA JSON parsing failed: %s. Body preview: %s".formatted(exception.getOriginalMessage(), preview(json)),
                    exception
            );
        }
    }

    private KcisaCollectionResponse parseXml(String xml) {
        String sanitizedXml = sanitizeXml(xml);
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Element root = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(sanitizedXml.getBytes(StandardCharsets.UTF_8)))
                    .getDocumentElement();

            KcisaCollectionResponse.Header header = new KcisaCollectionResponse.Header(
                    text(root, "resultCode"),
                    text(root, "resultMsg")
            );
            KcisaCollectionResponse.Body body = new KcisaCollectionResponse.Body(
                    new KcisaCollectionResponse.Items(items(root)),
                    text(root, "numOfRows"),
                    text(root, "pageNo"),
                    text(root, "totalCount")
            );
            return new KcisaCollectionResponse(header, body);
        } catch (ParserConfigurationException | SAXException | IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "KCISA response parsing failed: %s. Body preview: %s".formatted(exception.getMessage(), preview(xml)),
                    exception
            );
        }
    }

    private String sanitizeXml(String body) {
        int responseStart = body == null ? -1 : body.indexOf("<response");
        if (responseStart < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "KCISA response did not contain XML response. Body preview: " + preview(body));
        }
        return body.substring(responseStart);
    }

    private List<KcisaCollectionResponse.Item> items(Element root) {
        NodeList nodes = root.getElementsByTagName("item");
        List<KcisaCollectionResponse.Item> items = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element item = (Element) nodes.item(i);
            items.add(new KcisaCollectionResponse.Item(
                    text(item, "title"),
                    text(item, "issuedDate"),
                    text(item, "sizing"),
                    text(item, "description"),
                    text(item, "artist"),
                    text(item, "url"),
                    text(item, "collectedDate"),
                    text(item, "localId"),
                    text(item, "regDt"),
                    text(item, "subDescription")
            ));
        }
        return items;
    }

    private String text(Element element, String tagName) {
        NodeList nodes = element.getElementsByTagName(tagName);
        if (nodes.getLength() == 0 || nodes.item(0).getTextContent() == null) {
            return null;
        }
        return nodes.item(0).getTextContent().trim();
    }

    private String preview(String body) {
        if (!StringUtils.hasText(body)) {
            return "[no body]";
        }
        String compact = body.replaceAll("\\s+", " ").trim();
        return compact.length() > 200 ? compact.substring(0, 200) + "..." : compact;
    }

    private String readBody(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        try (stream) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(attempt * 500L);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "KCISA retry was interrupted", exception);
        }
    }

    private record KcisaCollectionEnvelope(KcisaCollectionResponse response) {
    }
}
