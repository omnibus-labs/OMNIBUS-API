package com.omnibus.domain.postits;

import java.util.UUID;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.postits.vo.Position;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "postits", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
@Getter
public class Postits extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "postits_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "door_id", referencedColumnName = "door_id", nullable = false)
    private Door door;

    /**
     * 포스트잇 내용 (최대 200자)
     */
    private String message;

    /**
     * 포스트잇 색상 이름 
     */
    private String color;

    @Embedded
    private Position position; 

}
