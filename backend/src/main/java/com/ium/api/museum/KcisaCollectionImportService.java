package com.ium.api.museum;

import com.ium.api.artwork.Artist;
import com.ium.api.artwork.ArtistRepository;
import com.ium.api.artwork.Artwork;
import com.ium.api.artwork.ArtworkRepository;
import com.ium.api.exhibition.Exhibition;
import com.ium.api.exhibition.ExhibitionRepository;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

@Service
class KcisaCollectionImportService {
    private static final Logger log = LoggerFactory.getLogger(KcisaCollectionImportService.class);
    private static final String SOURCE = "KCISA_CPM_003";
    private static final String COLLECTION_EXHIBITION_ID = "national-museum-collection";
    private static final String UNKNOWN_ARTIST_ID = "unknown-artist";
    private static final Pattern IMAGE_FILE_PATTERN = Pattern.compile("이미지파일명:([^,]+)");
    private static final Pattern RELIC_IMAGE_PATTERN = Pattern.compile(
            "[\"'](?<path>/relic_image/[^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");

    private final KcisaCollectionClient client;
    private final ArtworkRepository artworks;
    private final ArtistRepository artists;
    private final ExhibitionRepository exhibitions;

    KcisaCollectionImportService(
            KcisaCollectionClient client,
            ArtworkRepository artworks,
            ArtistRepository artists,
            ExhibitionRepository exhibitions
    ) {
        this.client = client;
        this.artworks = artworks;
        this.artists = artists;
        this.exhibitions = exhibitions;
    }

    @Transactional
    ImportResult importPage(int pageNo, int numOfRows) {
        KcisaCollectionResponse response = client.fetch(pageNo, numOfRows);
        Exhibition collection = ensureCollectionExhibition();
        List<String> importedArtworkIds = new ArrayList<>();
        List<String> imageMissingArtworkIds = new ArrayList<>();
        int imageResolvedCount = 0;

        for (KcisaCollectionResponse.Item item : response.items()) {
            String externalId = externalId(item);
            Artist artist = ensureArtist(item.artist());
            DetailMetadata detailMetadata = detailMetadata(item);
            String artworkId = artworkId(externalId);
            if (StringUtils.hasText(detailMetadata.imageUrl())) {
                imageResolvedCount++;
            } else if (StringUtils.hasText(imageFileName(item.subDescription()))) {
                imageMissingArtworkIds.add(artworkId);
            }
            Artwork artwork = artworks.findBySourceAndExternalId(SOURCE, externalId)
                    .orElseGet(() -> new Artwork(
                            artworkId,
                            title(item),
                            yearLabel(item),
                            material(item, detailMetadata),
                            detailMetadata.imageUrl(),
                            summary(item),
                            artist,
                            collection,
                            SOURCE,
                            externalId,
                            blankToNull(item.url()),
                            sizing(item, detailMetadata),
                            englishTitle(item),
                            firstText(hanjaTitle(item), detailMetadata.alternateTitle()),
                            detailMetadata.period(),
                            detailMetadata.materialDetail(),
                            detailMetadata.category(),
                            detailMetadata.excavationPlace(),
                            originalMetadata(item)
                    ));

            artwork.updateImportedData(
                    title(item),
                    yearLabel(item),
                    material(item, detailMetadata),
                    detailMetadata.imageUrl(),
                    summary(item),
                    artist,
                    collection,
                    blankToNull(item.url()),
                    sizing(item, detailMetadata),
                    englishTitle(item),
                    firstText(hanjaTitle(item), detailMetadata.alternateTitle()),
                    detailMetadata.period(),
                    detailMetadata.materialDetail(),
                    detailMetadata.category(),
                    detailMetadata.excavationPlace(),
                    originalMetadata(item)
            );
            importedArtworkIds.add(artworks.save(artwork).getId());
        }

        return new ImportResult(
                pageNo,
                numOfRows,
                response.body() == null ? null : response.body().totalCount(),
                importedArtworkIds.size(),
                importedArtworkIds,
                imageResolvedCount,
                imageMissingArtworkIds
        );
    }

    @Transactional
    MetadataBackfillResult backfillVisitorMetadata(int limit) {
        List<Artwork> targets = artworks.findAll().stream()
                .filter(artwork -> SOURCE.equals(artwork.getSource()))
                .filter(artwork -> StringUtils.hasText(artwork.getSourceUrl()))
                .filter(this::needsVisitorMetadata)
                .limit(limit)
                .toList();

        List<String> updatedArtworkIds = new ArrayList<>();
        for (Artwork artwork : targets) {
            DetailMetadata detailMetadata = detailMetadata(artwork.getSourceUrl(), imageFileName(artwork.getOriginalMetadata()));
            if (detailMetadata.isEmpty() && !StringUtils.hasText(englishTitle(artwork.getOriginalMetadata()))) {
                continue;
            }
            artwork.updateVisitorMetadata(
                    firstText(detailMetadata.materialDetail(), artwork.getMaterial()),
                    firstText(detailMetadata.imageUrl(), artwork.getImageUrl()),
                    firstText(detailMetadata.sizing(), artwork.getSizing()),
                    englishTitle(artwork.getOriginalMetadata()),
                    firstText(hanjaTitle(artwork.getOriginalMetadata()), detailMetadata.alternateTitle()),
                    detailMetadata.period(),
                    detailMetadata.materialDetail(),
                    detailMetadata.category(),
                    detailMetadata.excavationPlace()
            );
            updatedArtworkIds.add(artworks.save(artwork).getId());
        }

        return new MetadataBackfillResult(targets.size(), updatedArtworkIds.size(), updatedArtworkIds);
    }

