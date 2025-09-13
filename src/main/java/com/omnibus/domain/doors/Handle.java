package com.omnibus.domain.doors;

import java.util.HashMap;
import java.util.Map;

import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.doors.nested.Position;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import lombok.Builder;
import lombok.Getter;

@Entity
@DiscriminatorValue(value = "handle")
@Builder
@Getter
public class Handle extends DoorElement{
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(column = @Column(name = "position_x"),name = "x"),
        @AttributeOverride(column = @Column(name = "position_y"),name = "y")
    })
    private Position position;

    @OneToMany(fetch = FetchType.LAZY)
    @Builder.Default
    @MapKey(name = "id")
    private Map<String, Assets> variants = new HashMap<String,Assets>();

    @Builder.Default
    private Map<String, Double> size = new HashMap<String,Double>();
    
    @Column(name = "ui_properties")
    @Builder.Default
    private Map<String, Double> uiProperties = new HashMap<String,Double>();
}
