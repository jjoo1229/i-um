package com.ium.api.goods;

import com.ium.api.artwork.Artwork;
import com.ium.api.artwork.ArtworkRepository;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
public class MuseumShopGoodsImportService {
    private static final Logger log = LoggerFactory.getLogger(MuseumShopGoodsImportService.class);
    private static final String SOURCE = "MUSEUMSHOP";
    private static final String BASE_URL = "https://www.museumshop.or.kr";
    private static final List<MuseumShopCategory> DEFAULT_CATEGORIES = List.of(
            new MuseumShopCategory("001001000", "\uBB38\uAD6C/\uC0AC\uBB34"),
            new MuseumShopCategory("001002000", "\uD328\uC158/\uC0DD\uD65C \uC6A9\uD488"),
            new MuseumShopCategory("001003000", "\uC778\uD14C\uB9AC\uC5B4 \uC18C\uD488"),
            new MuseumShopCategory("001004000", "\uC8FC\uBC29/\uC2DD\uAE30"),
            new MuseumShopCategory("001005000", "\uB514\uC9C0\uD138/\uBAA8\uBC14\uC77C"),
            new MuseumShopCategory("001006000", "\uCDE8\uBBF8/\uC644\uAD6C"),
            new MuseumShopCategory("001007000", "\uB3C4\uC11C"),
            new MuseumShopCategory("001008000", "\uACF5\uC608\uD488"),
            new MuseumShopCategory("001009000", "\uBC15\uBB3C\uAD00\uD2B9\uD654\uC0C1\uD488"),
            new MuseumShopCategory("001010000", "\uC138\uC77C")
    );
    private static final Map<String, String> CATEGORY_NAMES = DEFAULT_CATEGORIES.stream()
            .collect(java.util.stream.Collectors.toUnmodifiableMap(MuseumShopCategory::bcode, MuseumShopCategory::name));
    private static final Pattern ITEM_PATTERN = Pattern.compile(
            "<li\\s+class=\"[^\"]*item[^\"]*\"[^>]*>(?<item>.*?)</li>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern VIEW_PATTERN = Pattern.compile(
            "fn_(?:mainView|productView2)\\('(?<bcode>[^']+)'\\s*,\\s*'(?<goodcode>[^']+)'",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern IMG_PATTERN = Pattern.compile(
            "<img\\s+[^>]*src=\"(?<src>[^\"]+)\"[^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern FIELD_PATTERN_TEMPLATE = Pattern.compile(
            "<div\\s+class=\"%s\"[^>]*>(?<value>.*?)</div>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern PRICE_PATTERN = Pattern.compile(
            "<span\\s+class=\"price\"[^>]*>(?<value>.*?)</span>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern TAG_PATTERN = Pattern.compile("<[^>]+>");

    private final GoodsRepository goods;
    private final ArtworkRepository artworks;

    public MuseumShopGoodsImportService(GoodsRepository goods, ArtworkRepository artworks) {
        this.goods = goods;
        this.artworks = artworks;
    }

    @Transactional
    public ImportResult importList(String bcode, int page, String artworkId) {
        String categoryCode = StringUtils.hasText(bcode) ? bcode.trim() : "001009000";
        String categoryName = CATEGORY_NAMES.getOrDefault(categoryCode, categoryCode);
        int pageNo = Math.max(page, 1);
        List<MuseumShopItem> items = fetchItems(categoryCode, categoryName, pageNo);
        Artwork linkedArtwork = linkedArtwork(artworkId);
        List<String> importedGoodsIds = saveItems(items, linkedArtwork, OffsetDateTime.now());

        return new ImportResult(categoryCode, pageNo, items.size(), importedGoodsIds);
    }

    @Transactional
    public ImportAllResult importDefaultCategories(int maxPagesPerCategory, String artworkId) {
        int safeMaxPages = Math.max(maxPagesPerCategory, 1);
        Artwork linkedArtwork = linkedArtwork(artworkId);
        OffsetDateTime importedAt = OffsetDateTime.now();
        List<CategoryImportResult> categoryResults = new ArrayList<>();
        List<String> allGoodsIds = new ArrayList<>();

        for (MuseumShopCategory category : DEFAULT_CATEGORIES) {
            int importedCount = 0;
            for (int page = 1; page <= safeMaxPages; page++) {
                List<MuseumShopItem> items = fetchItems(category.bcode(), category.name(), page);
                if (items.isEmpty()) {
                    break;
                }
                List<String> goodsIds = saveItems(items, linkedArtwork, importedAt);
                importedCount += goodsIds.size();
                allGoodsIds.addAll(goodsIds);
            }
            categoryResults.add(new CategoryImportResult(category.bcode(), category.name(), importedCount));
        }

        return new ImportAllResult(safeMaxPages, allGoodsIds.size(), allGoodsIds, categoryResults);
    }

    private List<MuseumShopItem> fetchItems(String bcode, String categoryName, int page) {
        String html = fetchListHtml(bcode, page);
        return parseItems(html, categoryName);
    }

    private List<String> saveItems(List<MuseumShopItem> items, Artwork linkedArtwork, OffsetDateTime importedAt) {
        List<String> importedGoodsIds = new ArrayList<>();
        List<Artwork> matchCandidates = linkedArtwork == null ? artworks.findAll() : List.of();
        for (MuseumShopItem item : items) {
            String goodsId = goodsId(item.goodcode());
            java.util.Optional<Goods> existing = goods.findBySourceAndExternalId(SOURCE, item.goodcode());
            Artwork matchedArtwork = linkedArtwork != null ? linkedArtwork : matchArtwork(item, matchCandidates);
            if (matchedArtwork == null && existing.isPresent()) {
                matchedArtwork = existing.get().getArtwork();
            }
            Artwork finalMatchedArtwork = matchedArtwork;
            Goods entity = existing.orElseGet(() -> new Goods(
                    goodsId,
                    item.name(),
                    item.price(),
                    item.imageUrl(),
                    recommendationReason(item, finalMatchedArtwork),
                    finalMatchedArtwork,
                    SOURCE,
                    item.goodcode(),
                    item.sourceUrl(),
                    item.category(),
                    item.description(),
                    item.soldOut(),
                    importedAt
            ));

            entity.updateImportedData(
                    item.name(),
                    item.price(),
                    item.imageUrl(),
                    recommendationReason(item, matchedArtwork),
                    matchedArtwork,
                    item.sourceUrl(),
                    item.category(),
                    item.description(),
                    item.soldOut(),
                    importedAt
            );
            importedGoodsIds.add(goods.save(entity).getId());
        }
        return importedGoodsIds;
    }
    private Artwork linkedArtwork(String artworkId) {
        if (!StringUtils.hasText(artworkId)) {
            return null;
        }
        return artworks.findById(artworkId.trim()).orElseThrow();
    }

    private String fetchListHtml(String bcode, int page) {
        String url = BASE_URL + "/kor/product/product_li.do?str_bcode=" + bcode + "&page=" + page;
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5_000);
            connection.setReadTimeout(10_000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 I-um museum goods importer");
            connection.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            connection.setRequestProperty("Accept-Language", "ko-KR,ko;q=0.9,en-US;q=0.8,en;q=0.7");
            connection.setRequestProperty("Referer", BASE_URL + "/kor/main.do");
            if (connection.getResponseCode() < 200 || connection.getResponseCode() >= 300) {
                throw new IllegalStateException("Museum shop request failed. status=" + connection.getResponseCode());
            }
            try (var stream = connection.getInputStream()) {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IllegalArgumentException | IOException exception) {
            throw new IllegalStateException("Museum shop request failed: " + url, exception);
        }
    }

    private List<MuseumShopItem> parseItems(String html, String categoryName) {
        Matcher matcher = ITEM_PATTERN.matcher(html);
        List<MuseumShopItem> items = new ArrayList<>();
        while (matcher.find()) {
            parseItem(matcher.group("item"), categoryName).ifPresent(items::add);
        }
        return items;
    }

    private java.util.Optional<MuseumShopItem> parseItem(String itemHtml, String categoryName) {
        Matcher view = VIEW_PATTERN.matcher(itemHtml);
        if (!view.find()) {
            return java.util.Optional.empty();
        }

        String bcode = view.group("bcode");
        String goodcode = view.group("goodcode");
        String name = field(itemHtml, "tit");
        if (!StringUtils.hasText(name)) {
            return java.util.Optional.empty();
        }

        String imageUrl = absoluteUrl(firstMatch(itemHtml, IMG_PATTERN, "src"));
        String category = StringUtils.hasText(categoryName) ? categoryName : field(itemHtml, "category");
        String description = field(itemHtml, "txt");
        int price = price(firstMatch(itemHtml, PRICE_PATTERN, "value"));
        boolean soldOut = itemHtml.toLowerCase(Locale.ROOT).contains("soldout");
        String sourceUrl = BASE_URL + "/kor/product/product_view.do?str_bcode=" + bcode + "&str_goodcode=" + goodcode;

        return java.util.Optional.of(new MuseumShopItem(
                bcode,
                goodcode,
                name,
                price,
                imageUrl,
                sourceUrl,
                category,
                description,
                soldOut
        ));
    }

    private String field(String html, String cssClass) {
        Pattern pattern = Pattern.compile(
                FIELD_PATTERN_TEMPLATE.pattern().formatted(Pattern.quote(cssClass)),
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );
        return clean(firstMatch(html, pattern, "value"));
    }

    private String firstMatch(String html, Pattern pattern, String group) {
        Matcher matcher = pattern.matcher(html);
        return matcher.find() ? matcher.group(group) : null;
    }

    private String clean(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String withoutTags = TAG_PATTERN.matcher(value).replaceAll(" ");
        return HtmlUtils.htmlUnescape(withoutTags)
                .replace('\u00a0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private int price(String value) {
        String digits = clean(value);
        if (!StringUtils.hasText(digits)) {
            return 0;
        }
        String normalized = digits.replaceAll("[^0-9]", "");
        return StringUtils.hasText(normalized) ? Integer.parseInt(normalized) : 0;
    }

    private String absoluteUrl(String url) {
        if (!StringUtils.hasText(url)) {
            return null;
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        return BASE_URL + (url.startsWith("/") ? url : "/" + url);
    }

    private Artwork matchArtwork(MuseumShopItem item, List<Artwork> candidates) {
        String searchText = normalizedSearchText(item.name(), item.description(), item.category());
        if (!StringUtils.hasText(searchText)) {
            return null;
        }
        return candidates.stream()
                .map(artwork -> new ScoredArtwork(artwork, scoreArtwork(searchText, artwork)))
                .filter(scored -> scored.score() >= 60)
                .max(java.util.Comparator.comparingInt(ScoredArtwork::score))
                .map(ScoredArtwork::artwork)
                .orElse(null);
    }

    private int scoreArtwork(String searchText, Artwork artwork) {
        int score = 0;
        score = Math.max(score, scoreTerm(searchText, artwork.getTitle(), 100));
        score = Math.max(score, scoreTerm(searchText, artwork.getHanjaTitle(), 90));
        score = Math.max(score, scoreTerm(searchText, artwork.getEnglishTitle(), 80));
        if (artwork.getArtist() != null) {
            score = Math.max(score, scoreTerm(searchText, artwork.getArtist().getName(), 40));
        }
        score = Math.max(score, scoreTerm(searchText, artwork.getCategory(), 25));
        return score;
    }

    private int scoreTerm(String searchText, String term, int weight) {
        String normalized = normalize(term);
        if (!StringUtils.hasText(normalized) || normalized.length() < 2) {
            return 0;
        }
        if (searchText.contains(normalized)) {
            return weight;
        }

        int overlapLength = longestCommonSubstringLength(searchText, normalized);
        if (overlapLength < 4) {
            return 0;
        }
        double coverage = (double) overlapLength / normalized.length();
        if (coverage < 0.5) {
            return 0;
        }
        return (int) Math.round(weight * coverage);
    }

    private int longestCommonSubstringLength(String left, String right) {
        int[][] lengths = new int[left.length() + 1][right.length() + 1];
        int longest = 0;
        for (int i = 1; i <= left.length(); i++) {
            for (int j = 1; j <= right.length(); j++) {
                if (left.charAt(i - 1) == right.charAt(j - 1)) {
                    lengths[i][j] = lengths[i - 1][j - 1] + 1;
                    longest = Math.max(longest, lengths[i][j]);
                }
            }
        }
        return longest;
    }

    private String normalizedSearchText(String... values) {
        return java.util.Arrays.stream(values)
                .filter(StringUtils::hasText)
                .map(this::normalize)
                .filter(StringUtils::hasText)
                .collect(java.util.stream.Collectors.joining(" "));
    }

    private String normalize(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}가-힣]+", "")
                .trim();
    }

    private String recommendationReason(MuseumShopItem item, Artwork matchedArtwork) {
        if (matchedArtwork != null) {
            return "'" + matchedArtwork.getTitle() + "'와 연결된 뮤지엄샵 굿즈입니다.";
        }
        if (StringUtils.hasText(item.description())) {
            return item.description();
        }
        if (StringUtils.hasText(item.category())) {
            return item.category() + " category museum goods";
        }
        return "Imported from the National Museum Foundation museum shop.";
    }
    private String goodsId(String externalId) {
        return "museumshop-" + UUID.nameUUIDFromBytes(externalId.getBytes(StandardCharsets.UTF_8));
    }

    public record ImportResult(
            String bcode,
            int page,
            int importedCount,
            List<String> goodsIds
    ) {
    }

    public record ImportAllResult(
            int maxPagesPerCategory,
            int importedCount,
            List<String> goodsIds,
            List<CategoryImportResult> categories
    ) {
    }

    public record CategoryImportResult(
            String bcode,
            String name,
            int importedCount
    ) {
    }

    private record MuseumShopCategory(
            String bcode,
            String name
    ) {
    }

    private record ScoredArtwork(
            Artwork artwork,
            int score
    ) {
    }

    private record MuseumShopItem(
            String bcode,
            String goodcode,
            String name,
            int price,
            String imageUrl,
            String sourceUrl,
            String category,
            String description,
            boolean soldOut
    ) {
    }
}


