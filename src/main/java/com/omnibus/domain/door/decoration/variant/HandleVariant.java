package com.omnibus.domain.door.decoration.variant;

import org.hibernate.annotations.BatchSize;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.decoration.Handle;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(schema = "omnibus",name = "handle_variant")
@BatchSize(size = 10)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
public class HandleVariant extends BasicTime{

    @EmbeddedId
    private VariantId id;

    @Setter
    @MapsId(value = "handleId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handle_id", referencedColumnName = "door_element_id", nullable = false)
    private Handle handle;

    @MapsId(value = "imageId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id", referencedColumnName = "assets_id", nullable= false)
    private Assets image;

    @Column(name = "slot", nullable = false)
    private String slot;

    @PrePersist
    private void persist(){
        System.out.println("persist!");
    }
}
