package com.omnibus.domain.doors;

import com.omnibus.domain.assets.Assets;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Entity
@DiscriminatorValue(value = "sign")
public class Sign extends DoorElement{

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asset_url", nullable = false, referencedColumnName = "assets_id")
    private Assets assetUrl;

    private Double width;

    private Double aspectRatio;

}
