package umonaz.omnibus.seed.common.constant.query;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum AdInsertQuery {
    AD_IMAGE_QUERY(
            """
        INSERT INTO
        ad_image (ad_image_id, ad_campaign_id, image_id, link_url, weight, active, CREATED_AT, UPDATED_AT)
        VALUES (:id, :campaignId, :imageId, :linkUrl, :weight, :active, :createdAt, :updatedAt)
        ON DUPLICATE KEY UPDATE
            image_id = VALUES(image_id),
            link_url = VALUES(link_url),
            weight = VALUES(weight),
            UPDATED_AT = VALUES(UPDATED_AT)
        """,
            "ad_image",
            "문에 붙는 전단지 이미지 카탈로그의 벌크용 쿼리");

    private final String query;
    private final String table;
    private final String description;
}
