package umonaz.omnibus.api.news.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import umonaz.omnibus.api.news.response.NewsDetailResponse;
import umonaz.omnibus.api.news.response.NewsListResponse;
import umonaz.omnibus.api.notification.response.UnreadCountResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "news", description = "알림 페이지 > 소식 탭 API")
public interface NewsControllerSwagger {

    @Operation(
            description = "게시된 소식을 최근 게시 순으로 내려준다. 아직 게시하지 않았거나 게시 시각이 미래인 소식은 빠진다."
                    + " 내가 알림함에서 지운 소식도 빠진다."
                    + " 각 항목의 read 로 이미 읽은 소식을 가른다 — 앱이 읽은 ID 를 단말에 적어 둘 필요가 없다."
                    + " 본문과 링크는 목록에 싣지 않는다. 상세를 열지 않은 사용자에게 웹뷰 주소가 미리 나가지 않게 하기 위해서다."
                    + " pagination.unreadCount 가 MyDoor 뱃지에 쓰는 미읽음 수이며,"
                    + " pagination.totalElements(목록 전체 건수)와는 다른 값이다.",
            summary = "소식 목록 조회")
    public ApiEntity<NewsListResponse> requestFindNews(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 개수입니다. 기본 20, 최대 100.")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    @Max(value = 100, message = "최댓값이 100입니다.")
                    Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "MyDoor AppBar 뱃지에 쓰는 소식 미읽음 수. 목록 조회와 같은 조건으로 센다 —"
                    + " 지운 소식과 아직 게시되지 않은 소식은 세지 않는다."
                    + " 목록을 이미 받아 왔다면 응답의 pagination.unreadCount 와 같은 값이라 따로 부르지 않아도 된다.",
            summary = "소식 미읽음 수 조회")
    public ApiEntity<UnreadCountResponse> requestCountUnreadNews(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "소식 상세. contentType 에 따라 본문 또는 링크 하나만 온다 —"
                    + " NATIVE 면 body 로 앱이 직접 그리고, WEBVIEW 면 linkUrl 을 웹뷰로 띄운다."
                    + " linkUrl 은 서버가 http · https 스킴과 호스트를 확인한 주소만 저장한다."
                    + " 아직 게시하지 않은 소식은 NEWS-001(404) 이다 — 없는 소식과 같은 답이라"
                    + " ID 를 훑어도 게시 전 공지의 존재를 알 수 없다."
                    + " 이 API 는 읽음 처리를 하지 않는다. 상세 진입 시 POST /api/news/{newsId}/read 를 함께 부른다.",
            summary = "소식 상세 조회")
    public ApiEntity<NewsDetailResponse> requestFindNewsDetail(
            @ValidUUID String newsId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "소식 탭에 들어올 때 부르는 일괄 읽음 처리. 게시된 소식을 모두 읽음으로 바꾼다."
                    + " 호출 뒤 미읽음 수는 0 이므로 응답 본문 없이 성공만 내려준다."
                    + " 이미 읽은 소식의 읽은 시각은 그대로고, 지운 소식은 지운 채로 남는다. 여러 번 불러도 결과가 같다.",
            summary = "소식 일괄 읽음")
    public ApiEntity<Void> requestReadAllNews(@Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "소식 하나를 읽음으로 바꾼다. 상세 진입 시 부른다."
                    + " 여러 번 불러도 처음 읽은 시각을 유지하며, 이미 지운 소식에 불러도 지움은 풀리지 않는다."
                    + " 없거나 아직 게시하지 않은 소식이면 NEWS-001(404) 이다.",
            summary = "소식 개별 읽음")
    public ApiEntity<Void> requestReadNews(
            @ValidUUID String newsId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "소식을 내 알림함에서 지운다. 소식 자체는 남고 내 목록과 뱃지에서만 빠진다."
                    + " 읽지 않은 소식을 바로 지워도 미읽음 수에서 함께 빠진다 —"
                    + " 목록에 없는 건수가 뱃지에 남으면 지울 방법이 없어지기 때문이다."
                    + " 여러 번 불러도 결과가 같고, 없거나 아직 게시하지 않은 소식이면 NEWS-001(404) 이다.",
            summary = "소식 삭제")
    public ApiEntity<Void> requestDismissNews(
            @ValidUUID String newsId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
