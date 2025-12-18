package umonaz.omnibus.assets.rdb.entity;

import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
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
@Table(name = "asset", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder

//N+1 방지
@BatchSize(size = 10)
public class Assets extends BasicTime{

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

    @Column(unique = true, name = "full_url")
    private String fullUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timeline_id", referencedColumnName = "timeline_id", nullable = true)
    private TimeLine timeLine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "secrets_id", referencedColumnName = "secrets_id", nullable = true)
    private Secrets secrets;

    public void setRelationShip(final TimeLine timeLine){
        this.timeLine = timeLine;
        this.timeLine.getAssets().add(this);
    }

    public void setRelationShip(final Secrets secrets){
        this.secrets = secrets;
        this.secrets.getAssets().add(this);
    }
}
