package umonaz.omnibus.asset.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.out.AssetSaver;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.data.annotation.Saver;


@Saver
@RequiredArgsConstructor
public class AssetJpaSaver implements AssetSaver {

    //repository
    private final AssetRepository assetRepository;

    @Override
    public Asset execute(Asset asset) {
        return assetRepository.save( asset );
    }

}
