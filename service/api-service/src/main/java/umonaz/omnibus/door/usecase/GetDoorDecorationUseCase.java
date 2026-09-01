package umonaz.omnibus.door.usecase;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.exception.DoorDecorationInvalidTypeException;
import umonaz.omnibus.decoration.exception.DoorDecorationNotFoundException;
import umonaz.omnibus.decoration.port.in.GetDoorDecorationService;
import umonaz.omnibus.decoration.repository.DoorDecorationRepository;

@Service
@RequiredArgsConstructor
public class GetDoorDecorationUseCase implements GetDoorDecorationService {

    private final DoorDecorationRepository doorDecorationRepository;

    @Override
    @Transactional(readOnly = true)
    public DoorDecoration execute(UUID doorDecorationId) {
        return doorDecorationRepository.findById(doorDecorationId).orElseThrow(DoorDecorationNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoorDecoration> execute() {
        return doorDecorationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoorDecoration> execute(Collection<UUID> ids) {
        return doorDecorationRepository.findByIdIn(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> T execute(UUID doorDecorationId, Class<T> classInstance) {
        DoorDecoration doorDecoration =
                doorDecorationRepository.findById(doorDecorationId).orElseThrow(DoorDecorationNotFoundException::new);

        if (classInstance.isInstance(doorDecoration)) {
            return classInstance.cast(doorDecoration);
        }

        throw new DoorDecorationNotFoundException();
    }

    /**
     * 카탈로그 이름으로 특정 타입의 꾸미기를 찾는다. 없으면 빈 값이다.
     *
     * <p>이름에 유니크 제약이 없어 목록으로 받아 타입이 맞는 첫 건을 집는다. 없을 때 예외로 던지지 않는 것은 호출부가
     * 문 생성의 기본 꾸미기를 고르는 자리이기 때문이다. 기본값을 못 골랐다고 문을 못 만들게 두면, 카탈로그가 비어 있는
     * 환경에서 신규 사용자가 통째로 막힌다.
     */
    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> Optional<T> executeByName(final String name, final Class<T> classInstance) {
        return doorDecorationRepository.findAllByName(name).stream()
                .filter(classInstance::isInstance)
                .map(classInstance::cast)
                .findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> List<T> execute(Collection<UUID> ids, Class<T> classInstance) {
        List<DoorDecoration> doorDecorations = doorDecorationRepository.findByIdIn(ids);

        doorDecorations.forEach(doorDecoration -> {
            if (classInstance.isInstance(doorDecorations)) {
                throw new DoorDecorationInvalidTypeException();
            }
        });

        return doorDecorations.stream().map(classInstance::cast).collect(Collectors.toList());
    }
}
