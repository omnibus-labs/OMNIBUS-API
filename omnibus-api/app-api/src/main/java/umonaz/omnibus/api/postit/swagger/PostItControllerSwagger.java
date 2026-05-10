package umonaz.omnibus.api.postit.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.postit.request.PostItsRequest;
import umonaz.omnibus.api.postit.response.PostItResponse;
import umonaz.omnibus.api.postit.response.PostItResponseDetail;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.support.LoginUser;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "postIt", description = "포스트잇 API")
public interface PostItControllerSwagger {

    @Operation(description = "피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임", summary = "포스트잇 생성")
    ApiEntity<PostItResponse> requestCreatePostIt(
            PostItsRequest postitsRequest, @ValidUUID String id, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "사용자의 문 포스트잇 조회", summary = "사용자 문 ID로 포스트잇 조회")
    ApiEntity<PostItResponseDetail> requestFindPostItForUser(@ValidUUID String id);

    @Operation(description = "특정 포스트잇 조회", summary = "포스트잇 ID로 포스트잇 조회")
    ApiEntity<PostItResponse> requestFindPostIt(@ValidUUID String id);

    @Operation(description = "내 문(My Door)에 붙어있는 포스트잇 보관", summary = "현재 사용자 포스트잇 아이디로 포스트잇 보관")
    ApiEntity<String> requestArchivePostIt(
            @ValidUUID String postitId, @Parameter(hidden = true) @LoginUser Users loginUser);

    @Operation(description = "내 문(My Door)에 붙어있는 특정 포스트잇 패치", summary = "사용자 ID로 포스트잇 패치")
    ApiEntity<PostItResponse> requestPatchPostIt(
            PostItsRequest postitsRequest,
            @ValidUUID String id,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
