package umonaz.omnibus.relation.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.relation.domain.converter.StatusConverter;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "relation", schema = "omnibus")
@BatchSize(size = 10)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class Relation extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "relation_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relation_owner_user_id", referencedColumnName = "id", nullable = false)
    @Setter(AccessLevel.PUBLIC)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relation_target_user_id", referencedColumnName = "id", nullable = false)
    @Setter(AccessLevel.PUBLIC)
    private Users relationUser;

    @Enumerated(EnumType.STRING)
    @Convert(converter = StatusConverter.class)
    @Column(name = "status", nullable = false)
    @Builder.Default
    @Setter
    private Status status = Status.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_name", nullable = false)
    @Builder.Default
    @Setter
    private RelationName relationName = RelationName.FRIEND;

    // 요청을 보낸 사용자(owner)의 '보낸 요청 목록'에서만 숨김 여부. 요청 자체의 상태(status)와는 무관하다.
    @Column(name = "dismissed", nullable = false)
    @Builder.Default
    private boolean dismissed = false;

    public void dismiss() {
        this.dismissed = true;
    }
}
