package umonaz.omnibus.interior.facade;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.usecase.GetAssetUseCase;
import umonaz.omnibus.interior.exception.InteriorInvalidTypeException;
import umonaz.omnibus.interior.mapper.InteriorMapper;
import umonaz.omnibus.interior.rdb.command.InteriorCommand;
import umonaz.omnibus.interior.rdb.command.InteriorPatchCommand;
import umonaz.omnibus.interior.rdb.command.param.OptionCommand;
import umonaz.omnibus.interior.rdb.core.constant.InteriorType;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.repository.InteriorRepository;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.interior.usecase.RegisterOptionForInteriorUseCase;

@Service
@RequiredArgsConstructor
public class InteriorFacade {

    // service - useCase
    private final GetInteriorUseCase getInteriorUsecase;
    private final GetAssetUseCase getAssetsUseCase;
    private final RegisterOptionForInteriorUseCase registerOptionForInteriorUseCase;

    // repository
    private final InteriorRepository interiorRepository;
    private final InteriorMapper interiorMapper;

    @Transactional
    public Interior createInterior(final InteriorCommand interiorCommand) {

        // 기본 이미지 설정
        Interior instance = setDefaultImage(interiorCommand);

        return interiorRepository.save(instance);
    }

    @Transactional
    public Interior patchInterior(final String id, final InteriorPatchCommand interiorPatchCommand) {
        Interior instance = getInteriorUsecase.execute(UUID.fromString(id));

        if (Objects.nonNull(interiorPatchCommand.previewAssetsId())) {
            // 기본 이미지 설정
            instance = setDefaultImage(interiorPatchCommand, instance);
        }

        switch (instance) {
            case Wall wall -> interiorMapper.wallPatchMap(wall, interiorPatchCommand);
            case Floor floor -> interiorMapper.floorPatchMap(floor, interiorPatchCommand);
            case Prop prop -> interiorMapper.propPatchMap(prop, interiorPatchCommand);
            default -> throw new InteriorInvalidTypeException();
        }
        return instance;
    }

    // 연관관계 설정
    private Interior initialize(final InteriorCommand interiorCommand) {
        if (interiorCommand.type().equals(InteriorType.PROP)
                && Objects.nonNull(interiorCommand.propParam().variantParam())) {
            Prop prop = (Prop) interiorCommand.toEntity();
            return prop.assignInteriorVariant(
                    interiorCommand.propParam().variantParam().toEntity());
        }

        return interiorCommand.toEntity();
    }

    private Interior setDefaultImage(final InteriorCommand interiorCommand) {
        // 연관관계 설정 interior(prop) - variant
        Interior instance = initialize(interiorCommand);

        // 이미지 조회
        Asset asset = getAssetsUseCase.execute(UUID.fromString(interiorCommand.previewAssetsId()));

        // 연관관계 설정
        return instance.assignImage(asset);
    }

    private Interior setDefaultImage(final InteriorPatchCommand interiorPatchCommand, final Interior interior) {

        // 이미지 조회
        Asset asset = getAssetsUseCase.execute(UUID.fromString(interiorPatchCommand.previewAssetsId()));

        // 연관관계 설정
        return interior.assignImage(asset);
    }

    public Interior findInterior(final String id) {
        return getInteriorUsecase.execute(UUID.fromString(id));
    }

    public List<Interior> findInteriors() {
        return getInteriorUsecase.execute();
    }

    public Interior createOptionForInterior(final String interiorId, final OptionCommand optionCommand) {
        return registerOptionForInteriorUseCase.execute(UUID.fromString(interiorId), optionCommand);
    }
}
