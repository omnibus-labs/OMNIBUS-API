package umonaz.omnibus.news.rdb.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import umonaz.omnibus.news.exception.NewsInvalidContentException;
import umonaz.omnibus.news.exception.NewsInvalidLinkException;
import umonaz.omnibus.news.rdb.constant.NewsContentType;

@DisplayName("News — 소식")
class NewsTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 17, 10, 0);

    @Nested
    @DisplayName("내용 검증")
    class Content {

        @Test
        @DisplayName("NATIVE 는 본문을 싣고 링크를 비운다")
        void nativeKeepsBodyOnly() {
            News news = News.draft(NewsContentType.NATIVE, "9월 안내", "본문입니다", "https://example.com");

            assertThat(news.getBody()).isEqualTo("본문입니다");
            assertThat(news.getLinkUrl()).isNull();
        }

        @Test
        @DisplayName("WEBVIEW 는 링크를 싣고 본문을 비운다 — 「본문도 있고 링크도 있는」 소식을 만들지 않는다")
        void webviewKeepsLinkOnly() {
            News news = News.draft(NewsContentType.WEBVIEW, "9월 안내", "본문입니다", "https://example.com/news");

            assertThat(news.getLinkUrl()).isEqualTo("https://example.com/news");
            assertThat(news.getBody()).isNull();
        }

        @Test
        @DisplayName("NATIVE 인데 본문이 없으면 거절한다")
        void rejectsNativeWithoutBody() {
            assertThatThrownBy(() -> News.draft(NewsContentType.NATIVE, "9월 안내", "  ", null))
                    .isInstanceOf(NewsInvalidContentException.class);
        }

        @ParameterizedTest(name = "제목이 [{0}] 이면 거절한다")
        @ValueSource(strings = {"", "   "})
        @DisplayName("제목이 비면 거절한다")
        void rejectsBlankTitle(final String title) {
            assertThatThrownBy(() -> News.draft(NewsContentType.NATIVE, title, "본문", null))
                    .isInstanceOf(NewsInvalidContentException.class);
        }

        @Test
        @DisplayName("본문이 상한을 넘으면 거절한다 — TEXT 컬럼(65,535바이트)에서 터지지 않게")
        void rejectsTooLongBody() {
            String tooLong = "가".repeat(News.MAX_BODY_LENGTH + 1);

            assertThatThrownBy(() -> News.draft(NewsContentType.NATIVE, "9월 안내", tooLong, null))
                    .isInstanceOf(NewsInvalidContentException.class);
        }

        @Test
        @DisplayName("제목이 상한을 넘으면 거절한다 — 컬럼 길이에서 잘리지 않게")
        void rejectsTooLongTitle() {
            String tooLong = "가".repeat(News.MAX_TITLE_LENGTH + 1);

            assertThatThrownBy(() -> News.draft(NewsContentType.NATIVE, tooLong, "본문", null))
                    .isInstanceOf(NewsInvalidContentException.class);
        }

        @Test
        @DisplayName("수정은 종류까지 통째로 바꾼다 — 이전 종류의 값이 남지 않는다")
        void replaceClearsPreviousType() {
            News news = News.draft(NewsContentType.WEBVIEW, "9월 안내", null, "https://example.com/news");

            news.replaceContent(NewsContentType.NATIVE, "9월 안내(수정)", "본문입니다", null);

            assertThat(news.getBody()).isEqualTo("본문입니다");
            assertThat(news.getLinkUrl()).isNull();
        }
    }

    /**
     * 앱은 {@code linkUrl} 을 그대로 웹뷰에 넘긴다. 막을 자리가 서버뿐이라, 통과하면 안 되는 스킴을 하나씩 고정한다.
     *
     * <p>이미 배포된 앱은 고칠 수 없고 웹뷰 설정은 플랫폼마다 다르다. 여기가 뚫리면 소식 한 건으로 웹뷰 안에서
     * 스크립트를 돌리거나 단말의 다른 화면·로컬 파일을 열 수 있다.
     */
    @Nested
    @DisplayName("웹뷰 링크 검증")
    class Link {

        @ParameterizedTest(name = "[{0}] 은 웹뷰로 열지 않는다")
        @ValueSource(
                strings = {
                    "javascript:alert(document.cookie)",
                    "intent://scan/#Intent;scheme=zxing;end",
                    "file:///etc/passwd",
                    "data:text/html;base64,PHNjcmlwdD4=",
                    "content://com.android.contacts/contacts",
                    "http:///no-host",
                    "  ",
                    "not a url at all ^^"
                })
        @DisplayName("http · https 가 아니거나 호스트가 없으면 거절한다")
        void rejectsDangerousSchemes(final String linkUrl) {
            assertThatThrownBy(() -> News.draft(NewsContentType.WEBVIEW, "9월 안내", null, linkUrl))
                    .isInstanceOf(NewsInvalidLinkException.class);
        }

        @ParameterizedTest(name = "[{0}] 은 통과한다")
        @ValueSource(strings = {"http://example.com", "https://example.com/news?id=1", "HTTPS://EXAMPLE.COM/news"})
        @DisplayName("http · https 는 통과한다. 스킴 대소문자는 가리지 않는다")
        void acceptsHttpSchemes(final String linkUrl) {
            assertThatCode(() -> News.draft(NewsContentType.WEBVIEW, "9월 안내", null, linkUrl))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("상한을 넘는 주소는 거절한다")
        void rejectsTooLongLink() {
            String tooLong = "https://example.com/" + "a".repeat(News.MAX_LINK_URL_LENGTH);

            assertThatThrownBy(() -> News.draft(NewsContentType.WEBVIEW, "9월 안내", null, tooLong))
                    .isInstanceOf(NewsInvalidLinkException.class);
        }
    }

    @Nested
    @DisplayName("게시")
    class Publish {

        @Test
        @DisplayName("등록만으로는 뜨지 않는다 — 쓰다 만 소식이 저장하자마자 뜨면 되돌릴 방법이 없다")
        void draftIsNotPublished() {
            assertThat(News.draft(NewsContentType.NATIVE, "9월 안내", "본문", null).isPublished(NOW))
                    .isFalse();
        }

        @Test
        @DisplayName("다시 게시해도 처음 게시 시각을 유지한다 — 목록 순서가 흔들리지 않게")
        void publishIsIdempotent() {
            News news = News.draft(NewsContentType.NATIVE, "9월 안내", "본문", null);

            news.publish(NOW);
            news.publish(NOW.plusDays(1));

            assertThat(news.getPublishedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("게시 시각이 미래면 아직 뜨지 않는다 — 예약 게시")
        void futurePublishedAtIsNotVisibleYet() {
            News news = News.builder().publishedAt(NOW.plusDays(1)).build();

            assertThat(news.isPublished(NOW)).isFalse();
            assertThat(news.isPublished(NOW.plusDays(1))).isTrue();
        }

        @Test
        @DisplayName("내용을 고쳐도 게시 시각은 그대로다 — 오타 하나에 목록 맨 위로 다시 올라오지 않는다")
        void replaceContentKeepsPublishedAt() {
            News news = News.draft(NewsContentType.NATIVE, "9월 안내", "본문", null);
            news.publish(NOW);

            news.replaceContent(NewsContentType.NATIVE, "9월 안내(오타 수정)", "본문", null);

            assertThat(news.getPublishedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("게시를 내리면 다시 초안이 된다")
        void unpublish() {
            News news = News.draft(NewsContentType.NATIVE, "9월 안내", "본문", null);
            news.publish(NOW);

            news.unpublish();

            assertThat(news.isPublished(NOW)).isFalse();
        }
    }
}
