package umonaz.omnibus.seed.repository.impl;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

@Repository
@RequiredArgsConstructor
public class AssetProvisioningRepository {

    private static final String INSERT_QUERY =
            """
            INSERT IGNORE INTO asset ( asset_id, content_type, file_name, encrypt_file_name, full_uri, asset_type, created_at, updated_at )
            VALUES ( ?, ?, ?, ?, ?, ?, ?, ? )
            """;

    private final JdbcTemplate jdbcTemplate;

    public int saveAll(final List<SeedResource> resources) {
        if (resources.isEmpty()) {
            return 0;
        }

        try {
            long before = count();

            jdbcTemplate.batchUpdate(INSERT_QUERY, new BatchPreparedStatementSetter() {

                @Override
                public void setValues(final PreparedStatement ps, final int index) throws SQLException {
                    Asset asset = resources.get(index).asset();

                    ps.setBytes(1, UuidToBytesConverter.generate(asset.getId()));
                    ps.setString(2, asset.getContentType());
                    ps.setString(3, asset.getFileName());
                    ps.setString(4, asset.getEncryptFileName());
                    ps.setString(5, asset.getFullURI());
                    ps.setString(6, asset.getAssetType().getAssetCode().toString());
                    ps.setTimestamp(7, asset.getCreatedAt());
                    ps.setTimestamp(8, asset.getUpdatedAt());
                }

                @Override
                public int getBatchSize() {
                    return resources.size();
                }
            });

            return (int) (count() - before);
        } catch (RuntimeException e) {
            throw new SeedException("자원 정보 저장에 실패하였습니다.", e);
        }
    }

    private long count() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM asset", Long.class);
        return count == null ? 0L : count;
    }
}
