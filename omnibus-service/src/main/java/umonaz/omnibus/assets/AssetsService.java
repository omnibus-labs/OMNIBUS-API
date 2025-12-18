package umonaz.omnibus.assets;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;  
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.assets.rdb.command.AssetsCommmand;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.assets.repository.AssetsRepository;
import umonaz.omnibus.utils.FileManageMent;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetsService {

    private final AssetsRepository assetsRepository;

    // public Assets createAssets(final AssetsCommmand assetsCommmand){
    //     try {
    //         FileManageMent.save(assetsCommmand.file());
    //     } catch (IOException e) {
    //         throw new UnsupportedOperationException("파일 저장 중 오류가 발생했습니다");
    //     }
    //     return assetsRepository.save(assetsCommmand.toEntity());
    // }
    
    // public byte[] loadAssets(final String path){
    //     try {
    //         return FileManageMent.load(assetsRepository.findByEncryptFileName(path).orElseThrow().getFileName());
    //     } catch ( NoSuchElementException |IOException e) {
    //         throw new UnsupportedOperationException("파일 로딩 중 오류가 발생했습니다");
    //     }

    // }
}