package com.omnibus.domain.doorDecoration;

import com.omnibus.domain.doorDecoration.nested.Gradient;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "paint")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Paint extends DoorDecoration{

    @Column(name = "handle_color_name")
    private String handleColorName;

    @Embedded
    private Gradient gradient;
}
