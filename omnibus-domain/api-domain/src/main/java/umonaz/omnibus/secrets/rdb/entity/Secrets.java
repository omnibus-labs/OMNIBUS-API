package umonaz.omnibus.secrets.rdb.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.rdb.core.converter.SecretsTypeConverter;
import umonaz.omnibus.secrets.rdb.core.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "secrets", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Setter(AccessLevel.PUBLIC)
@Builder

/**
 *  비밀 관련 엔티티
 */
public class Secrets extends BasicTime {

    /**
     * 비밀의 고유 ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "secrets_id")
    private UUID id;

    /**
     * 전체 텍스트 내용
     */
    @Column(nullable = true)
    private String text;

    /**
     * 방 안에서의 비밀 원형(Orb) 상대 좌표
     */
    @Embedded
    private Position position;

    /**
     * 대표 콘텐츠 타입
     */
    @Enumerated(EnumType.STRING)
    @Convert(converter = SecretsTypeConverter.class)
    private SecretsType type;

    /**
     * 포함된 모든 미디어 에셋 목록
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "secrets_image_map",
            schema = "omnibus",
            joinColumns = @JoinColumn( name = "secrets_id", referencedColumnName = "secrets_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "asset_id", referencedColumnName = "asset_id", nullable = false)
    )
    @BatchSize(size = 10)
    @Builder.Default
    private List<Asset> images = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users user;

    public Secrets assignImages(final List<Asset> images) {
        this.images.clear();
        this.images.addAll(images);
        return this;
    }

    public Secrets assignUser(final Users user) {
        this.user = user;
        return this;
    }
}
