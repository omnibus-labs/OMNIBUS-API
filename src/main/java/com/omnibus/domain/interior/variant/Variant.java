package com.omnibus.domain.interior.variant;

import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.interior.Prop;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
@Table(schema = "omnibus",name = "option")

@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Setter(AccessLevel.PUBLIC)
@Getter
public class Variant extends BasicTime{

    @Id
    @Column(name = "variant_id")
    private UUID id;

    @MapsId(value = "id")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", referencedColumnName = "interior_id", nullable = false)
    private Prop prop;

    @Column(name = "variant_type")
    private String type;
    
    @Column(name = "variant_default_option_id")
    private String defaultOptionId;

    @Builder.Default
    @OneToMany(mappedBy = "variant", fetch = FetchType.LAZY)
    private List<Option> options = new ArrayList<Option>();

}
