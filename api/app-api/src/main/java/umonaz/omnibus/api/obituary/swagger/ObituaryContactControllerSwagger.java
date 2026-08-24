package umonaz.omnibus.api.obituary.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.obituary.request.ObituaryContactCreateRequest;
import umonaz.omnibus.api.obituary.response.ObituaryContactCountResponse;
import umonaz.omnibus.api.obituary.response.ObituaryContactResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "obituary-contacts", description = "부고 연락처(설정 > 주소록) API")
public interface ObituaryContactControllerSwagger {

    @Operation(
            description = "로그인 사용자가 등록한 부고 연락처를 최근 등록 순으로 내려준다."
                    + " 설정 > 주소록 화면이 쓰며, 각 항목에서 삭제 API 로 이어진다."
                    + " 비회원 항목은 phoneNumber 만, 회원 항목은 member 만 채워져 온다.",
            summary = "부고 연락처 목록 조회")
    public ApiEntity<List<ObituaryContactResponse>> requestFindObituaryContacts(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "부고 연락처 인원 수만 내려준다." + " 개수만 필요한 화면이 목록 전체를 받지 않도록 목록 API 와 따로 둔다.",
            summary = "부고 연락처 인원 수 조회")
    public ApiEntity<ObituaryContactCountResponse> requestCountObituaryContacts(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "부고 연락처를 추가한다."
                    + " 아직 아우나를 쓰지 않는 사람은 phoneNumber 로, 회원은 userCode 로 지정한다. 둘 중 하나만 보내야 하고, 둘 다 보내거나 둘 다 비우면 400 이다."
                    + " phoneNumber 는 하이픈이 있어도 되며 서버가 숫자만 남겨 저장한다."
                    + " 고유번호에 해당하는 회원이 없으면 USER-003, 본인 고유번호면 OBITUARY-CONTACT-007,"
                    + " 이미 주소록에 있는 사람이면 OBITUARY-CONTACT-005 로 막는다.",
            summary = "부고 연락처 추가")
    public ApiEntity<ObituaryContactResponse> requestAddObituaryContact(
            @Parameter(hidden = true) @LoginToken UUID loginUserId,
            ObituaryContactCreateRequest obituaryContactCreateRequest);

    @Operation(
            description = "부고 연락처를 지운다."
                    + " 본인이 등록한 항목만 지울 수 있다. 없는 항목은 OBITUARY-CONTACT-004(404),"
                    + " 남이 등록한 항목은 OBITUARY-CONTACT-006(403) 이다.",
            summary = "부고 연락처 삭제")
    public ApiEntity<Void> requestDeleteObituaryContact(
            @ValidUUID String contactId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
