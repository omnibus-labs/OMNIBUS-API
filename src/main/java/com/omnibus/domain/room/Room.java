package com.omnibus.domain.room;

import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.room.current.CurrentInterior;
import com.omnibus.domain.users.Users;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "room", schema = "omnibus")

@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Builder
@Getter
@BatchSize(size = 10)
/**
 * 방 엔티티
 */
public class Room extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "room_id")
    private UUID id;

    @Setter(AccessLevel.PUBLIC)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "room")
    private Users user;

    @OneToOne(mappedBy = "room", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Setter(AccessLevel.PUBLIC)
    private CurrentInterior currentInterior;

    public static Room empty(){
        return new Room().relationShip();
    }

    private Room relationShip(){
        CurrentInterior currentInterior = CurrentInterior.builder()
                                                         .room(this)
                                                         .build();
        
        this.currentInterior = currentInterior;
        return this;
    }


}
