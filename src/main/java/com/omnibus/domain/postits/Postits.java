package com.omnibus.domain.postits;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.omnibus.domain.common.BasicTime;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.postits.vo.Position;
import com.omnibus.domain.users.Users;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "postit", schema = "omnibus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
@Getter
public class Postits extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "postits_id")
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_door_id", referencedColumnName = "door_id", nullable = false)
    private Door ownerDoor;

    @Setter
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_user_id", referencedColumnName = "id", nullable = false)
    private Users authorUser;

    /**
     * 포스트잇 내용 (최대 200자)
     */
    @Setter
    private String message;

    /**
     * 포스트잇 색상 이름 
     */
    @Setter
    private String color;

    /**
     * 상대 좌표
     */
    @Embedded
    @Setter
    private Position position; 

    @Column(name = "hidden_ranges", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    @Setter
    private List<Map<String, Object>> hiddenRanges = new ArrayList<>();

    public Postits setRelationShip(final Users authorUser){
        this.authorUser = authorUser;
        return this;
    }
}
