package umonaz.omnibus.asset.usecase;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import umonaz.omnibus.asset.core.error.AssetErrorCode;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotFoundException;
import umonaz.omnibus.asset.port.in.GetImageService;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.client.common.AmazonS3Properties;
import umonaz.omnibus.common.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetImageUseCase implements GetImageService {

    //loader
    private final AssetLoader assetLoader;

    //client
    private final S3Client s3Client;

    //properties
    private final AmazonS3Properties amazonS3Properties;

    @Override
    @Transactional( readOnly = true ) 
    public StreamingResponseBody execute( String encryptFileName ) {
        
        Asset imageDetail = assetLoader.loadByEncryptFileName( encryptFileName );
        
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                                                            .bucket( amazonS3Properties.bucket() )
                                                            .key( imageDetail.getFileName() )
                                                            .build();
        
        try{
            ResponseInputStream<GetObjectResponse> result = s3Client.getObject( getObjectRequest );
            
            return outputStream -> {
                try( outputStream ){
                    result.transferTo(outputStream);
                }
            };
        }
        catch ( Exception e ) {
            throw new AssetNotFoundException( AssetErrorCode.IMAGE_NOT_FOUND , " 해당 이미지를 찾을 수 없습니다." );
        }
    }

}
