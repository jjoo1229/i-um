alter table artwork
    add column local_image_url text,
    add column thumbnail_url text;

create table artwork_audio_guide (
    id bigserial primary key,
    artwork_id varchar(80) not null references artwork(id),
    mode varchar(40) not null,
    voice varchar(80) not null,
    script text not null,
    audio_url text not null,
    duration_ms integer,
    text_hash varchar(64) not null,
    generated_at timestamptz not null,
    unique (artwork_id, mode, voice)
);
