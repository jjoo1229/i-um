# Museum Shop Goods

National Museum of Korea goods are exposed through the National Museum Foundation shop at `museumshop.or.kr`.
There is no public product API wired into this project, so goods are imported into the local `goods` table and served through the existing `/api/goods` endpoints.

## Import

```bash
curl -X POST "http://localhost:8080/api/museum/goods/import/default-categories?maxPagesPerCategory=1"
```

This imports the public product list pages for the shop's top-level categories:

- 문구/사무
- 패션/생활 용품
- 인테리어 소품
- 주방/식기
- 디지털/모바일
- 취미/완구
- 도서
- 공예품
- 박물관특화상품
- 세일

To import a single category page:

```bash
curl -X POST "http://localhost:8080/api/museum/goods/import?bcode=001009000&page=1"
```

Parameters:

| Name | Default | Description |
| --- | --- | --- |
| `bcode` | `001009000` | Museum shop category code. `001009000` is museum-specialized goods. |
| `page` | `1` | Product list page number. |
| `maxPagesPerCategory` | `1` | Maximum pages to crawl for each default category. |
| `artworkId` | none | Optional local artwork id to link imported goods to. |

Imported rows store `source`, `external_id`, `source_url`, `category`, `description`, `sold_out`, and `imported_at` so updates can be upserted without changing app-facing goods ids. `category` is the shop's top-level category name.

## Notes

- Prefer scheduled/admin import over app-time crawling. The shop can show queue/block pages under load, so the app should read local DB data.
- Product detail and purchase should link out through `source_url` unless a formal commerce integration is approved.
- Artwork matching is intentionally explicit at first. Use `artworkId` for curated links, then add keyword/vector matching later if needed.
