package com.omnibus.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.room.Room;

public interface RoomRepository extends JpaRepository<Room, UUID>{

}
