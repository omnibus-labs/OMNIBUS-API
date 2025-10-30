package com.omnibus.domain.interior;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.omnibus.domain.interior.constant.FloorType;
import com.omnibus.domain.interior.converter.FloorTypeConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "floor")
@BatchSize(size = 10)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Floor extends Interior{
    
    @Enumerated(EnumType.ORDINAL)
    @Convert(converter = FloorTypeConverter.class)
    @Column(name = "floor_type")
    private FloorType floorType;

    @Builder.Default
    @Column(name = "floor_pattern", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> pattern = new HashMap<String, Object>();

    @Column(name = "floor_aspect_ratio")
    private Double aspectRatio;
    
}
