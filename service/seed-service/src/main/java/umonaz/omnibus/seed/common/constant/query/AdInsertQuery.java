package umonaz.omnibus.seed.common.constant.query;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 전단지 이미지 카탈로그 벌크 UPSERT 문.
 *
 * <p>기본키를 명세의 key 에서 유도하므로 같은 항목은 항상 같은 행이다. IGNORE 가 아니라 UPDATE 인 이유는 문
 * 장식과 같다. 건너뛰면 명세에서 링크나 가중치를 고쳐도 데이터베이스가 옛 값을 들고 있어 명세가 진실이 아니게 된다.
 *
 * <p>운영자가 손으로 내린 이미지({@code active = 0})를 시드가 다시 켜지 않도록 active 는 덮지 않는다.
 * 명세는 「어떤 이미지가 있는지」를 정하고, 「지금 내보낼지」는 운영에서 정한다.
 */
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
