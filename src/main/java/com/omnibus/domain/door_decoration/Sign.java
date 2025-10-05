package com.omnibus.domain.door_decoration;

import com.omnibus.domain.assets.Assets;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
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
    private Double signWidth;

    @Column(name = "sign_top")
    private Double signTop;

    @Column(name = "sign_left")
    private Double signLeft;

    @Column(name = "sign_aspect_ratio")
    private Double signAspectRatio;

}
