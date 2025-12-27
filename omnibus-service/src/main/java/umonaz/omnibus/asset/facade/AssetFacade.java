package umonaz.omnibus.asset.facade;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.command.AssetCommmand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.GetAssetService;
import umonaz.omnibus.asset.port.in.GetImageService;
import umonaz.omnibus.asset.port.in.RegisterAssetService;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.event.CreateImageEvent;
import umonaz.omnibus.event.publisher.EventPublisher;

@Service
@RequiredArgsConstructor
public class AssetFacade implements AssetService{

    // service
    private final GetAssetService getAssetService;

    private final RegisterAssetService registerAssetService;

    private final GetImageService getImageService;

    // event publisher
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public Asset createAsset(AssetCommmand assetCommmand) {
        Asset creationAsset = registerAssetService.execute( assetCommmand.toEntity() );

        eventPublisher.publish(
             CreateImageEvent.builder()
                             .image( assetCommmand.file() )
                             .build()
        );

        return creationAsset;
    }

    @Override
    @Transactional( readOnly = true )
    public StreamingResponseBody findImage(String encryptFileName) {
        return getImageService.execute( encryptFileName );
    }

    @Override
    @Transactional( readOnly = true )
    public List<Asset> findAssets() {
        return getAssetService.execute();
    }

    
}