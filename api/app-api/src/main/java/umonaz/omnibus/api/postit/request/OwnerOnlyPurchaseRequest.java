package umonaz.omnibus.api.postit.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;

/**
 * 「문 주인에게만 공개」 유료 권한 구매 요청.
 *
 * @param paymentId 인앱 결제 식별자. 같은 값으로 다시 보내면 권한을 새로 적립하지 않는다
 */
public record OwnerOnlyPurchaseRequest(
        @Schema(
                        description = "인앱 결제 식별자. 같은 값으로 다시 요청하면 권한을 새로 적립하지 않고"
                                + " 현재 잔여 횟수를 그대로 돌려준다(멱등)."
                                + " 다른 사용자가 이미 쓴 값이면 postIt-009 로 거절한다.",
                        example = "mock_20260906_0001")
                @NotBlank(message = "결제 식별자는 필수입니다.", groups = Create.class)
                @Size(
                        max = OwnerOnlyEntitlement.MAX_PAYMENT_ID_LENGTH,
                        message = "결제 식별자가 너무 깁니다.",
                        groups = Create.class)
                String paymentId) {}
