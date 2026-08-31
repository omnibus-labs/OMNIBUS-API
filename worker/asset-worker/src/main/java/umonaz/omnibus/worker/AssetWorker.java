package umonaz.omnibus.worker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import umonaz.omnibus.client.common.AmazonS3Properties;
import umonaz.omnibus.event.CreateImageEvent;
import umonaz.omnibus.event.DeleteImageEvent;
import umonaz.omnibus.exception.AssetWorkerErrorException;
import umonaz.omnibus.file.UploadFile;
import umonaz.omnibus.worker.common.Worker;

// PSA
public interface AssetWorker {

    // 이미지 업로드 처리
    public void uploadImage(final CreateImageEvent event);

    // 회수된 이미지 삭제 처리
    public void deleteImage(final DeleteImageEvent event);

    @Worker
    @RequiredArgsConstructor
    @Slf4j
    class AssetWorkerImpl implements AssetWorker {

        private final S3Client s3Client;

        private final AmazonS3Properties amazonS3Properties;

        @Async
        @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
        @Override
        public void uploadImage(final CreateImageEvent event) {

            final UploadFile uploadFile = event.image();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(amazonS3Properties.bucket())
                    .contentType(uploadFile.contentType())
                    .key(uploadFile.uuidFileName())
                    .build();

            try {
                s3Client.putObject(putObjectRequest, RequestBody.fromBytes(uploadFile.getBytes()));
            } catch (Exception e) {
                log.error("S3 이미지 업로드 실패: key={}, error={}", uploadFile.uuidFileName(), e.getMessage(), e);
                throw new AssetWorkerErrorException("이미지 업로드 중 오류가 발생했습니다.. 관리자에게 문의해주세요!");
            }
        }

        /**
         * 회수된 이미지를 스토리지에서 지운다.
         *
         * <p>업로드와 달리 실패해도 예외를 올리지 않는다. 이미 커밋된 회수를 되돌릴 수 없는 시점인 데다, 남은 객체는 asset 행이 회수 표시된 채로 있어
         * 사용 용량에도 잡히지 않는다. 요금만 조금 새는 고아 파일이라 로그로 남기고 넘어간다.
         */
        @Async
        @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
        @Override
        public void deleteImage(final DeleteImageEvent event) {

            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(amazonS3Properties.bucket())
                    .key(event.fileName())
                    .build();

            try {
                s3Client.deleteObject(deleteObjectRequest);
            } catch (Exception e) {
                // ponytail: 고아 객체는 로그로만 남긴다. 쌓이는 게 문제가 되면 회수 표시된 asset 을 훑는 배치로 올린다.
                log.error("S3 이미지 삭제 실패: key={}, error={}", event.fileName(), e.getMessage(), e);
            }
        }
    }
}
