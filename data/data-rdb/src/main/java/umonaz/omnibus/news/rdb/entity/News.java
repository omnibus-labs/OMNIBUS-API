package umonaz.omnibus.news.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.news.exception.NewsInvalidContentException;
import umonaz.omnibus.news.exception.NewsInvalidLinkException;
import umonaz.omnibus.news.rdb.constant.NewsContentType;

/**
 * 운영이 올리는 소식 한 건. 알림 페이지 「소식」 탭에 뜬다.
 *
 * <p>앱 배포 없이 공지를 올리기 위한 표다. {@link NewsContentType} 이 상세 화면을 가른다 — 짧은 공지는 앱이
 * 직접 그리고({@code NATIVE}), 이벤트 페이지처럼 레이아웃이 있는 것은 웹뷰로 띄운다({@code WEBVIEW}).
 *
 * <p>게시 여부는 {@link #publishedAt} 하나로 판단한다. 상태 컬럼을 따로 두면 「게시됨인데 게시 시각이 없다」
 * 같은 조합이 생기고, 목록 정렬 기준(게시 시각)과 노출 기준(상태)이 갈라진다. 값이 없으면 초안이고, 값이
 * 미래면 아직 뜨지 않는다. 예약 게시가 덤으로 따라온다.
 *
 * <p>내용 검증은 이 클래스 안에 둔다. 등록과 수정이 같은 규칙을 지나야 하는데, 검증을 요청 DTO 에 두면
 * 규칙이 두 벌이 되고 한쪽만 고쳐지는 순간 어긋난다.
 */
