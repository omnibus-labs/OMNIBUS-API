package com.omnibus.domain.door;

import java.util.Objects;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.domain.users.Users;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Builder(toBuilder = true)
@Getter
@BatchSize(size = 10)
/**
 * 문 엔티티
 */
public class Door extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_id")
    private UUID id;

    //양방향
    @Setter(AccessLevel.PUBLIC)
    @OneToOne(fetch = FetchType.EAGER, mappedBy = "door")
    private Users user;

    //decoration
    @OneToOne(mappedBy = "door", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private CurrentDoorDecoration currentDoorDecoration;

    @Column(name = "is_inyeon", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean isInyeon = false;

    @Column(name ="eraser_count", columnDefinition = "INTEGER DEFAULT 3")
    @Builder.Default
    private Integer eraserCount = 3;

    public Door setRelationShip(){
        this.currentDoorDecoration.setDoor(this);
        return this;
    }
}
