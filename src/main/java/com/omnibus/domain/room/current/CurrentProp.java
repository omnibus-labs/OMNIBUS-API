package com.omnibus.domain.room.current;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.hibernate.annotations.BatchSize;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.room.vo.CurrentPropSetting;

import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name ="current_prop", schema = "omnibus",
    uniqueConstraints = @UniqueConstraint(name = "current_prop_composite_key", columnNames = {"current_interior_id", "prop_id"})
)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder
@Getter
@BatchSize(size = 10)
/**
 * 현재 방 소품 엔티티
 */
public class CurrentProp extends BasicTime{

    @EmbeddedId
    private CurrentPropId id;

    @MapsId(value = "propId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prop_id", referencedColumnName = "interior_id", nullable = false)
    private Prop prop;

    @Setter(AccessLevel.PUBLIC)
    @MapsId(value = "roomId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_interior_id", referencedColumnName = "current_interior_id", nullable = false)
    private CurrentInterior currentInterior;

    @Embedded
    @Setter(AccessLevel.PUBLIC)
    private CurrentPropSetting settings;

    public static CurrentProp of(final Prop prop, final CurrentInterior currentInterior, final CurrentPropSetting settings) {
        return CurrentProp.builder()
                          .id(CurrentPropId.of(currentInterior, prop))
                          .prop(prop)
                          .currentInterior(currentInterior)
                          .settings(settings)
                          .build();
    }


    private <T> T getOrNull(T obj){
        return Objects.isNull(obj)? null: obj;
    }
    
}
