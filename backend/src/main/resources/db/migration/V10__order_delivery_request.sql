alter table purchase_order
    add column if not exists delivery_request text;
