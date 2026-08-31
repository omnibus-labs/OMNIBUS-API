package umonaz.omnibus.api.relation.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import umonaz.omnibus.api.relation.request.RelationPatchRequest;
import umonaz.omnibus.api.relation.request.RelationRequest;
import umonaz.omnibus.api.relation.response.FriendshipsRelationResponse;
import umonaz.omnibus.api.relation.response.RelationRequestsResponse;
import umonaz.omnibus.api.relation.response.RelationResponse;
import umonaz.omnibus.api.relation.response.RelationTargetUsersResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "relations", description = "친구(관계) API")
public interface RelationControllerSwagger {

    @Operation(
            description = "다른 사용자들이 나에게 보낸, 아직 처리되지 않은(pending) 친구 요청 목록을 조회합니다. "
                    + "보관 기간(기본 30일)이 지난 요청은 만료 처리되어 목록에서 제외되며, 만료된 요청은 수락/거절할 수 없습니다.",
            summary = "받은 친구 요청 목록 조회")
    public ApiEntity<RelationRequestsResponse> requestFindRelationsByReceived(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "내가 다른 사용자에게 보낸, 아직 처리되지 않은(pending) 친구 요청 목록을 조회합니다.<br><br>"
                    + "<b>응답 정책</b><br>"
                    + "대기중(pending) 상태의 요청만 반환합니다. 수락 / 거절 / 숨김 / 만료로 종료된 요청은 모두 동일하게 목록에서 제외되며, "
                    + "API는 이 네 가지를 구분하여 노출하지 않습니다. 즉 요청을 보낸 사용자는 항목이 사라진 사유(특히 상대방의 거절 여부)를 알 수 없습니다.<br>"
                    + "응답이 없는 요청도 보관 기간(기본 30일)이 지나면 만료되어 동일한 방식으로 사라지므로, "
                    + "'목록에 오래 남아있음 = 미응답, 갑자기 사라짐 = 거절' 과 같은 역추론이 불가능합니다.<br>"
                    + "거절 시 발신자에게 전송되는 알림도 존재하지 않으며, 응답의 상태 enum에 rejected / expired 값은 노출되지 않습니다.",
            summary = "보낸 친구 요청 목록 조회")
    public ApiEntity<RelationTargetUsersResponse> requestFindRelationsBySent(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userIdUuid);

    @Operation(description = "모든 친구 목록을 조회합니다.", summary = "모든 친구 목록 조회")
    public ApiEntity<FriendshipsRelationResponse> requestFindRelationsByConCluded(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "다른 사용자에게 친구를 요청합니다.<br><br>"
                    + "<b>관계명</b><br>"
                    + "relation 은 사용자가 직접 붙이는 자유 라벨입니다(\"아빠\", \"연인\", \"옛 동료\" 등). "
                    + "서버는 고정 분류를 두지 않으며, 앞뒤 공백을 제거한 뒤 1~10자여야 합니다. "
                    + "HTML 태그 문자(&lt;, &gt;)와 제어문자는 사용할 수 없습니다. "
                    + "enum 3종을 받던 시절의 키인 relationName 으로 보내도 동일하게 받지만, 신규 연동은 relation 을 사용해 주세요.<br><br>"
                    + "진행중(대기/수락)인 관계가 있으면 RELATION-002로 차단됩니다. "
                    + "거절 또는 만료로 종료된 상대에게는 다시 요청할 수 있으며, 동일 상대에게 보낼 수 있는 요청은 누적 3회로 제한됩니다. "
                    + "제한 초과 시 종료 사유(거절/만료)를 구분하지 않는 동일한 응답(RELATION-007)을 반환합니다.<br><br>"
                    + "<b>인연 인원 제한</b><br>"
                    + "이 시점에 검사하는 대상은 <b>요청을 보내는 본인</b>뿐이며, 상대방의 인원은 확인하지 않습니다. "
                    + "정원은 최대 50명이고, 수락 완료된 인연과 아직 보관 기간(기본 30일)이 남은 대기중 요청을 함께 셉니다. "
                    + "즉 보낸 요청은 수락 전이라도 자리를 선점하며, 거절·만료된 관계는 자리를 반납한 것으로 보아 제외됩니다.<br>"
                    + "이미 50명에 도달한 상태에서 요청하면 RELATION-001(400)을 반환합니다.",
            summary = "친구  요청")
    public ApiEntity<RelationResponse> requestCreateRelation(
            RelationRequest relationRequest, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "내가 보낸 친구 요청을 나의 '보낸 요청 목록'에서만 숨깁니다. "
                    + "요청 자체는 취소되지 않으며, 상대방의 받은 요청 목록과 알림에는 어떠한 영향도 없습니다. "
                    + "숨김 처리된 요청은 이후 보낸 요청 목록 조회(GET /api/relation/sent)에서 제외됩니다.",
            summary = "보낸 친구 요청 숨김")
    public ApiEntity<String> requestDismissSentRelation(
            @Parameter(description = "숨김 처리할 보낸 요청(relation)의 ID입니다.") @ValidUUID final String relationId,
            @Parameter(hidden = true) @LoginToken final UUID userId);

