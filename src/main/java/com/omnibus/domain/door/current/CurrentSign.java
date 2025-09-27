package com.omnibus.domain.door.current;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.vo.CurrentSignSettings;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "current_sign")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class CurrentSign extends CurrentDoorDecoration{

    @ElementCollection
    @CollectionTable(name = "current_sign_settings", joinColumns = @JoinColumn(name = "current_door_decoration"))
    @MapKeyColumn(name = "sign_element_id")
    @Builder.Default
    Map<UUID, CurrentSignSettings> sign = new HashMap<>();
}
