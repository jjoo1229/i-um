alter table goods
    add column source varchar(80),
    add column external_id varchar(120),
    add column source_url text,
    add column category varchar(120),
    add column description text,
    add column sold_out boolean not null default false,
    add column imported_at timestamptz,
    alter column artwork_id drop not null;

create unique index ux_goods_source_external_id
    on goods (source, external_id)
    where source is not null and external_id is not null;
