package umonaz.omnibus.asset.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.RegisterAssetService;
import umonaz.omnibus.asset.port.out.AssetSaver;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class RegisterAssetUseCase implements RegisterAssetService {

    private final AssetSaver assetSaver;

    @Override
    @Transactional
    public Asset execute(Asset asset) {
        return assetSaver.execute(asset);
    }
}
