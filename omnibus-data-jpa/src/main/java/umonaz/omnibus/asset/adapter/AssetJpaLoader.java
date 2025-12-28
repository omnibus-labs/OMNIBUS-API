package umonaz.omnibus.asset.adapter;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.common.annotation.Loader;

@Loader
@RequiredArgsConstructor
public class AssetJpaLoader implements AssetLoader {

    //repository
    private final AssetRepository assetRepository;

    @Override
    public List<Asset> load() {
        return assetRepository.findAll();
    }

    @Override
    public Asset loadByEncryptFileName(String encryptFileName) {
        return assetRepository.findByEncryptFileName( encryptFileName )
                              .orElseThrow( () -> new UnsupportedOperationException("해당하는 암호화된 파일 이름의 자산이 존재하지 않습니다.") );
    }


    @Override
    public Asset loadById(UUID id) {
        return assetRepository.findById(id)
                              .orElseThrow( () -> new UnsupportedOperationException("등록된 파일이 아닙니다"));
    }

    @Override
    public List<Asset> loadByIds(Collection<UUID> ids) {
        return assetRepository.findByIdIn(ids);
    }

    
}
