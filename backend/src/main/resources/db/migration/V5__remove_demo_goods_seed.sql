delete from cart_item
where goods_id in ('monet-scarf', 'water-lilies-poster');

delete from goods
where id in ('monet-scarf', 'water-lilies-poster')
  and source is null;
