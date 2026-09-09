package umonaz.omnibus.news.projection;

import java.time.LocalDateTime;
import java.util.UUID;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;

/**
 * 소식 상세.
 *
 * <p>엔티티를 그대로 컨트롤러까지 올리지 않는다. {@code open-in-view: false} 라 트랜잭션 밖에서 엔티티를
 * 다루는 흐름을 만들지 않는 편이 안전하고, 응답에 실을 것과 표에 있는 것이 같아야 할 이유도 없다.
 *
 * <p>{@code contentType} 에 따라 {@code body} 와 {@code linkUrl} 중 하나만 값이 있다. 저장할 때 나머지
 * 한쪽을 비워 두므로 「본문도 있고 링크도 있는」 소식은 만들어지지 않는다.
 *
 * @param newsId 소식 id
 * @param title 제목
 * @param contentType 앱이 직접 그릴지(NATIVE) 웹뷰로 띄울지(WEBVIEW)
 * @param body NATIVE 소식의 본문. WEBVIEW 면 없다
 * @param linkUrl WEBVIEW 소식이 여는 주소. NATIVE 면 없다. http · https 만 저장된다
 * @param publishedAt 게시 시각
 */
public record NewsDetail(
        UUID newsId,
        String title,
        NewsContentType contentType,
        String body,
        String linkUrl,
        LocalDateTime publishedAt) {

    public static NewsDetail of(final News news) {
        return new NewsDetail(
                news.getId(),
                news.getTitle(),
                news.getContentType(),
                news.getBody(),
                news.getLinkUrl(),
                news.getPublishedAt());
    }
}
