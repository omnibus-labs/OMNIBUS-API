package umonaz.omnibus.news.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 「이 사람이 이 소식을 읽었다 / 알림함에서 치웠다」는 한 줄.
 *
 * <p>소식은 모두에게 같은 한 건이지만 읽음은 사람마다 다르다. 그래서 상태를 소식 쪽이 아니라 이 표에 둔다.
 * 행이 없으면 「아직 안 읽음」이다 — 게시할 때 사용자 수만큼 행을 미리 깔지 않아도 되고, 나중에 가입한 사람도
 * 규칙이 같다.
 *
 * <p>키를 {@code (news_id, user_id)} 복합으로 둔 것은 대리 키를 없애기 위해서다. 일괄 읽음이 「아직 없는
 * 행을 한 문장으로 채우는」 INSERT ... SELECT 인데, 대리 키가 있으면 그 문장 안에서 UUID 를 만들어야 하고
 * 그 함수가 MySQL 과 H2 에서 다르다. 키가 자연 키면 만들 값이 없다.
 *
 * <p>감사 컬럼(CREATED_AT/UPDATED_AT)을 두지 않는다. 이 표에 쓰는 경로는 모두 네이티브 문장이라 감사
 * 리스너를 타지 않고, 시각은 {@link #readAt}·{@link #dismissedAt} 이 이미 들고 있다.
 *
 * <p>행을 만드는 모든 경로가 {@link #readAt} 을 채운다. 치우기는 읽은 것으로 본다 — 읽지 않고 치운 소식이
 * 뱃지에 남아 있으면 사용자가 지울 방법이 없다.
 */
@Entity
@Table(name = "news_reads", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id")
@Getter
public class NewsRead {

    @EmbeddedId
    private NewsReadId id;

    /** 읽은 시각. */
    @Column(name = "read_at")
    private LocalDateTime readAt;

    /** 알림함에서 치운 시각. 소식 자체는 남고 이 사람의 목록에서만 빠진다. */
    @Column(name = "dismissed_at")
    private LocalDateTime dismissedAt;
}