    private boolean needsVisitorMetadata(Artwork artwork) {
        return !StringUtils.hasText(artwork.getEnglishTitle())
                || !StringUtils.hasText(artwork.getPeriod())
                || !StringUtils.hasText(artwork.getMaterialDetail())
                || !StringUtils.hasText(artwork.getCategory())
                || !StringUtils.hasText(artwork.getImageUrl());
    }

    private Exhibition ensureCollectionExhibition() {
        return exhibitions.findById(COLLECTION_EXHIBITION_ID)
                .orElseGet(() -> exhibitions.save(new Exhibition(
                        COLLECTION_EXHIBITION_ID,
                        "국립중앙박물관 소장품",
                        "국립중앙박물관",
                        LocalDate.of(1900, 1, 1),
                        LocalDate.of(2099, 12, 31),
                        false
                )));
    }

    private Artist ensureArtist(String rawName) {
        String name = StringUtils.hasText(rawName) ? rawName.trim() : "작가 미상";
        String id = "작가 미상".equals(name) ? UNKNOWN_ARTIST_ID : "kcisa-artist-" + stableId(name);
        return artists.findById(id)
                .orElseGet(() -> artists.save(new Artist(id, name, null)));
    }

    private String externalId(KcisaCollectionResponse.Item item) {
        if (StringUtils.hasText(item.localId())) {
            return item.localId().trim();
        }
        return stableId(title(item) + "|" + blankToEmpty(item.url()));
    }

    private String artworkId(String externalId) {
        return "kcisa-cpm-003-" + externalId.replaceAll("[^A-Za-z0-9_-]", "-");
    }

    private String title(KcisaCollectionResponse.Item item) {
        return StringUtils.hasText(item.title()) ? item.title().trim() : "제목 없음";
    }

    private String yearLabel(KcisaCollectionResponse.Item item) {
        return blankToNull(item.issuedDate());
    }

    private String material(KcisaCollectionResponse.Item item, DetailMetadata detailMetadata) {
        if (StringUtils.hasText(detailMetadata.materialDetail())) {
            return detailMetadata.materialDetail();
        }
        return blankToNull(item.sizing());
    }

    private String sizing(KcisaCollectionResponse.Item item, DetailMetadata detailMetadata) {
        if (StringUtils.hasText(detailMetadata.sizing())) {
            return detailMetadata.sizing();
        }
        return blankToNull(item.sizing());
    }

    private String summary(KcisaCollectionResponse.Item item) {
        if (StringUtils.hasText(item.description())) {
            return item.description().trim();
        }
        if (StringUtils.hasText(item.subDescription())) {
            return item.subDescription().trim();
        }
        return title(item);
    }

    private DetailMetadata detailMetadata(KcisaCollectionResponse.Item item) {
        if (!StringUtils.hasText(item.url())) {
            return DetailMetadata.empty();
        }

        return detailMetadata(item.url(), imageFileName(item.subDescription()));
    }

    private DetailMetadata detailMetadata(String sourceUrl, String imageFileName) {
        if (!StringUtils.hasText(sourceUrl)) {
            return DetailMetadata.empty();
        }

        String detailHtml = fetchDetailHtml(sourceUrl);
        if (!StringUtils.hasText(detailHtml)) {
            log.warn("KCISA detail metadata lookup skipped because detail HTML was empty. sourceUrl={}", sourceUrl);
            return DetailMetadata.empty();
        }

        return new DetailMetadata(
                imageUrl(imageFileName, detailHtml, sourceUrl),
                detailValue(detailHtml, "다른명칭"),
                detailValue(detailHtml, "국적/시대"),
                detailValue(detailHtml, "출토지"),
                detailValue(detailHtml, "재질"),
                detailValue(detailHtml, "분류"),
                detailValue(detailHtml, "크기")
        );
    }

    private String imageUrl(KcisaCollectionResponse.Item item, String detailHtml) {
        return imageUrl(imageFileName(item.subDescription()), detailHtml, item.url());
    }

