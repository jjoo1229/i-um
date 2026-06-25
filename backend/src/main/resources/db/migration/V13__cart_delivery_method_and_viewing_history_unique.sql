alter table cart_item
    add column if not exists delivery_method varchar(20) not null default 'Pickup';

alter table cart_item
    drop constraint if exists cart_item_user_account_id_goods_id_key;

create unique index if not exists ux_cart_item_user_goods_method
    on cart_item(user_account_id, goods_id, delivery_method);

delete from viewing_history a
using viewing_history b
where a.user_account_id = b.user_account_id
  and a.artwork_id = b.artwork_id
  and a.id < b.id;

create unique index if not exists ux_viewing_history_user_artwork
    on viewing_history(user_account_id, artwork_id);
