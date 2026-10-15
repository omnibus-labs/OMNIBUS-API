-- 시드가 건드리는 테이블만 뽑아 놓은 테스트용 스키마.
-- 컬럼 구성은 domain/api-domain 의 V1__init.sql 을 따른다. 운영 스키마가 바뀌면 여기도 같이 바꿔야 한다.

CREATE TABLE IF NOT EXISTS asset (
    asset_id BINARY(16) NOT NULL PRIMARY KEY,
    content_type VARCHAR(255),
    file_name VARCHAR(255) UNIQUE,
    encrypt_file_name VARCHAR(255) UNIQUE,
    full_uri VARCHAR(255) UNIQUE,
    asset_type VARCHAR(255),
    uploader_id BINARY(16),
    CREATED_AT TIMESTAMP NOT NULL,
    UPDATED_AT TIMESTAMP NOT NULL,
    DELETED_AT TIMESTAMP
);

CREATE TABLE IF NOT EXISTS door_decoration (
    door_element_id BINARY(16) NOT NULL PRIMARY KEY,
    DOOR_ELEMENT_TYPE VARCHAR(31) NOT NULL,
    name VARCHAR(255),
    image_id BINARY(16),
    is_paid BOOLEAN DEFAULT FALSE,
    price INT,
    handle_color_name VARCHAR(255),
    paint_aspect_ratio DOUBLE,
    begin_x DOUBLE,
    begin_y DOUBLE,
    end_x DOUBLE,
    end_y DOUBLE,
    stops VARCHAR(1000),
    colors VARCHAR(1000),
    handle_dx DOUBLE,
    handle_dy DOUBLE,
    size VARCHAR(1000),
    ui_properties VARCHAR(1000),
    sign_width DOUBLE,
    sign_dx DOUBLE,
    sign_dy DOUBLE,
    sign_aspect_ratio DOUBLE,
    sign_asset_id BINARY(16),
    CREATED_AT TIMESTAMP NOT NULL,
    UPDATED_AT TIMESTAMP NOT NULL,
    DELETED_AT TIMESTAMP
);

CREATE TABLE IF NOT EXISTS handle_variant (
    handle_id BINARY(16) NOT NULL,
    image_id BINARY(16) NOT NULL,
    slot VARCHAR(255) NOT NULL,
    CREATED_AT TIMESTAMP NOT NULL,
    UPDATED_AT TIMESTAMP NOT NULL,
    DELETED_AT TIMESTAMP,
    PRIMARY KEY (handle_id, image_id)
);

CREATE TABLE IF NOT EXISTS interior_variant (
    interior_variant_id BINARY(16) NOT NULL PRIMARY KEY,
    variant_type VARCHAR(255),
    variant_default_option_name VARCHAR(255),
    CREATED_AT TIMESTAMP NOT NULL,
    UPDATED_AT TIMESTAMP NOT NULL,
    DELETED_AT TIMESTAMP
);

CREATE TABLE IF NOT EXISTS interior (
    interior_id BINARY(16) NOT NULL PRIMARY KEY,
    INTERIOR_TYPE VARCHAR(31) NOT NULL,
    name VARCHAR(255),
    image_id BINARY(16),
    is_paid BOOLEAN DEFAULT FALSE,
    price INT,
    display_order INT NOT NULL DEFAULT 0,
    wall_aspect_ratio DOUBLE,
    begin_x DOUBLE,
    begin_y DOUBLE,
    end_x DOUBLE,
    end_y DOUBLE,
    stops VARCHAR(1000),
    colors VARCHAR(1000),
    wall_ui_properties VARCHAR(1000),
    floor_type VARCHAR(255),
    floor_pattern VARCHAR(1000),
    floor_aspect_ratio DOUBLE,
    interior_variant_id BINARY(16),
    prop_width DOUBLE,
    prop_dx DOUBLE,
    prop_dy DOUBLE,
    prop_aspect_ratio DOUBLE,
    prop_ui_properties VARCHAR(1000),
    prop_layer_order INT,
    CREATED_AT TIMESTAMP NOT NULL,
    UPDATED_AT TIMESTAMP NOT NULL,
    DELETED_AT TIMESTAMP
);

CREATE TABLE IF NOT EXISTS interior_variant_option (
    image_id BINARY(16) NOT NULL,
    interior_variant_id BINARY(16) NOT NULL,
    option_name VARCHAR(255),
    option_swatch_color VARCHAR(9),
    option_sort_order INT NOT NULL DEFAULT 0,
    option_is_paid BOOLEAN DEFAULT FALSE,
    option_price INT,
    PRIMARY KEY (image_id, interior_variant_id)
);

-- 전단지 이미지 카탈로그. 운영 스키마(V2026.08.31)와 컬럼이 같고 H2 문법으로만 옮겼다.
CREATE TABLE IF NOT EXISTS ad_image (
    ad_image_id BINARY(16) NOT NULL,
    ad_campaign_id BINARY(16),
    image_id BINARY(16) NOT NULL,
    link_url VARCHAR(500),
    weight INT NOT NULL DEFAULT 1,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CREATED_AT TIMESTAMP NOT NULL,
    UPDATED_AT TIMESTAMP NOT NULL,
    DELETED_AT TIMESTAMP,
    PRIMARY KEY (ad_image_id)
);
