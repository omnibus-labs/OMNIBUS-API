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

    /** 업로드한 사용자. 시드로 넣은 서비스 공용 리소스는 소유자가 없어 null 이다. */
    @Column(name = "uploader_id")
    private UUID uploaderId;

    /** 원본 파일 바이트 수. 저장 용량 합계의 기준이다. 컬럼 추가 이전에 올라온 자산은 NULL 이다. */
    @Column(name = "file_size")
    private Long fileSize;

    public void assignFullURI(final String fullURI) {
        this.fullURI = fullURI;
    }

    /** 해당 사용자가 업로드한 에셋인지. 소유자가 없는 공용 에셋은 항상 false. */
    public boolean isUploadedBy(final UUID userId) {
        return Objects.nonNull(this.uploaderId) && this.uploaderId.equals(userId);
    }

    public boolean isImage() {
        return Objects.nonNull(this.contentType) && this.contentType.startsWith("image/");
    }

    /**
     * 자산을 회수한다.
     *
     * <p>행을 지우지 않고 {@code deleted_at} 만 채운다. 사용 용량은 asset 합계로 산출하므로 이 표시 하나로 사용량에서 빠지고, 실제 파일 삭제는
     * 커밋 뒤 워커가 맡는다. 행을 남겨 두면 S3 삭제가 실패했을 때 무엇을 지우려 했는지가 남는다.
     */
    public void delete() {
        setDeletedAt(Timestamp.from(Instant.now()));
    }

    /** 이미 회수된 자산인지. */
    public boolean isDeleted() {
        return Objects.nonNull(getDeletedAt());
    }
}
