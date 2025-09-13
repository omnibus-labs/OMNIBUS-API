package com.omnibus.domain.common;

import java.sql.Timestamp;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter

@SQLDelete(sql = 
        "update omnibus.user_room_items"+
        "set delete_at = CURRENT_TIMESTAMP"+
        "where id = ?"
)
@SQLRestriction(value = "delete_at is null")
public abstract class BasicTime {

    @CreatedDate
    @Column(name = "CREATED_AT", nullable = false, updatable = false )
    private Timestamp createdAt;

    @LastModifiedDate
    @Column(name = "UPDATED_AT", nullable = false)
    private Timestamp updatedAt;

    @Column(name = "DELETED_AT", nullable = true)
    private Timestamp deletedAt;
}
