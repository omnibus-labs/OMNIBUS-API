package umonaz.omnibus.api.postit.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.domain.model.constant.PostItProductType;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 포스트잇 「추가 작성 1회」 크레딧 구매 요청.
 *
 * <p>「무엇을 냈는가」는 이 본문에 없다. 오픈 베타 동안 자격은 보상형 광고 시청 기록(AdMob SSV)이 판정하며,
 * 서버가 로그인 사용자와 {@code targetUserId} 로 그 기록을 찾는다. {@code paymentId} 는 재시도를 가려내는
 * 멱등 키로만 남는다 — 이 값만으로는 크레딧이 적립되지 않는다.
 *
 * @param targetUserId 크레딧을 쓸 문의 주인. 크레딧은 이 문에만 쓸 수 있다
 * @param paymentId 요청 식별자(멱등 키). 선택이며, 같은 값으로 다시 보내면 크레딧을 새로 적립하지 않는다
 * @param productType 상품 종류. 지금은 {@code EXTRA_ATTACH} 하나뿐이다
 */
public record PostItAttachPurchaseRequest(
        @Schema(
                        description = "크레딧을 쓸 문 주인의 사용자 ID. 크레딧은 이 문에만 쓸 수 있다",
                        example = "550e8400-e29b-41d4-a716-446655440000")
                @NotBlank(message = "문 주인의 사용자 ID 는 필수입니다.", groups = Create.class)
                @ValidUUID(groups = Create.class)
                String targetUserId,
        @Schema(
                        description = "요청 식별자(멱등 키). 같은 값으로 다시 요청하면 크레딧을 새로 적립하지 않고"
                                + " 현재 잔여를 그대로 돌려준다."
                                + " 다른 사용자나 다른 문에 이미 쓴 값이면 postIt-009 로 거절한다."
                                + " 선택이며, 보내지 않으면 소비한 SSV 리워드의 transaction_id 가 멱등 키가 된다."
                                + " 이 값만으로는 크레딧이 적립되지 않는다 — 자격은 보상형 광고 시청 기록이 판정한다.",
                        example = "mock_20260913_0001",
                        nullable = true)
                @Size(
                        max = PostItAttachCredit.MAX_PAYMENT_ID_LENGTH,
                        message = "요청 식별자가 너무 깁니다.",
                        groups = Create.class)
                String paymentId,
        @Schema(description = "상품 종류. 지금은 EXTRA_ATTACH(추가 작성 1회) 하나뿐이다", example = "EXTRA_ATTACH")
                @NotNull(message = "상품 종류는 필수입니다.", groups = Create.class) PostItProductType productType) {

    public UUID toTargetUserId() {
        return UUID.fromString(targetUserId);
    }
}
