package umonaz.omnibus.asset.domain.model;

import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import umonaz.omnibus.asset.domain.converter.AssetTypeConverter;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "asset", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@SuperBuilder

//N+1 방지
@BatchSize(size = 10)
public class Asset extends BasicTime{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "assets_id")
    private UUID id;
    
    @Column(name = "content_type")
    private String contentType;
    
    @Column(unique = true, name = "file_name")
    private String fileName;

    @Column(unique = true, name = "encrypt_file_name")
    private String encryptFileName;

    @Column(unique = true, name = "full_uri")
    private String fullURI;

    @Column(name = "asset_type")
    @Convert( converter = AssetTypeConverter.class )
    private AssetType assetType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timeline_id", referencedColumnName = "timeline_id", nullable = true)
    private TimeLine timeLine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "secrets_id", referencedColumnName = "secrets_id", nullable = true)
    private Secrets secrets;

    @Version
    private Long version;

    public void setRelationShip(final TimeLine timeLine){
        this.timeLine = timeLine;
        this.timeLine.getAssets().add(this);
    }

    public void setRelationShip(final Secrets secrets){
        this.secrets = secrets;
        this.secrets.getAssets().add(this);
    }

    public void assignFullURI(final String fullURI){
        this.fullURI = fullURI;
    }
}
