package umonaz.omnibus.api.news.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.utils.KstTime;

/**
 * 소식 목록에 뜨는 한 줄.
 *
 * <p>본문과 링크는 싣지 않는다. 목록은 제목과 시각만 그리고, WEBVIEW 소식의 주소를 목록에 미리 내려 주면
 * 상세를 열지 않은 사용자에게까지 나간다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class NewsSummaryResponse {

    @Schema(description = "소식 ID. 상세·읽음·삭제 API 의 경로 값이다", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String newsId;

    @Schema(description = "제목", example = "9월 업데이트 안내")
    private final String title;

    @Schema(description = "상세를 앱이 직접 그릴지(NATIVE) 웹뷰로 띄울지(WEBVIEW)", example = "NATIVE")
    private final NewsContentType contentType;

    @Schema(description = "게시 시각(KST). 목록 정렬 기준이다", example = "2026-09-17T10:00:00+09:00")
    private final String publishedAt;

    @Schema(description = "이미 읽은 소식인지", example = "false")
    private final boolean read;

    public static NewsSummaryResponse of(final NewsSummary news) {
        return NewsSummaryResponse.builder()
                .newsId(news.newsId().toString())
                .title(news.title())
                .contentType(news.contentType())
                .publishedAt(KstTime.iso(news.publishedAt()))
                .read(news.read())
                .build();
    }
}