@Entity
@Table(name = "news", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class News extends BasicTime {

    /** 제목 길이 상한. 컬럼 정의와 같은 값이다. */
    public static final int MAX_TITLE_LENGTH = 100;

    /** 링크 길이 상한. 컬럼 정의와 같은 값이다. */
    public static final int MAX_LINK_URL_LENGTH = 2048;

    /**
     * 본문 길이 상한(문자 수).
     *
     * <p>컬럼은 {@code TEXT}(65,535 <b>바이트</b>)다. 한글은 utf8mb4 에서 한 글자가 3바이트라 글자 수 상한을
     * 바이트 상한의 넉넉히 아래에 둔다. 여기서 막지 않으면 넘치는 본문이 저장 시점에 DB 오류로 터진다.
     */
    public static final int MAX_BODY_LENGTH = 10_000;

    /**
     * 본문 컬럼의 바이트 상한. {@code TEXT} 의 크기이며 마이그레이션의 타입과 같은 값이다.
     *
     * <p>{@code @Lob} 을 쓰지 않는다. 길이를 주지 않은 {@code @Lob String} 은 Hibernate 가 기본 길이 255 로 보고
     * MySQL 의 {@code tinytext} 를 기대해, {@code ddl-auto=validate} 가 기동에서 스키마 불일치로 멈춘다.
     * 길이를 명시하면 매핑과 마이그레이션이 같은 타입을 가리킨다.
     */
    private static final int BODY_COLUMN_BYTES = 65_535;

    /**
     * 웹뷰가 열어도 되는 스킴.
     *
     * <p>앱은 이 값을 그대로 웹뷰에 넘긴다. 스킴을 열어 두면 {@code javascript:} 로 웹뷰 안에서 스크립트를 돌리거나
     * {@code intent:} · {@code file:} 로 단말의 다른 화면과 로컬 파일을 여는 링크를 소식으로 배포할 수 있다.
     * 막을 자리는 서버다 — 앱마다 웹뷰 설정이 다르고, 이미 배포된 버전은 고칠 수 없다.
     */
    private static final Set<String> ALLOWED_LINK_SCHEMES = Set.of("http", "https");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "news_id")
    private UUID id;

    @Column(name = "title", length = MAX_TITLE_LENGTH, nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", length = 20, nullable = false)
    private NewsContentType contentType;

    /** {@code NATIVE} 소식의 본문. {@code WEBVIEW} 는 비어 있다. */
    @Column(name = "body", length = BODY_COLUMN_BYTES)
    private String body;

    /** {@code WEBVIEW} 소식이 여는 주소. {@code NATIVE} 는 비어 있다. */
    @Column(name = "link_url", length = MAX_LINK_URL_LENGTH)
    private String linkUrl;

    /**
     * 게시 시각. 비어 있으면 초안이고, 미래면 아직 뜨지 않는다.
     *
     * <p>목록 정렬 기준이기도 하다. 등록 순서와 게시 순서가 다를 수 있어 CREATED_AT 으로 정렬하면 나중에 게시한
     * 소식이 아래에 깔린다.
     */
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    /** 초안으로 만든다. 게시는 별도 조작이다 — 쓰다 만 소식이 저장하자마자 뜨면 되돌릴 방법이 없다. */
    public static News draft(
            final NewsContentType contentType, final String title, final String body, final String linkUrl) {
        final News news = News.builder().build();
        news.replaceContent(contentType, title, body, linkUrl);
        return news;
    }

    /**
     * 내용을 통째로 바꾼다.
     *
     * <p>필드별 부분 수정을 받지 않는 것은 종류에 따라 유효한 조합이 다르기 때문이다. {@code WEBVIEW} 를
     * {@code NATIVE} 로 바꾸면서 본문만 보내면 링크가 남아 「본문도 있고 링크도 있는」 소식이 된다. 한 번에
     * 다 받고 한 번에 검증하면 그런 조합이 애초에 만들어지지 않는다.
     *
     * <p>게시 시각은 건드리지 않는다. 오타 하나를 고쳤다고 이미 게시된 소식이 목록 맨 위로 다시 올라오면 안 된다.
     */
    public void replaceContent(
            final NewsContentType contentType, final String title, final String body, final String linkUrl) {
        if (Objects.isNull(contentType) || isBlank(title) || title.strip().length() > MAX_TITLE_LENGTH) {
            throw new NewsInvalidContentException();
        }

        this.contentType = contentType;
        this.title = title.strip();

        if (contentType == NewsContentType.WEBVIEW) {
            this.linkUrl = validLink(linkUrl);
            this.body = null;
            return;
        }

        if (isBlank(body) || body.length() > MAX_BODY_LENGTH) {
            throw new NewsInvalidContentException();
        }
        this.body = body;
        this.linkUrl = null;
    }

    /** 게시한다. 이미 게시된 소식에 다시 불러도 처음 게시 시각을 유지한다 — 목록 순서가 흔들리지 않는다. */
    public void publish(final LocalDateTime now) {
        if (Objects.isNull(this.publishedAt)) {
            this.publishedAt = now;
        }
    }

    /** 게시를 내린다. 사용자 목록에서 사라지고, 읽음 기록은 그대로 둔다 — 다시 올렸을 때 이미 본 사람에게 새 소식이 되지 않는다. */
    public void unpublish() {
        this.publishedAt = null;
    }

    public boolean isPublished(final LocalDateTime now) {
        return Objects.nonNull(this.publishedAt) && !this.publishedAt.isAfter(now);
    }

    /**
     * 웹뷰가 열어도 되는 주소인지 본다.
     *
     * <p>스킴과 호스트를 모두 요구한다. 스킴만 보면 {@code http:///path} 처럼 호스트가 없는 주소가 통과하는데,
     * 웹뷰가 그것을 어떻게 해석할지는 플랫폼마다 다르다.
     */
    private static String validLink(final String linkUrl) {
        if (isBlank(linkUrl) || linkUrl.length() > MAX_LINK_URL_LENGTH) {
            throw new NewsInvalidLinkException();
        }

        try {
            final URI uri = new URI(linkUrl.strip());
            if (Objects.isNull(uri.getScheme())
                    || !ALLOWED_LINK_SCHEMES.contains(uri.getScheme().toLowerCase(Locale.ROOT))
                    || Objects.isNull(uri.getHost())) {
                throw new NewsInvalidLinkException();
            }
            return uri.toString();
        } catch (final URISyntaxException e) {
            throw new NewsInvalidLinkException();
        }
    }

    private static boolean isBlank(final String value) {
        return Objects.isNull(value) || value.isBlank();
    }
}
