package com.omnibus.domain.domain;

import java.util.List;
import java.util.UUID;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.users.Users;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "door", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder
@Setter(AccessLevel.PUBLIC)
@Getter

/**
 * 문 관련 엔티티
 */
public class Door extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_id")
    private UUID id;

    @OneToOne(fetch = FetchType.EAGER, mappedBy = "door")
    private Users users;

    //decoration
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "paint_doorElement_id", referencedColumnName = "doorElement_id", nullable = true)
    private Paint paint;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "handle_doorElement_id", referencedColumnName = "doorElement_id", nullable = true)
    private Handle handle;

    //연관관계 설정
    /**
     * Door -> Decoration 단방향 참조(역방향 X)
     * 더 좋은 개발 방향이 있으면 알려주세요.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "door_door_decoration",
        joinColumns = @JoinColumn(name = "door_id", referencedColumnName = "door_id", nullable = false),
        inverseJoinColumns = @JoinColumn(name = "door_decoration", referencedColumnName = "door_decoration", nullable = false)
    )
    private List<Sign> signs;

    @Column(name = "is_inyeon", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isInyeon = false;

    @Column(name ="eraser_count", columnDefinition = "INTEGER DEFULT 3")
    @Builder.Default
    private Integer eraserCount = 3;

}
