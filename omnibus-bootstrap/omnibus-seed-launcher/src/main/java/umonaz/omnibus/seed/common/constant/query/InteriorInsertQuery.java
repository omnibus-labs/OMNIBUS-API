package umonaz.omnibus.seed.common.constant.query;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum InteriorInsertQuery {

    PROP_QUERY(
        """
        INSERT INTO
        interior (interior_id, INTERIOR_TYPE, name, image_id, is_paid, price ,interior_variant_id, prop_width, prop_dx, prop_dy, prop_aspect_ratio, prop_ui_properties, prop_layer_order, CREATED_AT, UPDATED_AT )
        VALUES (:id, 'prop', :name, :imageId, :isPaid, :price, :variantId, :width, :propDx, :propDy, :propAspectRatio, :propUiProperties, :layerOrder, :createdAt, :updatedAt )
        """,
        "prop",
        "interior 엔티티의 자식(prop)의 벌크용 쿼리"
    ),

    INTERIOR_VARIANT_QUERY(
        """
        INSERT INTO
        interior_variant (interior_variant_id, variant_type, variant_default_option_name, CREATED_AT, UPDATED_AT)
        VALUES (:id, :type, :defaultOptionName, :createdAt, :updatedAt)
        """,
        "interior_variant",
        "interior_variant 엔티티의 벌크용 쿼리"
    ),

    INTERIOR_VARIANT_OPTION_QUERY(
        """
        INSERT INTO
        interior_variant_option (interior_variant_id, image_id, option_name, option_is_paid, option_price)
        VALUES (:variantId, :imageId, :name, :isPaid, :price)
        """,
        "interior_variant_option",
        "interior_variant_option 엔티티의 벌크용 쿼리"
    );

    private final String query;

    private final String type;

    private final String description;
}
