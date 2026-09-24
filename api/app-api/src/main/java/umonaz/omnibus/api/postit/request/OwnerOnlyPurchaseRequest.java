package umonaz.omnibus.api.postit.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;

/**
 * 「문 주인에게만 공개」 유료 권한 구매 요청.
 *
 * <p>「무엇을 냈는가」는 이 본문에 없다. 오픈 베타 동안 자격은 보상형 광고 시청 기록(AdMob SSV)이 판정하며,
 * 서버가 로그인 사용자로 그 기록을 찾는다. {@code paymentId} 는 재시도를 가려내는 멱등 키로만 남는다.
 *
 * @param paymentId 요청 식별자(멱등 키). 선택이며, 같은 값으로 다시 보내면 권한을 새로 적립하지 않는다
 */
public record OwnerOnlyPurchaseRequest(
        @Schema(
                        description = "요청 식별자(멱등 키). 같은 값으로 다시 요청하면 권한을 새로 적립하지 않고"
                                + " 현재 잔여 횟수를 그대로 돌려준다."
                                + " 다른 사용자가 이미 쓴 값이면 postIt-009 로 거절한다."
                                + " 선택이며, 보내지 않으면 소비한 SSV 리워드의 transaction_id 가 멱등 키가 된다."
                                + " 이 값만으로는 권한이 적립되지 않는다 — 자격은 보상형 광고 시청 기록이 판정한다.",
                        example = "mock_20260906_0001",
                        nullable = true)
                @Size(
                        max = OwnerOnlyEntitlement.MAX_PAYMENT_ID_LENGTH,
                        message = "요청 식별자가 너무 깁니다.",
                        groups = Create.class)
                String paymentId) {}
