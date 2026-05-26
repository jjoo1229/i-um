create table users (
    id varchar(64) primary key,
    display_name varchar(80) not null,
    email varchar(160)
);

create table exhibition (
    id varchar(80) primary key,
    title varchar(160) not null,
    venue varchar(160) not null,
    starts_on date not null,
    ends_on date not null,
    current boolean not null default false
);

create table artist (
    id varchar(80) primary key,
    name varchar(120) not null,
    birth_death varchar(80)
);

create table artwork (
    id varchar(80) primary key,
    title varchar(160) not null,
    year_label varchar(80),
    material varchar(160),
    image_url text,
    summary text not null,
    artist_id varchar(80) not null references artist(id),
    exhibition_id varchar(80) not null references exhibition(id)
);

create table goods (
    id varchar(80) primary key,
    name varchar(160) not null,
    price integer not null,
    image_url text,
    recommendation_reason text not null,
    artwork_id varchar(80) not null references artwork(id)
);

create table cart_item (
    id bigserial primary key,
    user_account_id varchar(64) not null references users(id),
    goods_id varchar(80) not null references goods(id),
    quantity integer not null check (quantity > 0),
    unique (user_account_id, goods_id)
);

create table viewing_history (
    id bigserial primary key,
    user_account_id varchar(64) not null references users(id),
    artwork_id varchar(80) not null references artwork(id),
    viewed_at timestamptz not null,
    source varchar(40) not null
);

create table ai_explanation (
    id bigserial primary key,
    artwork_id varchar(80) not null references artwork(id),
    mode varchar(40) not null,
    content text not null,
    generated_at timestamptz not null
);

insert into users (id, display_name, email)
values ('demo-user', '관람객', 'demo@ium.local');

insert into exhibition (id, title, venue, starts_on, ends_on, current)
values ('impressionism-2024', '빛의 거장: 모네에서 세잔까지', '국립현대미술관', '2024-05-01', '2024-08-31', true);

insert into artist (id, name, birth_death)
values
    ('claude-monet', '클로드 모네', '1840-1926'),
    ('paul-cezanne', '폴 세잔', '1839-1906');

insert into artwork (id, title, year_label, material, image_url, summary, artist_id, exhibition_id)
values
    ('water-lilies', '수련', '1916', '캔버스에 유채', '', '하늘보다 수면을 중심에 두어 빛과 색의 떨림을 따라가게 만드는 작품입니다.', 'claude-monet', 'impressionism-2024'),
    ('mont-sainte-victoire', '생트빅투아르 산', '1904', '캔버스에 유채', '', '자연을 단단한 구조와 색면으로 다시 바라보게 하는 작품입니다.', 'paul-cezanne', 'impressionism-2024');

insert into goods (id, name, price, image_url, recommendation_reason, artwork_id)
values
    ('monet-scarf', '수련 실크 스카프', 68000, '', '수련의 수면 색감에서 추출한 팔레트', 'water-lilies'),
    ('water-lilies-poster', '수련 아트 포스터', 32000, '', '작품의 수평 구도를 실내 포스터로 재해석', 'water-lilies');

insert into cart_item (user_account_id, goods_id, quantity)
values ('demo-user', 'monet-scarf', 1);
