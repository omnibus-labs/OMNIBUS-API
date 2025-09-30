package com.omnibus.domain.door_decoration;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.annotations.BatchSize;

import com.omnibus.domain.assets.Assets;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "handle")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Handle extends DoorDecoration{
    
    private Map<String,Double> position;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "handle_variants",
        joinColumns = @JoinColumn(name = "door_element_id", referencedColumnName = "door_element_id"),
        inverseJoinColumns = @JoinColumn(name = "assets_id", referencedColumnName = "assets_id")
    )
    @BatchSize(size = 10)
    @MapKeyColumn(name = "slot")
    @Builder.Default
    private Map<String, Assets> variants = new HashMap<String,Assets>();

    @Builder.Default
    private Map<String, Double> size = new HashMap<String,Double>();
    
    @Builder.Default
    private Map<String, String> uiProperties = new HashMap<String,String>();
}
