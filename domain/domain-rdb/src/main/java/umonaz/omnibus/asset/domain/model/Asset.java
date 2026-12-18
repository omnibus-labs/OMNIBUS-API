package umonaz.omnibus.asset.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.asset.domain.converter.AssetTypeConverter;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.basic.rdb.BasicTime;

@Entity
@Table(name = "asset", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@SuperBuilder

// N+1 방지
@BatchSize(size = 10)
public class Asset extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "asset_id")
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
    @Convert(converter = AssetTypeConverter.class)
    private AssetType assetType;

    @Column(name = "uploader_id")
    private UUID uploaderId;

    @Column(name = "file_size")
    private Long fileSize;

    public void assignFullURI(final String fullURI) {
        this.fullURI = fullURI;
    }

    public boolean isUploadedBy(final UUID userId) {
        return Objects.nonNull(this.uploaderId) && this.uploaderId.equals(userId);
    }

    public boolean isImage() {
        return Objects.nonNull(this.contentType) && this.contentType.startsWith("image/");
    }

    public void delete() {
        setDeletedAt(Timestamp.from(Instant.now()));
    }

    public boolean isDeleted() {
        return Objects.nonNull(getDeletedAt());
    }
}
