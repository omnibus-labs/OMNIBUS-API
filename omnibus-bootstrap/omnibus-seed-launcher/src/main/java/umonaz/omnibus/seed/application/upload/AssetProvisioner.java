package umonaz.omnibus.seed.application.upload;

import java.nio.ByteBuffer;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.application.folder.command.FileIntegrationCommand;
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
    public void execute( final Map<RequiredBucketName, List<FileCommand>> fileDescriptorMap ){

        List<FileIntegrationCommand> flatFileDescriptors = fileDescriptorMap.entrySet().stream()
                                                                            .flatMap( fileDescriptorEntrySet -> FileIntegrationCommand.of( fileDescriptorEntrySet ) )
                                                                            .toList();

        ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "데이터베이스 반영 (Domain - Asset)", ASSET_PROVISIONER_PROGRESS_BAR_STYLE );

        progressBarProvider.execute( null , () -> {
                try{
                    jdbcTemplate.batchUpdate("INSERT INTO asset ( assets_id, content_type, file_name, encrypt_file_name, full_uri, asset_type,  created_at, updated_at ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ? )", 
                        new BatchPreparedStatementSetter() {

                        @Override
                        public void setValues( PreparedStatement ps, int i ) throws SQLException {
                            FileIntegrationCommand fileIntegrationCommand = flatFileDescriptors.get(i);

                            FileCommand fileDescriptor = fileIntegrationCommand.fileCommand();

                            UUID uuid = fileDescriptor.getAsset().getId();

                            ByteBuffer bb = ByteBuffer.wrap(new byte[16])
                                                      .putLong(uuid.getMostSignificantBits())
                                                      .putLong(uuid.getLeastSignificantBits());

                            ps.setBytes(1, bb.array() );
                            ps.setString( 2, fileDescriptor.getAsset().getContentType() );
                            ps.setString( 3, fileDescriptor.getAsset().getFileName() );
                            ps.setString(4, fileDescriptor.getAsset().getEncryptFileName() );
                            ps.setString(5, fileDescriptor.getAsset().getFullURI() );
                            ps.setString(6, AssetType.of(fileIntegrationCommand.requiredBucketName()).getAssetCode().toString() );
                            ps.setTimestamp(7, fileDescriptor.getAsset().getCreatedAt() );
                            ps.setTimestamp(8, fileDescriptor.getAsset().getUpdatedAt() );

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
