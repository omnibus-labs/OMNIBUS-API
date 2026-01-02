package umonaz.omnibus.seed.application.upload;

import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.application.folder.command.FileIntegrationCommand;
import umonaz.omnibus.seed.common.annotation.Provisioner;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.repository.impl.AssetProvisioningRepository;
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


    private final AssetProvisioningRepository assetProvisioningRepository;

    @Transactional( propagation = Propagation.REQUIRED )
    public void execute( final Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> fileDescriptorMap ){

        List<FileIntegrationCommand> flatFileDescriptors = fileDescriptorMap.entrySet().stream()
                                                                            .flatMap( fileDescriptorEntrySet -> FileIntegrationCommand.of( fileDescriptorEntrySet ) )
                                                                            .toList();

        ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "데이터베이스 반영 (Domain - Asset)", ASSET_PROVISIONER_PROGRESS_BAR_STYLE );

        progressBarProvider.execute( null , () -> {
            assetProvisioningRepository.saveAll( flatFileDescriptors );
        });

    }
}
