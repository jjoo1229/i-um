create table ai_suggested_question (
    id bigserial primary key,
    artwork_id varchar(80) not null references artwork(id),
    mode varchar(40) not null,
    display_order integer not null,
    question text not null,
    generated_at timestamptz not null,
    unique (artwork_id, mode, display_order)
);

create index ix_ai_suggested_question_artwork_mode
    on ai_suggested_question (artwork_id, mode, display_order);
