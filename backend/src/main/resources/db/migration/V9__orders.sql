create table purchase_order (
    id bigserial primary key,
    order_number varchar(40) not null unique,
    user_account_id varchar(64) not null references users(id),
    method varchar(20) not null,
    customer_name varchar(80) not null,
    phone varchar(40),
    pickup_shop_name varchar(160),
    address text,
    payment_method varchar(80) not null,
    total_amount integer not null check (total_amount >= 0),
    status varchar(40) not null default 'PRODUCT_PREPARING',
    ordered_at timestamptz not null default now()
);

create table purchase_order_item (
    id bigserial primary key,
    purchase_order_id bigint not null references purchase_order(id) on delete cascade,
    goods_id varchar(80) not null references goods(id),
    quantity integer not null check (quantity > 0),
    unit_price integer not null check (unit_price >= 0)
);

create index idx_purchase_order_user_ordered_at on purchase_order(user_account_id, ordered_at desc);
create index idx_purchase_order_item_order on purchase_order_item(purchase_order_id);
