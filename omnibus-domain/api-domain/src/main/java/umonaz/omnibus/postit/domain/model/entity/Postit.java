package umonaz.omnibus.postit.domain.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.converter.ColorConverter;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;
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
public class Postit extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "postit_id")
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
    @Enumerated( EnumType.STRING )
    @Convert( converter = ColorConverter.class )
    private Color color;

    /**
     * 상대 좌표
     */
    @Embedded
    @Setter
    private Position position; 

    @Setter
    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "postit_hidden_range",
        schema = "omnibus",
        joinColumns = @JoinColumn( 
            name = "postit_id", referencedColumnName = "postit_id", nullable = false
        )
    )
    private List<HiddenRange> hiddenRanges = new ArrayList<>();

    public Postit assignHiddenRanges(final List<HiddenRange> hiddenRanges){
        this.hiddenRanges = hiddenRanges;
        return this;
    }
    
    public Postit assignAuthorUser(final Users authorUser){
        this.authorUser = authorUser;
        return this;
    }

    public Postit assignOwnerDoor(final Users ownerUser){
        ownerUser.getDoor().setRelationShip(this);
        return this;
    }
}
