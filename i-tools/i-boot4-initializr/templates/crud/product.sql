CREATE TABLE biz_product (
    id bigint PRIMARY KEY,
    product_name varchar(100) NOT NULL,
    price numeric(12, 2) NOT NULL,
    remark varchar(200)
);
COMMENT ON COLUMN biz_product.product_name IS '商品名称';
COMMENT ON COLUMN biz_product.price IS '价格';
COMMENT ON COLUMN biz_product.remark IS '备注';
