package com.omnibus.domain.items;

import java.util.UUID;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.web.rest.items.dto.RoomItemRequest;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_room_items", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class RoomItem extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_room_item_id", nullable = false, unique = true,columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "position_x")
    private Double positionX;

    @Column(name = "position_y")
    private Double positionY;

    private Double scale;

    @Column(name = "z_Index")
    private Integer zIndex;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
        name = "interior_item_id", referencedColumnName = "interior_item_id",
        columnDefinition = "BINARY(16)",
        nullable = false
    )
    private InteriorItem interiorItem;

    public void settingRelationShip(InteriorItem interiorItem){
        this.interiorItem = interiorItem;
        interiorItem.getRoomItems().add(this);
    }

    public RoomItem update(final RoomItemRequest roomItemRequest){
        this.positionX = roomItemRequest.positionX();
        this.positionY = roomItemRequest.positionY();
        this.scale = roomItemRequest.scale();
        this.zIndex = roomItemRequest.zIndex();
        return this;
    }
}
