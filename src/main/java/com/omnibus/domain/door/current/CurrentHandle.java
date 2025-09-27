package com.omnibus.domain.door.current;

import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door_decoration.Handle;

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
@DiscriminatorValue(value = "current_handle")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class CurrentHandle extends CurrentDoorDecoration{

    @ManyToOne
    @JoinColumn(name = "handle_element_id", referencedColumnName = "door_element_id")
    private Handle handle;

    @Embedded
    private CurrentHandleSettings currentHandleSettings;
}
