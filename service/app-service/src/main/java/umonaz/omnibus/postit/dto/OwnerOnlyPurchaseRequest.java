package umonaz.omnibus.postit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;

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
