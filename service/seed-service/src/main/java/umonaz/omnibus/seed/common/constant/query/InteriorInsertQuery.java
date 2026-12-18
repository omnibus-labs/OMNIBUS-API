package umonaz.omnibus.seed.common.constant.query;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum InteriorInsertQuery {
    INTERIOR_VARIANT_QUERY(
            """
        INSERT INTO
        interior_variant (interior_variant_id, variant_type, variant_default_option_name, CREATED_AT, UPDATED_AT)
        VALUES (:id, :type, :defaultOptionName, :createdAt, :updatedAt)
        ON DUPLICATE KEY UPDATE
            variant_type = VALUES(variant_type),
            variant_default_option_name = VALUES(variant_default_option_name),
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "interior_variant",
            "interior_variant 엔티티의 벌크용 쿼리"),

    PROP_QUERY(
            """
        INSERT INTO
        interior (interior_id, INTERIOR_TYPE, name, image_id, is_paid, price, display_order, interior_variant_id, prop_width, prop_dx, prop_dy, prop_aspect_ratio, prop_ui_properties, prop_layer_order, CREATED_AT, UPDATED_AT )
        VALUES (:id, 'prop', :name, :imageId, :isPaid, :price, :displayOrder, :variantId, :width, :propDx, :propDy, :propAspectRatio, :propUiProperties, :layerOrder, :createdAt, :updatedAt )
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            image_id = VALUES(image_id),
            is_paid = VALUES(is_paid),
            price = VALUES(price),
            display_order = VALUES(display_order),
            interior_variant_id = VALUES(interior_variant_id),
            prop_width = VALUES(prop_width),
            prop_dx = VALUES(prop_dx),
            prop_dy = VALUES(prop_dy),
            prop_aspect_ratio = VALUES(prop_aspect_ratio),
            prop_ui_properties = VALUES(prop_ui_properties),
            prop_layer_order = VALUES(prop_layer_order),
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "interior",
            "interior 엔티티의 자식(prop)의 벌크용 쿼리"),

    INTERIOR_VARIANT_OPTION_QUERY(
            """
        INSERT INTO
        interior_variant_option (interior_variant_id, image_id, option_name, option_swatch_color, option_sort_order, option_is_paid, option_price)
        VALUES (:variantId, :imageId, :name, :swatchColor, :sortOrder, :isPaid, :price)
        ON DUPLICATE KEY UPDATE
            option_name = VALUES(option_name),
            option_swatch_color = VALUES(option_swatch_color),
            option_sort_order = VALUES(option_sort_order),
            option_is_paid = VALUES(option_is_paid),
            option_price = VALUES(option_price)
        """,
            "interior_variant_option",
            "interior_variant_option 엔티티의 벌크용 쿼리"),

    WALL_QUERY(
            """
        INSERT INTO interior (interior_id, interior_type, name, image_id, is_paid, price, display_order, wall_aspect_ratio, begin_x, begin_y, end_x, end_y, stops, colors, wall_ui_properties, created_at, updated_at)
        VALUES (:id, 'wall', :name, :imageId, :isPaid, :price, :displayOrder, :aspectRatio, :beginX, :beginY, :endX, :endY, :stops, :colors, :uiProperties, :createdAt, :updatedAt)
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            image_id = VALUES(image_id),
            is_paid = VALUES(is_paid),
            price = VALUES(price),
            display_order = VALUES(display_order),
            wall_aspect_ratio = VALUES(wall_aspect_ratio),
            begin_x = VALUES(begin_x),
            begin_y = VALUES(begin_y),
            end_x = VALUES(end_x),
            end_y = VALUES(end_y),
            stops = VALUES(stops),
            colors = VALUES(colors),
            wall_ui_properties = VALUES(wall_ui_properties),
            updated_at = VALUES(updated_at)
        """,
            "interior",
            "interior 엔티티의 자식(wall)의 벌크용 쿼리"),

    FLOOR_QUERY(
            """
        INSERT INTO interior (interior_id, interior_type, name, image_id, is_paid, price, display_order, floor_type, floor_pattern, floor_aspect_ratio, created_at, updated_at)
        VALUES (:id, 'floor', :name, :imageId, :isPaid, :price, :displayOrder, :floorType, :pattern, :aspectRatio, :createdAt, :updatedAt)
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            image_id = VALUES(image_id),
            is_paid = VALUES(is_paid),
            price = VALUES(price),
            display_order = VALUES(display_order),
            floor_type = VALUES(floor_type),
            floor_pattern = VALUES(floor_pattern),
            floor_aspect_ratio = VALUES(floor_aspect_ratio),
            updated_at = VALUES(updated_at)
        """,
            "interior",
            "interior 엔티티의 자식(floor)의 벌크용 쿼리");

    private final String query;

    private final String table;

    private final String description;
}
