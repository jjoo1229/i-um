alter table exhibition
    add column if not exists type varchar(40) not null default 'SPECIAL',
    add column if not exists status varchar(40) not null default 'CURRENT',
    add column if not exists subtitle text,
    add column if not exists description text,
    add column if not exists hero_image_url text,
    add column if not exists source varchar(80),
    add column if not exists source_url text,
    add column if not exists external_id varchar(160),
    add column if not exists display_order integer not null default 0;

create table if not exists exhibition_section (
    id varchar(120) primary key,
    exhibition_id varchar(80) not null references exhibition(id),
    parent_id varchar(120) references exhibition_section(id),
    title varchar(180) not null,
    description text,
    floor_label varchar(40),
    venue varchar(180),
    image_url text,
    source_url text,
    display_order integer not null default 0
);

create index if not exists idx_exhibition_type_status on exhibition(type, status);
create index if not exists idx_exhibition_section_exhibition on exhibition_section(exhibition_id, display_order);

update exhibition
set current = false
where id <> 'nmok-permanent';

insert into exhibition (
    id,
    title,
    venue,
    starts_on,
    ends_on,
    current,
    type,
    status,
    subtitle,
    description,
    source,
    source_url,
    external_id,
    display_order
) values (
    'nmok-permanent',
    '국립중앙박물관 상설전시',
    '국립중앙박물관 상설전시관',
    '1900-01-01',
    '2099-12-31',
    true,
    'PERMANENT',
    'CURRENT',
    '7개 관과 39개 실로 구성된 국립중앙박물관 대표 상설전시',
    '상설전시장은 누구나 무료로 관람할 수 있으며 전시물은 보존 상태와 외부 전시 일정에 따라 주기적으로 교체됩니다.',
    'NMK',
    'https://www.museum.go.kr/MUSEUM/contents/M0201010000.do',
    'M0201010000',
    0
) on conflict (id) do update set
    title = excluded.title,
    venue = excluded.venue,
    starts_on = excluded.starts_on,
    ends_on = excluded.ends_on,
    current = excluded.current,
    type = excluded.type,
    status = excluded.status,
    subtitle = excluded.subtitle,
    description = excluded.description,
    source = excluded.source,
    source_url = excluded.source_url,
    external_id = excluded.external_id,
    display_order = excluded.display_order;
