package umonaz.omnibus.seed.application.upload;

import java.nio.ByteBuffer;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.seed.application.folder.FolderCheckService.FileDescriptor;
import umonaz.omnibus.seed.common.annotation.Provisioner;
import umonaz.omnibus.seed.util.ProgressBarProvider;

@Provisioner
@RequiredArgsConstructor
public class AssetProvisioner {

    //progress bar style
    final static ProgressBarStyle ASSET_PROVISIONER_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                                         .refreshPrompt("\r")
                                                                                         .leftBracket("│\u001b[35m")
                                                                                         .delimitingSequence("")
                                                                                         .rightBracket("\u001b[0m│")
                                                                                         .block('█')
                                                                                         .space(' ')
                                                                                         .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                                         .rightSideFractionSymbol(' ')
                                                                                         .build();

    private final JdbcTemplate jdbcTemplate;

    @Transactional( propagation = Propagation.REQUIRED )
    public void execute( final Collection<List<FileDescriptor>> fileDescriptorMap ){

        List<FileDescriptor> flatFileDescriptors = fileDescriptorMap.stream()
                                                                    .flatMap( Collection::stream )
                                                                    .toList();

        ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "데이터베이스 반영 (Domain - Asset)", ASSET_PROVISIONER_PROGRESS_BAR_STYLE );

        progressBarProvider.execute( null , () -> {
                try{
                    jdbcTemplate.batchUpdate("INSERT INTO asset ( assets_id, content_type, file_name, encrypt_file_name, created_at, updated_at ) VALUES ( ?, ?, ?, ?, ?, ? )", 
                        new BatchPreparedStatementSetter() {

                        @Override
                        public void setValues( PreparedStatement ps, int i ) throws SQLException {
                            FileDescriptor fileDescriptor = flatFileDescriptors.get(i);
                            UUID uuid = UUID.randomUUID();
                            ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
                            bb.putLong(uuid.getMostSignificantBits());
                            bb.putLong(uuid.getLeastSignificantBits());
                            ps.setBytes(1, bb.array());
                            ps.setString( 2, fileDescriptor.getAsset().getContentType() );
                            ps.setString( 3, fileDescriptor.getAsset().getFileName() );
                            ps.setString(4, fileDescriptor.getAsset().getEncryptFileName() );
                            Timestamp timestamp = Timestamp.from( Instant.now() );
                            ps.setTimestamp(5, timestamp);
                            ps.setTimestamp(6, timestamp);

                        }

                        @Override
                        public int getBatchSize() {
                            return flatFileDescriptors.size();
                        }
                    });
            }
            catch( Exception e ){
                throw new IllegalStateException("자원 정보 저장에 실패하였습니다.", e);
            }
        });


    }
}
