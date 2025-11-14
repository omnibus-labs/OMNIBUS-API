package com.omnibus.domain.door.decoration;

import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door.decoration.vo.Position;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Entity
@DiscriminatorValue(value = "sign")
public class Sign extends DoorDecoration{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sign_assets_id", nullable = true, referencedColumnName = "assets_id")
    private Assets asset;

    @Column(name = "sign_width")
    private Double width;

    @Embedded
        @AttributeOverrides(
        {
            @AttributeOverride(name = "dx", column = @Column(name = "sign_dx")),
            @AttributeOverride(name = "dy", column = @Column(name = "sign_dy"))
        }
    )
    private Position position;

    @Column(name = "sign_aspect_ratio")
    private Double aspectRatio;

}
