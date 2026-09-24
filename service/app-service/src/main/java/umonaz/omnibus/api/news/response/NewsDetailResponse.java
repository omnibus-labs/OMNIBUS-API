package umonaz.omnibus.api.news.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.news.projection.NewsDetail;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.utils.KstTime;

/**
 * 소식 상세.
 *
 * <p>{@code contentType} 에 따라 {@code body} 와 {@code linkUrl} 중 하나만 온다. 저장할 때 나머지 한쪽을
 * 비우므로 「본문도 있고 링크도 있는」 소식은 만들어지지 않는다. 앱은 이 값 하나로 화면을 고르면 된다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class NewsDetailResponse {

    @Schema(description = "소식 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String newsId;

    @Schema(description = "제목", example = "9월 업데이트 안내")
    private final String title;

    @Schema(description = "본문을 앱이 직접 그릴지(NATIVE) 웹뷰로 띄울지(WEBVIEW)", example = "NATIVE")
    private final NewsContentType contentType;

    @Schema(description = "NATIVE 소식의 본문. WEBVIEW 면 응답에서 빠진다", example = "9월 업데이트로 소품이 추가되었어요.", nullable = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String body;

    @Schema(
            description = "WEBVIEW 소식이 여는 주소. NATIVE 면 응답에서 빠진다. http · https 만 저장된다",
            example = "https://omnibus.example.com/news/2026-09",
            nullable = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String linkUrl;

    @Schema(description = "게시 시각(KST). 아직 게시하지 않았으면 null", example = "2026-09-17T10:00:00+09:00", nullable = true)
    private final String publishedAt;

    public static NewsDetailResponse of(final NewsDetail news) {
        return NewsDetailResponse.builder()
                .newsId(news.newsId().toString())
                .title(news.title())
                .contentType(news.contentType())
                .body(news.body())
                .linkUrl(news.linkUrl())
                .publishedAt(KstTime.iso(news.publishedAt()))
                .build();
    }
}
