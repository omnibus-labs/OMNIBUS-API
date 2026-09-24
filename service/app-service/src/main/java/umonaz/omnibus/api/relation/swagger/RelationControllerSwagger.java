package umonaz.omnibus.api.relation.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import umonaz.omnibus.api.relation.request.RelationPatchRequest;
import umonaz.omnibus.api.relation.request.RelationRequest;
import umonaz.omnibus.api.relation.response.FriendshipsRelationResponse;
import umonaz.omnibus.api.relation.response.RelationReadResponse;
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
                    + "보관 기간(기본 30일)이 지난 요청은 만료 처리되어 목록에서 제외되며, 만료된 요청은 수락/거절할 수 없습니다.<br><br>"
                    + "<b>확인(읽음) 상태</b><br>"
                    + "각 항목의 isRead 는 요청을 확인했는지, readAt 은 확인한 시각입니다. "
                    + "확인 전에는 isRead=false, readAt=null 이며, 확인 상태는 서버에 저장되므로 "
                    + "앱을 다시 켜거나 다른 기기로 로그인해도 동일하게 내려옵니다.<br><br>"
                    + "<b>미확인 건수</b><br>"
                    + "pagination.unreadCount 는 현재 페이지가 아니라 목록 전체에서 아직 확인하지 않은 건수입니다. "
                    + "알림 뱃지와 요청 탭의 빨간 점은 이 값을 사용하세요. "
                    + "pagination.totalElements 는 기존과 동일하게 확인 여부를 가리지 않은 전체 대기중 건수이며, 목록 표시용입니다. "
                    + "수락 / 거절 / 만료된 요청은 목록과 unreadCount 에서 함께 빠지므로, 요청을 처리하면 뱃지도 같이 줄어듭니다.",
            summary = "받은 친구 요청 목록 조회")
    public ApiEntity<RelationRequestsResponse> requestFindRelationsByReceived(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "내가 다른 사용자에게 보낸 친구 요청 목록을 조회합니다. 신청한 시점부터 목록에 남습니다.<br><br>"
                    + "<b>응답 정책</b><br>"
                    + "대기중(pending)인 요청과 상대가 수락한(accepted) 요청을 함께 반환합니다. "
                    + "수락되어도 목록에서 사라지지 않으므로, 발신자는 자신이 보낸 요청 이력을 계속 확인할 수 있습니다. "
                    + "목록에서 지우려면 숨김(POST /api/relation/sent/{relationId}/dismiss)을 호출하세요. "
                    + "숨김 처리 전까지는 앱을 다시 켜도 동일하게 내려옵니다.<br>"
                    + "각 항목의 status 는 pending 또는 accepted 이며, 클라이언트는 이 값으로 대기 / 수락 표시를 구분하면 됩니다.<br><br>"
                    + "<b>거절 / 만료</b><br>"
                    + "거절 / 만료로 종료된 요청은 숨김 처리한 요청과 동일하게 목록에서 제외되며, API는 이 셋을 구분하여 노출하지 않습니다. "
                    + "즉 요청을 보낸 사용자는 항목이 사라진 사유(특히 상대방의 거절 여부)를 알 수 없습니다.<br>"
                    + "응답이 없는 요청도 보관 기간(기본 30일)이 지나면 만료되어 동일한 방식으로 사라지므로, "
                    + "'목록에 오래 남아있음 = 미응답, 갑자기 사라짐 = 거절' 과 같은 역추론이 불가능합니다.<br>"
                    + "거절 시 발신자에게 전송되는 알림도 존재하지 않으며, status 에 rejected / expired 값은 노출되지 않습니다.<br>"
                    + "보관 기간은 응답을 기다리는 동안에만 적용되므로, 수락된 요청은 30일이 지나도 목록에 남습니다.",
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
                    + "숨김 처리된 요청은 이후 보낸 요청 목록 조회(GET /api/relation/sent)에서 제외됩니다.<br><br>"
                    + "<b>대상</b><br>"
                    + "목록에 노출되는 대기중(pending) 요청과 수락된(accepted) 요청을 숨길 수 있습니다. "
                    + "수락된 요청을 숨겨도 <b>인연은 그대로 유지</b>되어 인연 목록(GET /api/relation/friendships)에는 남습니다. "
                    + "인연을 끊으려면 DELETE /api/relation/{id} 를 사용하세요.<br>"
                    + "애초에 목록에 노출되지 않는 거절 / 만료된 요청은 숨길 대상이 아니므로 RELATION-005(400)를 반환합니다.",
            summary = "보낸 친구 요청 숨김")
    public ApiEntity<String> requestDismissSentRelation(
            @Parameter(description = "숨김 처리할 보낸 요청(relation)의 ID입니다.") @ValidUUID final String relationId,
            @Parameter(hidden = true) @LoginToken final UUID userId);

    @Operation(
            description = "내가 받은 친구 요청을 확인(읽음) 처리합니다. 앱에서 타일 / 프로필 / 인연 맺기로 요청을 확인한 시점에 호출하세요.<br><br>"
                    + "요청의 상태(pending)는 그대로 유지되며 확인 시각만 기록됩니다. 수락 / 거절과는 완전히 독립이고, "
                    + "발신자에게는 어떠한 알림도 전송되지 않아 상대는 확인 여부를 알 수 없습니다.<br><br>"
                    + "<b>멱등성</b><br>"
                    + "이미 확인한 요청에 다시 호출해도 200을 반환하며, 최초 확인 시각(readAt)은 덮어쓰지 않습니다.<br><br>"
                    + "<b>오류</b><br>"
                    + "요청의 수신자 본인만 호출할 수 있습니다. 수신자가 아니거나 없는 요청이면 RELATION-003(400)을 반환합니다. "
                    + "이미 수락 / 거절되었거나 보관 기간이 지나 만료된 요청은 확인할 대상이 아니므로 RELATION-005(400)을 반환합니다. "
                    + "두 경우 모두 목록에서 이미 사라진 요청이므로, 클라이언트는 목록을 다시 조회해 뱃지를 갱신하면 됩니다. "
                    + "호출이 실패하더라도 요청 상태에는 영향이 없으므로 그대로 재시도할 수 있습니다.",
            summary = "받은 친구 요청 확인(읽음)")
    public ApiEntity<RelationReadResponse> requestReadReceivedRelation(
            @Parameter(description = "확인 처리할 받은 요청(relation)의 ID입니다.") @ValidUUID final String relationId,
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
                    + " 거절하더라도 발신자에게 알림이 전송되지 않으며, 발신자의 보낸 요청 목록에서는 만료와 동일하게 제외될 뿐 거절 사실은 노출되지 않습니다."
                    + " 수락한 요청은 발신자의 보낸 요청 목록에 status: accepted 로 남습니다.<br><br>"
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
