package umonaz.omnibus.worker;

import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import umonaz.omnibus.client.common.AmazonS3Properties;
import umonaz.omnibus.event.CreateImageEvent;
import umonaz.omnibus.exception.AssetWorkerErrorException;
import umonaz.omnibus.file.UploadFile;
import umonaz.omnibus.worker.common.Worker;

// PSA
public interface AssetWorker {

    //이미지 업로드 처리
    public void uploadImage( final CreateImageEvent event );

    @Worker
    @RequiredArgsConstructor
    class AssetWorkerImpl implements AssetWorker {

        private final S3Client s3Client;
        
        private final AmazonS3Properties amazonS3Properties;

        @Async
        @TransactionalEventListener( phase = TransactionPhase.BEFORE_COMMIT )
        @Override
        public void uploadImage( final CreateImageEvent event ) {

            final UploadFile uploadFile = event.image();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                                                                .bucket( amazonS3Properties.bucket() )
                                                                .contentType( uploadFile.contentType() )
                                                                .key( uploadFile.uuidFileName() )
                                                                .build();

            try{
                s3Client.putObject( putObjectRequest, RequestBody.fromBytes( uploadFile.getBytes() ) );
            } catch ( Exception e ) {
                throw new AssetWorkerErrorException("이미지 업로드 중 오류가 발생했습니다.. 관리자에게 문의해주세요!");
            }

        }

    }
} 