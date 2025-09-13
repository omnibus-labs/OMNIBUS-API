package com.omnibus.domain.items;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.web.rest.items.dto.InteriorItemRequest;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "interior_items", schema = "omnibus")

@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class InteriorItem extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "interior_item_id", nullable = false, unique = true, columnDefinition = "BINARY(16)")
    private UUID id;

    private String category;

    private String name;

    @Column(name = "image_url")
    private String imageUrl;

    private Double width;

    private Double height;

    private Integer price;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "interiorItem", cascade = CascadeType.ALL)
    private final List<RoomItem> roomItems = new ArrayList<RoomItem>();

    public InteriorItem update(final InteriorItemRequest interiorItemRequest){
        this.category = interiorItemRequest.category();
        this.name = interiorItemRequest.name();
        this.height = interiorItemRequest.height();
        this.imageUrl = interiorItemRequest.imageUrl();
        this.width = interiorItemRequest.width();
        this.price = interiorItemRequest.price();
        return this;
    }
}
