CREATE TABLE biz_product (
    id bigint PRIMARY KEY,
    cover_url text,
    manual_url text,
    featured varchar(1),
    product_name varchar(100) NOT NULL,
    price numeric(12, 2) NOT NULL,
    available boolean NOT NULL,
    production_date date,
    listed_at timestamp(0),
    remark varchar(200)
);
COMMENT ON COLUMN biz_product.cover_url IS '封面';
COMMENT ON COLUMN biz_product.manual_url IS '说明书';
COMMENT ON COLUMN biz_product.featured IS '是否推荐';
COMMENT ON COLUMN biz_product.product_name IS '商品名称';
COMMENT ON COLUMN biz_product.price IS '价格';
COMMENT ON COLUMN biz_product.available IS '是否在售';
COMMENT ON COLUMN biz_product.production_date IS '生产日期';
COMMENT ON COLUMN biz_product.listed_at IS '上架时间';
COMMENT ON COLUMN biz_product.remark IS '备注';