    private String imageUrl(String imageFileName, String detailHtml, String sourceUrl) {
        if (!StringUtils.hasText(imageFileName)) {
            return null;
        }

        String normalizedImageFileName = imageFileName.replaceAll("\\s+", "");
        Matcher matcher = RELIC_IMAGE_PATTERN.matcher(detailHtml);
        while (matcher.find()) {
            String path = matcher.group("path")
                    .replace("&amp;", "&")
                    .replace("/relic_image//", "/relic_image/");
            String comparablePath = path.replaceAll("\\s+", "");
            if (comparablePath.endsWith(normalizedImageFileName)) {
                return "https://www.museum.go.kr" + path.replace(" ", "%20");
            }
        }
        log.warn("KCISA image lookup failed. imageFileName={}, sourceUrl={}", imageFileName, sourceUrl);
        return null;
    }

    private String imageFileName(String subDescription) {
        if (!StringUtils.hasText(subDescription)) {
            return null;
        }
        Matcher matcher = IMAGE_FILE_PATTERN.matcher(subDescription);
        return matcher.find() ? matcher.group(1).trim().replaceAll("\\s+", "") : null;
    }

    private String englishTitle(KcisaCollectionResponse.Item item) {
        return subDescriptionValue(item.subDescription(), "유물영문명");
    }

    private String englishTitle(String metadata) {
        return subDescriptionValue(metadata, "유물영문명");
    }

    private String hanjaTitle(KcisaCollectionResponse.Item item) {
        return subDescriptionValue(item.subDescription(), "유물한자명");
    }

    private String hanjaTitle(String metadata) {
        return subDescriptionValue(metadata, "유물한자명");
    }

    private String subDescriptionValue(String subDescription, String label) {
        if (!StringUtils.hasText(subDescription)) {
            return null;
        }
        Pattern pattern = Pattern.compile(Pattern.quote(label) + "\\s*:\\s*(.*?)(?=\\s*,\\s*[^,\\s]+\\s*:|$)");
        Matcher matcher = pattern.matcher(subDescription);
        return matcher.find() ? blankToNull(matcher.group(1)) : null;
    }

    private String detailValue(String detailHtml, String label) {
        Pattern pattern = Pattern.compile(
                "<li>\\s*<strong>\\s*" + Pattern.quote(label) + "\\s*</strong>\\s*<p>(.*?)</p>\\s*</li>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );
        Matcher matcher = pattern.matcher(detailHtml);
        if (!matcher.find()) {
            return null;
        }
        String withoutTags = HTML_TAG_PATTERN.matcher(matcher.group(1)).replaceAll(" ");
        String decoded = HtmlUtils.htmlUnescape(withoutTags)
                .replace('\u00a0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
        return blankToNull(decoded);
    }

    private String fetchDetailHtml(String sourceUrl) {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(sourceUrl).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5_000);
            connection.setReadTimeout(10_000);
            connection.setRequestProperty("User-Agent", "curl/8.7.1");
            connection.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            connection.setRequestProperty("Accept-Language", "ko-KR,ko;q=0.9,en-US;q=0.8,en;q=0.7");
            connection.setRequestProperty("Referer", "https://www.museum.go.kr/");
            if (connection.getResponseCode() < 200 || connection.getResponseCode() >= 300) {
                log.warn("KCISA detail page request failed. status={}, sourceUrl={}", connection.getResponseCode(), sourceUrl);
                return null;
            }
            try (var stream = connection.getInputStream()) {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IllegalArgumentException | IOException exception) {
            log.warn("KCISA detail page request failed. sourceUrl={}", sourceUrl, exception);
            return null;
        }
    }

    private String originalMetadata(KcisaCollectionResponse.Item item) {
        return """
                issuedDate: %s
                collectedDate: %s
                regDt: %s
                subDescription: %s
                """.formatted(
                blankToEmpty(item.issuedDate()),
                blankToEmpty(item.collectedDate()),
                blankToEmpty(item.regDt()),
                blankToEmpty(item.subDescription())
        ).strip();
    }

    private String stableId(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstText(String first, String second) {
        return StringUtils.hasText(first) ? first.trim() : blankToNull(second);
    }

    private String blankToEmpty(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    record ImportResult(
            int pageNo,
            int numOfRows,
            String totalCount,
            int importedCount,
            List<String> artworkIds,
            int imageResolvedCount,
            List<String> imageMissingArtworkIds
    ) {
    }

    record MetadataBackfillResult(
            int targetCount,
            int updatedCount,
            List<String> artworkIds
    ) {
    }

    record DetailMetadata(
            String imageUrl,
            String alternateTitle,
            String period,
            String excavationPlace,
            String materialDetail,
            String category,
            String sizing
    ) {
        static DetailMetadata empty() {
            return new DetailMetadata(null, null, null, null, null, null, null);
        }

        boolean isEmpty() {
            return !StringUtils.hasText(imageUrl)
                    && !StringUtils.hasText(alternateTitle)
                    && !StringUtils.hasText(period)
                    && !StringUtils.hasText(excavationPlace)
                    && !StringUtils.hasText(materialDetail)
                    && !StringUtils.hasText(category)
                    && !StringUtils.hasText(sizing);
        }
    }
}
