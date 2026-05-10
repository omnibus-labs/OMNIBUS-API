package umonaz.omnibus.seed.common.constant.query;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoorDecorationInsertQuery {
    PAINT_QUERY(
            """
        INSERT INTO
        door_decoration (door_element_id, DOOR_ELEMENT_TYPE, name, image_id, is_paid, price ,handle_color_name, paint_aspect_ratio, begin_x, begin_y, end_x, end_y, stops, colors, CREATED_AT, UPDATED_AT  )
        VALUES (:id, 'paint', :name, :imageId, :isPaid, :price, :handleColorName, :paintAspectRatio, :beginX, :beginY, :endX, :endY, :stops, :colors, :createdAt, :updatedAt  )
        """,
            "paint",
            "door_decoration 엔티티의 자식(paint)의 벌크용 쿼리"),

    HANDLE_QUERY(
            """
        INSERT INTO
        door_decoration (door_element_id, DOOR_ELEMENT_TYPE, name, image_id, is_paid, price, handle_dx, handle_dy, size, ui_properties,  CREATED_AT, UPDATED_AT )
        VALUES (:id, 'handle', :name, :imageId, :isPaid, :price, :handleDx, :handleDy, :size, :uiProperties, :createdAt, :updatedAt )
        """,
            "handle",
            "door_decoration 엔티티의 자식(handle)의 벌크용 쿼리"),

    HANDLE_VARIANT_QUERY(
            """
        INSERT INTO
        handle_variant (handle_id, image_id, slot, CREATED_AT, UPDATED_AT )
        VALUES (:handleId, :imageId, :slot, :createdAt, :updatedAt )
        """,
            "handle_variant",
            "handle_variant 엔티티 벌크용 쿼리"),

    SIGN_QUERY(
            """
        INSERT INTO
        door_decoration (door_element_id, DOOR_ELEMENT_TYPE, name, image_id, is_paid, price, sign_width, sign_dx, sign_dy, sign_aspect_ratio, CREATED_AT, UPDATED_AT )
        VALUES (:id, 'sign', :name, :imageId, :isPaid, :price, :width, :signDx, :signDy, :signAspectRatio, :createdAt, :updatedAt )
        """,
            "sign",
            "door_decoration 엔티티의 자식(sign)의 벌크용 쿼리");

    private final String query;

    private final String type;

    private final String description;
}
