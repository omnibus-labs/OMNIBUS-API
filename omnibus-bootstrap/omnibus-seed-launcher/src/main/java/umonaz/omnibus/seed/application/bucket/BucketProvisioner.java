package umonaz.omnibus.seed.application.bucket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.seed.common.annotation.Provisioner;
import umonaz.omnibus.seed.common.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.util.ProgressBarProvider;

/**
 * 운영에 반드시 필요한 버킷이 존재하는지 확인하고, 존재하지 않는다면 생성하는 서비스
 */
@Provisioner
@RequiredArgsConstructor
@Slf4j
public class BucketProvisioner {

    //service 
    private final BucketDeletionService deleteBucketService;
    private final BucketCheckService checkBucketService;
    private final BucketCreationService bucketCreationService;

    //progress bar style
    private final static ProgressBarStyle BUCKET_PROVISIONER_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                                             .refreshPrompt("\r")
                                                                                             .leftBracket("│\u001b[31m")
                                                                                             .delimitingSequence("")
                                                                                             .rightBracket("\u001b[0m│")
                                                                                             .block('█')
                                                                                             .space(' ')
                                                                                             .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                                             .rightSideFractionSymbol(' ')
                                                                                             .build();

    public void execute() {
        ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "운영 버킷 확인 및 생성", BUCKET_PROVISIONER_PROGRESS_BAR_STYLE );

        //기존에 존재하는 모든 버킷 삭제(service가 붙은 버킷은 삭제하지 않는다.)
        deleteBucketService.deleteAllBuckets();

        //운영에 반드시 필요한 버킷이 존재하는지 확인하고, 존재하지 않는다면 생성
        progressBarProvider.execute( RequiredBucketName.values() , requiredBucketName -> {
             //버킷 존재 유무 확인
             if( !checkBucketService.validateExistenceBucket( requiredBucketName ) ) {
                 //버킷이 존재하지 않는다면, properties 정보에 근거해서 버킷 생성
                 bucketCreationService.createBucket( requiredBucketName );
             }
             
        });
    }
}
