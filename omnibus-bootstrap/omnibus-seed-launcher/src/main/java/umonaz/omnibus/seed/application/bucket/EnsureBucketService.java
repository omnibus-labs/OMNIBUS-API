package umonaz.omnibus.seed.application.bucket;


import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.seed.application.bucket.constant.RequiredBucketName;
import umonaz.omnibus.seed.util.ProgressBarProvider;

/**
 * 운영에 반드시 필요한 버킷이 존재하는지 확인하고, 존재하지 않는다면 생성하는 서비스
 */
@Service
@RequiredArgsConstructor
public class EnsureBucketService {

    private final CheckBucketService checkBucketService;
    private final RegisterBucketService registerBucketService;

    private final static ProgressBarStyle BUCKET_ENSURE_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                                             .refreshPrompt("\r")
                                                                                             .leftBracket("│\u001b[34m")
                                                                                             .delimitingSequence("")
                                                                                             .rightBracket("\u001b[0m│")
                                                                                             .block('█')
                                                                                             .space(' ')
                                                                                             .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                                             .rightSideFractionSymbol(' ')
                                                                                             .build();

    public boolean execute() {
        try{
            ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "운영 버킷 확인 및 생성", BUCKET_ENSURE_PROGRESS_BAR_STYLE );
            progressBarProvider.execute( RequiredBucketName.values() , requiredBucketName -> {
                 //버킷 존재 유무 확인
                 if( checkBucketService.validateExistenceBucket( requiredBucketName ) ) {
                     //버킷이 존재하지 않는다면, properties 정보에 근거해서 버킷 생성
                     registerBucketService.createBucket( requiredBucketName );
                 }
            });
            return true;
        }
        catch(Exception e){
            e.printStackTrace();
            return false;
        }
    }
}
