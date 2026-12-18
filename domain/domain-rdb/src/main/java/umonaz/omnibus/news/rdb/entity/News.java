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

@Entity
@Table(name = "news", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class News extends BasicTime {

    public static final int MAX_TITLE_LENGTH = 100;

    public static final int MAX_LINK_URL_LENGTH = 2048;

    public static final int MAX_BODY_LENGTH = 10_000;

    private static final int BODY_COLUMN_BYTES = 65_535;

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

    @Column(name = "body", length = BODY_COLUMN_BYTES)
    private String body;

    @Column(name = "link_url", length = MAX_LINK_URL_LENGTH)
    private String linkUrl;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    public static News draft(
            final NewsContentType contentType, final String title, final String body, final String linkUrl) {
        final News news = News.builder().build();
        news.replaceContent(contentType, title, body, linkUrl);
        return news;
    }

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

    public void publish(final LocalDateTime now) {
        if (Objects.isNull(this.publishedAt)) {
            this.publishedAt = now;
        }
    }

    public void unpublish() {
        this.publishedAt = null;
    }

    public boolean isPublished(final LocalDateTime now) {
        return Objects.nonNull(this.publishedAt) && !this.publishedAt.isAfter(now);
    }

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
