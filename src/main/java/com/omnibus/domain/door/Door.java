package com.omnibus.domain.door;

import java.util.List;
import java.util.UUID;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.vo.CurrentHandle;
import com.omnibus.domain.door.vo.CurrentPaint;
import com.omnibus.domain.door.vo.CurrentSign;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.users.Users;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
    @Embedded
    private CurrentPaint currentPaint;

    @Embedded
    private CurrentHandle currentHandle;

    @Embedded
    private CurrentSign currentSign;

    @Column(name = "is_inyeon", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isInyeon = false;

    @Column(name ="eraser_count", columnDefinition = "INTEGER DEFAULT 3")
    @Builder.Default
    private Integer eraserCount = 3;

}
