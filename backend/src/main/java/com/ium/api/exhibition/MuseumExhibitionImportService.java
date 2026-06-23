package com.ium.api.exhibition;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MuseumExhibitionImportService {
    static final String PERMANENT_URL = "https://www.museum.go.kr/MUSEUM/contents/M0201010000.do";
    static final String CURRENT_SPECIAL_URL = "https://www.museum.go.kr/MUSEUM/contents/M0202010000.do?menuId=current";
    private static final String SOURCE = "NMK";

    private final ExhibitionRepository exhibitions;
    private final ExhibitionSectionRepository sections;
    private final HttpClient httpClient;

    public MuseumExhibitionImportService(ExhibitionRepository exhibitions, ExhibitionSectionRepository sections) {
        this.exhibitions = exhibitions;
        this.sections = sections;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Transactional
    public ImportResult importMuseumExhibitions() {
        Exhibition permanent = upsertPermanentExhibition();
        int sectionCount = upsertPermanentSections(permanent);
        List<Exhibition> specialExhibitions = importCurrentSpecialExhibitions();
        return new ImportResult(1, sectionCount, specialExhibitions.size());
    }

    private Exhibition upsertPermanentExhibition() {
        Exhibition exhibition = exhibitions.findById("nmok-permanent")
                .orElseGet(() -> new Exhibition(
                        "nmok-permanent",
                        "국립중앙박물관 상설전시",
                        "국립중앙박물관 상설전시관",
                        LocalDate.of(1900, 1, 1),
                        LocalDate.of(2099, 12, 31),
                        true
                ));
        exhibition.update(
                "국립중앙박물관 상설전시",
                "국립중앙박물관 상설전시관",
                LocalDate.of(1900, 1, 1),
                LocalDate.of(2099, 12, 31),
                true,
                "PERMANENT",
                "CURRENT",
                "7개 관과 39개 실로 구성된 국립중앙박물관 대표 상설전시",
                "상설전시장은 누구나 무료로 관람할 수 있으며 전시물은 보존 상태와 외부 전시 일정에 따라 주기적으로 교체됩니다.",
                null,
                SOURCE,
                PERMANENT_URL,
                "M0201010000",
                0
        );
        return exhibitions.save(exhibition);
    }

    private int upsertPermanentSections(Exhibition exhibition) {
        List<SectionSeed> seeds = List.of(
                new SectionSeed("nmok-permanent-1f", null, "1F", "1층", "중·근세관과 선사·고대관을 중심으로 한국사의 흐름을 보여주는 전시 공간입니다.", "1 F", 1),
                new SectionSeed("nmok-permanent-medieval", "nmok-permanent-1f", "중·근세관", "1층", "고려, 조선, 대한제국실로 꾸며진 북쪽 전시공간입니다.", "1 F", 2),
                new SectionSeed("nmok-permanent-prehistory", "nmok-permanent-1f", "선사·고대관", "1층", "구석기시대부터 남북국시대까지 우리나라 역사와 문화를 시간의 흐름에 따라 보여주는 통사적 전시 공간입니다.", "1 F", 3),
                new SectionSeed("nmok-permanent-2f", null, "2F", "2층", "서화관, 기증관, 사유의 방, 실감2관이 있는 전시 공간입니다.", "2 F", 4),
                new SectionSeed("nmok-permanent-calligraphy", "nmok-permanent-2f", "서화관", "2층", "서화, 불교 회화, 목칠공예 등 한국 전통문화의 아름다움을 감상할 수 있는 공간입니다.", "2 F", 5),
                new SectionSeed("nmok-permanent-donation", "nmok-permanent-2f", "기증관", "2층", "국립중앙박물관에 기증된 문화유산을 전시하여 기증의 의미와 가치를 헤아리는 공간입니다.", "2 F", 6),
                new SectionSeed("nmok-permanent-contemplation", "nmok-permanent-2f", "사유의 방", "2층", "우리나라의 국보 반가사유상 두 점이 나란히 전시된 공간입니다.", "2 F", 7),
                new SectionSeed("nmok-permanent-3f", null, "3F", "3층", "조각·공예관과 세계문화관을 중심으로 조형과 세계문화를 만나는 전시 공간입니다.", "3 F", 8),
                new SectionSeed("nmok-permanent-sculpture", "nmok-permanent-3f", "조각·공예관", "3층", "불교조각, 고려청자, 조선 백자, 금속 공예문화의 진수를 감상할 수 있는 공간입니다.", "3 F", 9),
                new SectionSeed("nmok-permanent-world", "nmok-permanent-3f", "세계문화관", "3층", "중국, 일본, 중앙아시아, 인도·동남아시아 등 세계 각 지역의 다양한 문화를 전시한 공간입니다.", "3 F", 10)
        );
        int count = 0;
        for (SectionSeed seed : seeds) {
            ExhibitionSection parent = seed.parentId() == null ? null : sections.findById(seed.parentId()).orElse(null);
            ExhibitionSection section = sections.findById(seed.id())
                    .orElseGet(() -> new ExhibitionSection(seed.id(), exhibition, parent, seed.title(), seed.description(), seed.floorLabel(), seed.venue(), null, PERMANENT_URL, seed.displayOrder()));
            section.update(exhibition, parent, seed.title(), seed.description(), seed.floorLabel(), seed.venue(), null, PERMANENT_URL, seed.displayOrder());
            sections.save(section);
            count++;
        }
        return count;
    }

    private List<Exhibition> importCurrentSpecialExhibitions() {
        String html = fetch(CURRENT_SPECIAL_URL);
        List<SpecialExhibition> parsed = parseCurrentSpecialExhibitions(html);
        List<Exhibition> saved = new ArrayList<>();
        for (int i = 0; i < parsed.size(); i++) {
            SpecialExhibition item = parsed.get(i);
            String id = "nmk-" + stableId(item.title() + "-" + item.startDate() + "-" + item.venue());
            Exhibition exhibition = exhibitions.findById(id)
                    .orElseGet(() -> new Exhibition(id, item.title(), item.venue(), item.startDate(), item.endDate(), true));
            exhibition.update(
                    item.title(),
                    item.venue(),
                    item.startDate(),
                    item.endDate(),
                    true,
                    item.type(),
                    "CURRENT",
                    item.category(),
                    item.category() + " · " + item.venue(),
                    item.heroImageUrl(),
                    SOURCE,
                    item.sourceUrl(),
                    item.externalId(),
                    10 + i
            );
            saved.add(exhibitions.save(exhibition));
        }
        return saved;
    }

    private List<SpecialExhibition> parseCurrentSpecialExhibitions(String html) {
        List<SpecialExhibition> cardItems = parseCurrentSpecialExhibitionCards(html);
        if (!cardItems.isEmpty()) {
            return cardItems;
        }

        List<String> lines = plainLines(html);
        List<SpecialExhibition> result = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!line.contains("현재전시")) {
                continue;
            }
            String category = line.contains("테마전") ? "테마전" : "특별전";
            String type = line.contains("테마전") ? "THEME" : "SPECIAL";
            int periodLabel = indexOf(lines, "기간", i + 1);
            String title = titleBeforePeriod(lines, i, periodLabel);
            int venueLabel = indexOf(lines, "장소", periodLabel + 1);
            if (!StringUtils.hasText(title) || periodLabel < 0 || venueLabel < 0) {
                continue;
            }
            String period = nextNonBlank(lines, periodLabel + 1);
            String venue = nextNonBlank(lines, venueLabel + 1);
            DateRange dateRange = parseDateRange(period);
            if (dateRange == null || !StringUtils.hasText(venue)) {
                continue;
            }
            result.add(new SpecialExhibition(
                    title,
                    category,
                    type,
                    dateRange.start(),
                    dateRange.end(),
                    venue,
                    CURRENT_SPECIAL_URL,
                    stableId(title + "-" + period),
                    null
            ));
        }
        return result;
    }

    private List<SpecialExhibition> parseCurrentSpecialExhibitionCards(String html) {
        List<SpecialExhibition> result = new ArrayList<>();
        String[] chunks = html.split("<div class=\\\"img-box\\\">");
        for (int i = 1; i < chunks.length; i++) {
            String chunk = chunks[i];
            int nextCard = chunk.indexOf("<div class=\"img-box\"");
            if (nextCard >= 0) {
                chunk = chunk.substring(0, nextCard);
            }
            String title = htmlText(firstMatch(chunk, "(?is)<strong>(.*?)</strong>"));
            String period = htmlText(firstMatch(chunk, "(?is)<strong>\\s*기간\\s*</strong>\\s*<p>(.*?)</p>"));
            String venue = htmlText(firstMatch(chunk, "(?is)<strong>\\s*장소\\s*</strong>\\s*<p>(.*?)</p>"));
            String image = exhibitionCardImage(chunk);
            String detailPath = firstMatch(chunk, "(?is)<a\\s+href=\\\"([^\\\"]*exhiSpThemId=[^\\\"]+)\\\"");
            String category = chunk.contains("테마전") ? "테마전" : "특별전";
            String type = chunk.contains("테마전") ? "THEME" : "SPECIAL";
            DateRange dateRange = parseDateRange(period);
            if (!StringUtils.hasText(title) || dateRange == null || !StringUtils.hasText(venue)) {
                continue;
            }
            result.add(new SpecialExhibition(
                    title,
                    category,
                    type,
                    dateRange.start(),
                    dateRange.end(),
                    venue,
                    absoluteMuseumUrl(detailPath),
                    firstMatch(detailPath == null ? "" : detailPath, "exhiSpThemId=([^&]+)"),
                    absoluteMuseumUrl(image)
            ));
        }
        return result;
    }
    private String exhibitionCardImage(String chunk) {
        String preview = firstMatch(chunk, "(?is)<img\\s+src=\\\"([^\\\"]*previewThumbnail[^\\\"]*)\\\"");
        if (StringUtils.hasText(preview)) {
            return preview;
        }

        Matcher matcher = Pattern.compile("(?is)<img\\s+src=\\\"([^\\\"]+)\\\"").matcher(chunk);
        while (matcher.find()) {
            String candidate = matcher.group(1).trim();
            if (!candidate.contains("btn_more_report") && !candidate.contains("onerror.png")) {
                return candidate;
            }
        }
        return null;
    }
    private String firstMatch(String value, String pattern) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        Matcher matcher = Pattern.compile(pattern).matcher(value);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    private String htmlText(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String text = value.replaceAll("<[^>]+>", " ");
        return decodeHtml(text).replace('\u00a0', ' ').trim().replaceAll("\\s+", " ");
    }

    private String absoluteMuseumUrl(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = decodeHtml(value).trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        if (trimmed.startsWith("?")) {
            return "https://www.museum.go.kr/MUSEUM/contents/M0202010000.do" + trimmed;
        }
        if (trimmed.startsWith("/")) {
            return "https://www.museum.go.kr" + trimmed;
        }
        return "https://www.museum.go.kr/" + trimmed;
    }
    private String fetch(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", "i-um-demo/0.1")
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Museum page fetch failed: " + response.statusCode());
            }
            return response.body();
        } catch (IOException exception) {
            throw new IllegalStateException("Museum page fetch failed: " + exception.getMessage(), exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Museum page fetch interrupted", exception);
        }
    }

    private List<String> plainLines(String html) {
        String withBreaks = html
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</(p|div|li|dt|dd|span|a|strong|em|h[1-6])>", "\n");
        String text = withBreaks.replaceAll("<[^>]+>", "\n");
        text = decodeHtml(text);
        String[] rawLines = text.split("\\R+");
        List<String> lines = new ArrayList<>();
        for (String rawLine : rawLines) {
            String line = rawLine.replace('\u00a0', ' ').trim().replaceAll("\\s+", " ");
            if (StringUtils.hasText(line)) {
                lines.add(line);
            }
        }
        return lines;
    }

    private String titleBeforePeriod(List<String> lines, int statusIndex, int periodLabelIndex) {
        if (periodLabelIndex < 0) {
            return null;
        }
        for (int i = periodLabelIndex - 1; i > statusIndex; i--) {
            String candidate = lines.get(i);
            if (isSpecialExhibitionTitle(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isSpecialExhibitionTitle(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        if (value.contains("현재전시") || value.equals("특별전") || value.equals("테마전")) {
            return false;
        }
        if (value.equals("기간") || value.equals("장소") || value.startsWith("총 ") || value.startsWith("페이지 ")) {
            return false;
        }
        if (value.contains("이미지") || value.contains("보기")) {
            return false;
        }
        return parseDateRange(value) == null;
    }
    private String nextContentLine(List<String> lines, int start, String... ignored) {
        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i);
            boolean skip = false;
            for (String ignore : ignored) {
                if (line.equals(ignore) || line.contains(ignore)) {
                    skip = true;
                    break;
                }
            }
            if (!skip && StringUtils.hasText(line)) {
                return line;
            }
        }
        return null;
    }

    private String nextNonBlank(List<String> lines, int start) {
        for (int i = start; i < lines.size(); i++) {
            if (StringUtils.hasText(lines.get(i))) {
                return lines.get(i);
            }
        }
        return null;
    }

    private int indexOf(List<String> lines, String value, int start) {
        for (int i = Math.max(0, start); i < lines.size(); i++) {
            if (lines.get(i).equals(value)) {
                return i;
            }
        }
        return -1;
    }

    private DateRange parseDateRange(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        Matcher matcher = Pattern.compile("(\\d{4})-(\\d{2})-(\\d{2})\\s*[~～-]\\s*(\\d{4})-(\\d{2})-(\\d{2})").matcher(raw);
        if (!matcher.find()) {
            return null;
        }
        LocalDate start = LocalDate.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)));
        LocalDate end = LocalDate.of(Integer.parseInt(matcher.group(4)), Integer.parseInt(matcher.group(5)), Integer.parseInt(matcher.group(6)));
        return new DateRange(start, end);
    }

    private String decodeHtml(String value) {
        return value
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
    }

    private String stableId(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9가-힣]+", "-")
                .replaceAll("(^-|-$)", "");
        if (normalized.length() > 70) {
            return normalized.substring(0, 70).replaceAll("-$", "");
        }
        return normalized;
    }

    private record SectionSeed(
            String id,
            String parentId,
            String title,
            String venue,
            String description,
            String floorLabel,
            int displayOrder
    ) {
    }

    private record SpecialExhibition(
            String title,
            String category,
            String type,
            LocalDate startDate,
            LocalDate endDate,
            String venue,
            String sourceUrl,
            String externalId,
            String heroImageUrl
    ) {
    }

    private record DateRange(LocalDate start, LocalDate end) {
    }

    public record ImportResult(
            int permanentExhibitionCount,
            int permanentSectionCount,
            int currentSpecialExhibitionCount
    ) {
    }
}
