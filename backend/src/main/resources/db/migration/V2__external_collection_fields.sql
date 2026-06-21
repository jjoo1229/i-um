alter table artwork
    add column source varchar(80),
    add column external_id varchar(120),
    add column source_url text,
    add column sizing varchar(240),
    add column original_metadata text;

create unique index ux_artwork_source_external_id
    on artwork (source, external_id)
    where source is not null and external_id is not null;
