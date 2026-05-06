package umonaz.omnibus.asset.service;

import java.util.List;

import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetService {

    public Asset createAsset( final AssetCommand assetCommmand );

    public List<Asset> findAssets();

    public StreamingResponseBody findImage( Asset imageDetail );

    public Asset findAsset(String encryptFileName);
} 