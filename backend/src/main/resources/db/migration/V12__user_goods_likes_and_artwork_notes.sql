create table user_goods_like (
    id bigserial primary key,
    user_account_id varchar(64) not null references users(id),
    goods_id varchar(80) not null references goods(id),
    liked_at timestamptz not null default now(),
    unique (user_account_id, goods_id)
);

create table artwork_note (
    id bigserial primary key,
    user_account_id varchar(64) not null references users(id),
    artwork_id varchar(80) not null references artwork(id),
    note text not null,
    updated_at timestamptz not null default now(),
    unique (user_account_id, artwork_id)
);

create index idx_user_goods_like_user_liked_at on user_goods_like(user_account_id, liked_at desc);
create index idx_artwork_note_user_updated_at on artwork_note(user_account_id, updated_at desc);
