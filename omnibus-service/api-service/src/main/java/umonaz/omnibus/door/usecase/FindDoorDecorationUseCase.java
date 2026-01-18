package umonaz.omnibus.door.usecase;

import java.util.Collection;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.door.rdb.service.decoration.FindDoorDecorationService;
import umonaz.omnibus.door.repository.DoorDecorationRepository;

@UseCase
@RequiredArgsConstructor
public class FindDoorDecorationUseCase implements FindDoorDecorationService{

    // repository
    private final DoorDecorationRepository doorDecorationRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean execute(final UUID doorDecorationId) {
        return doorDecorationRepository.existsById(doorDecorationId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean execute(final Collection<UUID> doorDecorationIds) {
        return doorDecorationRepository.existsByIdIn(doorDecorationIds);
    }

}
