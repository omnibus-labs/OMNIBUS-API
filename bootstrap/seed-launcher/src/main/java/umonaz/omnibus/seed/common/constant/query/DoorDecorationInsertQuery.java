package umonaz.omnibus.seed.common.constant.query;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 문 장식 벌크 UPSERT 문.
 *
 * <p>기본키를 명세의 key 에서 유도하므로 같은 항목은 항상 같은 행이 된다. 처음 보는 것은 들어가고, 이미 있는 것은 명세의 현재 값으로 덮인다.
 *
 * <p>IGNORE 가 아니라 UPDATE 인 이유가 있다. 건너뛰면 명세에서 이름이나 색을 고쳐도 데이터베이스는 옛날 값을 그대로 들고 있어, 명세 파일이 진실이 아니게 된다.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoorDecorationInsertQuery {
    PAINT_QUERY(
            """
        INSERT INTO
        door_decoration (door_element_id, DOOR_ELEMENT_TYPE, name, image_id, is_paid, price ,handle_color_name, paint_aspect_ratio, begin_x, begin_y, end_x, end_y, stops, colors, CREATED_AT, UPDATED_AT  )
        VALUES (:id, 'paint', :name, :imageId, :isPaid, :price, :handleColorName, :paintAspectRatio, :beginX, :beginY, :endX, :endY, :stops, :colors, :createdAt, :updatedAt  )
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            image_id = VALUES(image_id),
            is_paid = VALUES(is_paid),
            price = VALUES(price),
            handle_color_name = VALUES(handle_color_name),
            paint_aspect_ratio = VALUES(paint_aspect_ratio),
            begin_x = VALUES(begin_x),
            begin_y = VALUES(begin_y),
            end_x = VALUES(end_x),
            end_y = VALUES(end_y),
            stops = VALUES(stops),
            colors = VALUES(colors),
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "door_decoration",
            "door_decoration 엔티티의 자식(paint)의 벌크용 쿼리"),

    HANDLE_QUERY(
            """
        INSERT INTO
        door_decoration (door_element_id, DOOR_ELEMENT_TYPE, name, image_id, is_paid, price, handle_dx, handle_dy, size, ui_properties,  CREATED_AT, UPDATED_AT )
        VALUES (:id, 'handle', :name, :imageId, :isPaid, :price, :handleDx, :handleDy, :size, :uiProperties, :createdAt, :updatedAt )
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            image_id = VALUES(image_id),
            is_paid = VALUES(is_paid),
            price = VALUES(price),
            handle_dx = VALUES(handle_dx),
            handle_dy = VALUES(handle_dy),
            size = VALUES(size),
            ui_properties = VALUES(ui_properties),
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "door_decoration",
            "door_decoration 엔티티의 자식(handle)의 벌크용 쿼리"),

    HANDLE_VARIANT_QUERY(
            """
        INSERT INTO
        handle_variant (handle_id, image_id, slot, CREATED_AT, UPDATED_AT )
        VALUES (:handleId, :imageId, :slot, :createdAt, :updatedAt )
        ON DUPLICATE KEY UPDATE
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "handle_variant",
            "handle_variant 엔티티 벌크용 쿼리"),

    SIGN_QUERY(
            """
        INSERT INTO
        door_decoration (door_element_id, DOOR_ELEMENT_TYPE, name, image_id, is_paid, price, sign_width, sign_dx, sign_dy, sign_aspect_ratio, CREATED_AT, UPDATED_AT )
        VALUES (:id, 'sign', :name, :imageId, :isPaid, :price, :width, :signDx, :signDy, :signAspectRatio, :createdAt, :updatedAt )
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            image_id = VALUES(image_id),
            is_paid = VALUES(is_paid),
            price = VALUES(price),
            sign_width = VALUES(sign_width),
            sign_dx = VALUES(sign_dx),
            sign_dy = VALUES(sign_dy),
            sign_aspect_ratio = VALUES(sign_aspect_ratio),
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "door_decoration",
            "door_decoration 엔티티의 자식(sign)의 벌크용 쿼리");

    private final String query;

    /** 삽입 건수를 세는 대상 테이블. */
    private final String table;

    private final String description;
}
