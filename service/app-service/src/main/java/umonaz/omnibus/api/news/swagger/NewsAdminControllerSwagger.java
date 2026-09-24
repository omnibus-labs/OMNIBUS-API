package umonaz.omnibus.api.news.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import umonaz.omnibus.api.news.request.NewsRequest;
import umonaz.omnibus.api.news.response.NewsDetailResponse;
import umonaz.omnibus.api.news.response.NewsListResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "admin-news", description = "운영자용 소식 관리 API. ADMIN 권한이 필요하다")
public interface NewsAdminControllerSwagger {

    @Operation(
            description = "초안까지 포함한 전체 소식을 최근 등록 순으로 내려준다."
                    + " publishedAt 이 null 이면 초안, 미래면 예약 게시다."
                    + " 사용자 목록과 달리 미읽음 개념이 없어 pagination.unreadCount 는 내려가지 않는다.",
            summary = "소식 전체 목록 조회(운영자)")
    public ApiEntity<NewsListResponse> requestFindAllNews(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 개수입니다. 기본 20, 최대 100.")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    @Max(value = 100, message = "최댓값이 100입니다.")
                    Integer pageSize);

    @Operation(
            description = "게시 여부와 무관하게 소식 하나를 읽는다. 초안을 고치려면 먼저 보여야 한다." + " 없으면 NEWS-001(404) 이다.",
            summary = "소식 상세 조회(운영자)")
    public ApiEntity<NewsDetailResponse> requestFindAnyNews(@ValidUUID String newsId);

    @Operation(
            description = "소식을 초안으로 등록한다. 등록만으로는 사용자에게 뜨지 않는다 —"
                    + " 쓰다 만 소식이 저장하자마자 뜨면 되돌릴 방법이 없기 때문이다. 게시는 publish 로 따로 부른다."
                    + " contentType 이 NATIVE 면 body 가, WEBVIEW 면 linkUrl 이 필요하다. 쓰지 않는 쪽은 저장되지 않는다."
                    + " linkUrl 은 http · https 스킴과 호스트를 요구한다 — 앱이 이 값을 그대로 웹뷰에 넘기므로"
                    + " javascript: · intent: · file: 은 NEWS-003(400) 으로 막는다."
                    + " 제목이 비었거나 100자를 넘거나 NATIVE 인데 본문이 없으면 NEWS-002(400) 이다.",
            summary = "소식 등록(운영자)")
    public ApiEntity<NewsDetailResponse> requestCreateNews(NewsRequest newsRequest);

    @Operation(
            description = "소식 내용을 통째로 바꾼다. 등록과 같은 형태를 받으며 보내지 않은 필드는 비워진다."
                    + " 필드별 부분 반영을 하지 않는 것은 종류에 따라 유효한 조합이 다르기 때문이다 —"
                    + " WEBVIEW 를 NATIVE 로 바꾸면서 본문만 보내면 링크가 남아 「본문도 있고 링크도 있는」 소식이 된다."
                    + " 게시 시각은 건드리지 않는다. 오타 하나를 고쳤다고 이미 게시된 소식이 목록 맨 위로 다시 올라오지 않는다."
                    + " 검증 실패는 등록과 같은 NEWS-002 · NEWS-003 이고, 없으면 NEWS-001(404) 이다.",
            summary = "소식 수정(운영자)")
    public ApiEntity<NewsDetailResponse> requestPatchNews(@ValidUUID String newsId, NewsRequest newsRequest);

    @Operation(
            description = "소식을 게시한다. 이 시각부터 사용자 목록에 뜨고 미읽음 수에 잡힌다."
                    + " 이미 게시된 소식에 다시 불러도 처음 게시 시각을 유지한다 — 목록 순서가 흔들리지 않게 하기 위해서다.",
            summary = "소식 게시(운영자)")
    public ApiEntity<NewsDetailResponse> requestPublishNews(@ValidUUID String newsId);

    @Operation(
            description = "게시를 내린다. 사용자 목록과 미읽음 수에서 빠진다." + " 읽음 기록은 지우지 않는다 — 다시 올렸을 때 이미 본 사람에게 새 소식이 되면 안 된다.",
            summary = "소식 게시 내림(운영자)")
    public ApiEntity<NewsDetailResponse> requestUnpublishNews(@ValidUUID String newsId);
}
