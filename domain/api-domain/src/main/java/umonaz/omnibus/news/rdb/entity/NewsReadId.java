package umonaz.omnibus.news.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** {@link NewsRead} 의 복합 키. 「어떤 소식을 · 누가」 한 쌍이 곧 식별자다. */
@Embeddable
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
@Getter
public class NewsReadId implements Serializable {

    @Column(name = "news_id", nullable = false)
    private UUID newsId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;
}
