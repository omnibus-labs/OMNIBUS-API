package umonaz.omnibus.userblock.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 사용자 차단 엔티티.
 *
 * <p>한 행은 「blocker 가 blocked 를 차단했다」는 한 방향 사실만 담는다. 상호작용을 어느 방향까지 막을지는 읽는 쪽이 정한다.
 *
 * <p>해제는 행을 지운다. 차단 이력을 남기지 않는 것은 앱 정책(차단 내역 비공개)과도 맞고, 유니크 키가 해제된 행을 계속 잡아 재차단을 막는 일도 없다.
 */
@Entity
@Table(
        name = "user_blocks",
        schema = "omnibus",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_user_blocks_pair",
                    columnNames = {"blocker_user_id", "blocked_user_id"})
        })
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 10)
@Builder(toBuilder = true)
public class UserBlock extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_block_id")
    private UUID id;

    /** 차단한 사람. 항상 로그인 사용자다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "blocker_user_id", referencedColumnName = "id", nullable = false)
    private Users blocker;

    /** 차단당한 사람. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "blocked_user_id", referencedColumnName = "id", nullable = false)
    private Users blocked;

    public static UserBlock of(final Users blocker, final Users blocked) {
        return UserBlock.builder().blocker(blocker).blocked(blocked).build();
    }
}
