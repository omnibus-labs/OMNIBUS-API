package com.omnibus.domain.door.current;

import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door_decoration.Paint;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "current_paint")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class CurrentPaint extends CurrentDoorDecoration{

    @ManyToOne
    @JoinColumn(name = "paint_element_id", referencedColumnName = "door_element_id")
    private Paint paint;
  
    @Embedded
    private CurrentPaintSettings currentPaintSettings;
}
