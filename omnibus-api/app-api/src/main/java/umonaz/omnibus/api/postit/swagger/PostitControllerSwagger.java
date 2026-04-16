package umonaz.omnibus.api.postit.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.api.postit.request.PostitsRequest;
import umonaz.omnibus.api.postit.response.PostitResponse;
import umonaz.omnibus.api.postit.response.PostitResponses;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "postit", description = "포스트잇 API")
public interface PostitControllerSwagger {

    @Operation(description = "피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임", summary = "포스트잇 생성")
    public ApiEntity<PostitResponse> requestCreatePostit( PostitsRequest postitsRequest ,@ValidUUID String id);

    @Operation(description = "사용자의 문 포스트잇 조회", summary = "사용자 문 ID로 포스트잇 조회")
    public ApiEntity<PostitResponses> requestFindPostitForUser(@ValidUUID String id);

    @Operation(description = "특정 포스트잇 조회", summary = "포스트잇 ID로 포스트잇 조회")
    public ApiEntity<PostitResponse> requestFindPostit(@ValidUUID String id);

    @Operation(description = "내 문(My Door)에 붙어있는 특정 포스트잇 보관", summary = "사용자 문 ID와 포스트잇 아이디로 포스트잇 보관")
    public ApiEntity<String> requestArchivePostit(@ValidUUID String postitId,@ValidUUID String doorId );

    @Operation(description = "내 문(My Door)에 붙어있는 특정 포스트잇 패치", summary = "사용자 ID로 포스트잇 패치")
    public ApiEntity<PostitResponse> requestPatchPostit(PostitsRequest postitsRequest, @ValidUUID String id);
}
