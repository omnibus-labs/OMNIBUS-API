package umonaz.omnibus.asset.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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

    /**
     * 업로더.
     *
     * <p>사용자 저장 용량 합계의 기준이다. 시드된 STATIC_* 자산은 업로더가 없어 NULL 이고, 그래서 어떤 사용자의 용량에도 잡히지 않는다.
     *
     * <p>연관관계 대신 식별자만 든다. asset 이 users 를 참조하면 탈퇴 시 삭제 순서 제약이 생긴다.
     */
    @Column(name = "owner_id")
    private UUID ownerId;

    /** 원본 파일 바이트 수. 컬럼 추가 이전에 올라온 자산은 NULL 이다. */
    @Column(name = "file_size")
    private Long fileSize;

    public void assignFullURI(final String fullURI) {
        this.fullURI = fullURI;
    }
}
