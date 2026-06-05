package umonaz.omnibus.seed.repository.impl;

import java.nio.ByteBuffer;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.application.folder.command.FileIntegrationCommand;

@Repository
@RequiredArgsConstructor
public class AssetProvisioningRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean saveAll(final List<FileIntegrationCommand> flatFileDescriptors) {
        try {
            jdbcTemplate.batchUpdate(
                    "INSERT INTO asset ( asset_id, content_type, file_name, encrypt_file_name, full_uri, asset_type,  created_at, updated_at ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ? )",
                    new BatchPreparedStatementSetter() {
                        @Override
                        public void setValues(PreparedStatement ps, int i) throws SQLException {
                            FileIntegrationCommand fileIntegrationCommand = flatFileDescriptors.get(i);
                            FileCommand fileDescriptor = fileIntegrationCommand.fileCommand();
                            UUID uuid = fileDescriptor.getAsset().getId();
                            ByteBuffer bb = ByteBuffer.wrap(new byte[16])
                                    .putLong(uuid.getMostSignificantBits())
                                    .putLong(uuid.getLeastSignificantBits());
                            ps.setBytes(1, bb.array());
                            ps.setString(2, fileDescriptor.getAsset().getContentType());
                            ps.setString(3, fileDescriptor.getAsset().getFileName());
                            ps.setString(4, fileDescriptor.getAsset().getEncryptFileName());
                            ps.setString(5, fileDescriptor.getAsset().getFullURI());
                            ps.setString(
                                    6,
                                    AssetType.of(fileIntegrationCommand.requiredBucketName())
                                            .getAssetCode()
                                            .toString());
                            ps.setTimestamp(7, fileDescriptor.getAsset().getCreatedAt());
                            ps.setTimestamp(8, fileDescriptor.getAsset().getUpdatedAt());
                        }

                        @Override
                        public int getBatchSize() {
                            return flatFileDescriptors.size();
                        }
                    });

            return true;
        } catch (Exception e) {
            throw new IllegalStateException("자원 정보 저장에 실패하였습니다.", e);
        }
    }
}
