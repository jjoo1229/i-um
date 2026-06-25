insert into artist (id, name, birth_death)
values ('unknown-prehistoric', '작자 미상', null)
on conflict (id) do update set
    name = excluded.name,
    birth_death = excluded.birth_death;

insert into artwork (
    id,
    title,
    year_label,
    material,
    image_url,
    summary,
    artist_id,
    exhibition_id,
    source,
    external_id,
    source_url,
    sizing,
    english_title,
    hanja_title,
    period,
    material_detail,
    category,
    excavation_place,
    original_metadata,
    local_image_url,
    thumbnail_url
) values (
    'comb-pattern-pottery',
    '빗살무늬토기',
    '신석기시대',
    '토제',
    'file:///android_asset/demo/puzzle/comb_pattern_preview.png',
    '입구가 넓고 바닥이 뾰족한 신석기시대 토기로, 표면에 빗살처럼 반복되는 선무늬가 새겨져 있습니다. 모래나 흙에 꽂아 곡식과 음식을 보관하거나 조리하는 데 사용했을 것으로 보입니다.',
    'unknown-prehistoric',
    'nmok-permanent',
    'DEMO',
    'comb-pattern-pottery',
    'https://www.museum.go.kr/MUSEUM/contents/M0202010000.do',
    '높이 약 40cm 내외',
    'Comb-pattern Pottery',
    null,
    '한국 - 신석기',
    '흙',
    '생활문화 - 식생활 - 음식기 - 토기',
    '한반도 일대',
    '선사·고대관 체험용 대표 유물 데이터',
    'file:///android_asset/demo/puzzle/comb_pattern_preview.png',
    'file:///android_asset/demo/puzzle/comb_pattern_preview.png'
) on conflict (id) do update set
    title = excluded.title,
    year_label = excluded.year_label,
    material = excluded.material,
    image_url = excluded.image_url,
    summary = excluded.summary,
    artist_id = excluded.artist_id,
    exhibition_id = excluded.exhibition_id,
    source = excluded.source,
    external_id = excluded.external_id,
    source_url = excluded.source_url,
    sizing = excluded.sizing,
    english_title = excluded.english_title,
    hanja_title = excluded.hanja_title,
    period = excluded.period,
    material_detail = excluded.material_detail,
    category = excluded.category,
    excavation_place = excluded.excavation_place,
    original_metadata = excluded.original_metadata,
    local_image_url = excluded.local_image_url,
    thumbnail_url = excluded.thumbnail_url;

insert into ai_explanation (artwork_id, mode, content, generated_at)
values (
    'comb-pattern-pottery',
    'EASY',
    '빗살무늬토기는 신석기시대 사람들이 흙으로 빚어 만든 그릇입니다. 표면에는 빗 같은 도구로 찍거나 그은 선무늬가 반복되어 있어 이름이 붙었습니다. 뾰족한 바닥은 모래나 흙에 꽂아 세우기 좋았고, 음식을 담거나 조리하는 생활 도구로 쓰였을 가능성이 큽니다. 무늬를 따라가 보면 당시 사람들이 단순한 도구에도 리듬과 질서를 담았다는 점을 느낄 수 있습니다.',
    now()
) on conflict do nothing;
