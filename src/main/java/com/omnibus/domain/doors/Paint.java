package com.omnibus.domain.doors;

import com.omnibus.domain.doors.nested.Gradient;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import lombok.Builder;
import lombok.Getter;

@Entity
@DiscriminatorValue(value = "paint")
@Builder
@Getter
public class Paint extends DoorElement{

    @Column(name = "handle_color_name")
    private String handleColorName;

    @Embedded
    private Gradient gradient;
}