    @Operation(
            description = "인연을 끊거나, 내가 받은 친구 요청을 거절(삭제)합니다. "
                    + "이미 맺어진 인연(accepted)을 끊으면 양쪽 relation 이 한 트랜잭션에서 함께 삭제되므로 "
                    + "상대방의 인연 목록(GET /api/relation/friendships)에서도 즉시 사라지고, 이후 재신청이 가능합니다. "
                    + "아직 수락되지 않은 요청은 해당 요청만 삭제됩니다. "
                    + "관계의 당사자가 아니면 RELATION-003(400)을 반환합니다.",
            summary = "인연 끊기 / 받은 요청 거절")
    public ApiEntity<String> requestDeleteRelation(@ValidUUID final String relationId, final UUID userId);

    @Operation(
            description = "받은 친구 요청을 수락(status: accepted) 또는 거절(status: rejected)하거나,"
                    + " 상대와의 관계명(relation)을 수정합니다."
                    + " 관계명은 서버가 분류하지 않는 자유 라벨이며, 앞뒤 공백을 제거한 뒤 1~10자여야 합니다."
                    + " HTML 태그 문자(&lt;, &gt;)와 제어문자는 사용할 수 없고, 위반 시 400(VALIDATION_ERROR)을 반환합니다."
                    + " status와 relation 중 전달된 필드만 반영됩니다."
                    + " status에는 accepted / rejected만 지정할 수 있고, expired는 만료 배치가 사용하는 내부 상태이므로 요청으로 지정할 수 없습니다."
                    + " 거절하더라도 발신자에게 알림이 전송되지 않으며, 발신자의 보낸 요청 목록에서는 수락/만료와 동일하게 제외될 뿐 거절 사실은 노출되지 않습니다.<br><br>"
                    + "<b>인연 인원 제한</b><br>"
                    + "수락(status: accepted) 시점에 검사하는 대상은 <b>수락하는 본인</b>뿐입니다. 요청자는 신청 시점에 이미 검증했으므로 다시 확인하지 않습니다. "
                    + "정원 기준은 신청 시점과 동일하게 수락 완료된 인연 + 보관 기간이 남은 대기중 요청 합계 50명이며, "
                    + "이미 50명에 도달한 상태에서 수락하면 RELATION-001(400)을 반환하고 관계는 대기중으로 유지됩니다. "
                    + "이 경우 요청자에게는 어떠한 알림도 전송되지 않습니다.",
            summary = "친구 수락/거절 및 관계명 수정")
    public ApiEntity<RelationResponse> requestPatchRelation(
            @ValidUUID final String relationId,
            RelationPatchRequest relationPatchRequest,
            @Parameter(hidden = true) @LoginToken UUID userId);
}
