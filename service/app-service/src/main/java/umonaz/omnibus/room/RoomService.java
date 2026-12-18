package umonaz.omnibus.room;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.current.CurrentInterior;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final GetUserForRoomUseCase getUserUseCase;
    private final GetInteriorUseCase getInteriorUseCase;
    private final UserRepository userRepository;

    @Transactional
    public Room findMyRoomOrDefault(final UUID userId) {
        final Users user = getUserUseCase.execute(userId);
        return Objects.isNull(user.getRoom()) ? createRoom(user) : user.getRoom();
    }

    @Transactional
    public Room createRoom(final Users user) {
        return userRepository.save(user.setRelationShip(Room.empty())).getRoom();
    }

    @Transactional
    public Room patchRoom(final RoomCommand roomCommand, final UUID userId) {
        final Room room = findMyRoomOrDefault(userId);
        final CurrentInterior currentInterior = room.getCurrentInterior();

        When.of(roomCommand)
                .when((rq) -> rq.existsCurrentWall(), (rq) -> {
                    Wall wall = getInteriorUseCase.execute(
                            UUID.fromString(rq.wallParam().wallId()), Wall.class);
                    currentInterior.setRelationShip(wall, rq.wallParam().toEntity(wall));
                })
                .when((rq) -> rq.existsCurrentFloor(), (rq) -> {
                    Floor floor = getInteriorUseCase.execute(
                            UUID.fromString(rq.floorParam().floorId()), Floor.class);
                    currentInterior.setRelationShip(floor, rq.floorParam().toEntity(floor));
                })
                .when(RoomCommand::existsCurrentProps, (rq) -> {
                    List<UUID> requestedPropIds = rq.currentPropParams().stream()
                            .map(param -> UUID.fromString(param.propId()))
                            .toList();

                    Map<UUID, Prop> catalog = requestedPropIds.isEmpty()
                            ? Collections.emptyMap()
                            : getInteriorUseCase.execute(requestedPropIds, Prop.class).stream()
                                    .collect(Collectors.toMap(Prop::getId, Function.identity()));

                    Map<UUID, CurrentProp> placed = currentInterior.getCurrentProps().stream()
                            .collect(Collectors.toMap(prop -> prop.getId().getPropId(), Function.identity()));

                    currentInterior.setRelationShip(rq.currentPropParams().stream()
                            .map(param -> placeProp(currentInterior, catalog, placed, param))
                            .toList());
                })
                .when(RoomCommand::existsVisitPermission, (rq) -> room.changeVisitPermission(rq.visitPermission()));
        return room;
    }

    private static CurrentProp placeProp(
            final CurrentInterior currentInterior,
            final Map<UUID, Prop> catalog,
            final Map<UUID, CurrentProp> placed,
            final CurrentPropParam param) {
        final UUID propId = UUID.fromString(param.propId());
        final CurrentProp alreadyPlaced = placed.get(propId);

        if (Objects.nonNull(alreadyPlaced)) {
            alreadyPlaced.setSettings(param.toEntity(alreadyPlaced.getProp()));
            return alreadyPlaced;
        }

        final Prop prop = catalog.get(propId);
        return CurrentProp.of(prop, currentInterior, param.toEntity(prop));
    }

    private static class When<T> {

        private final T t;

        private When(T t) {
            this.t = t;
        }

        static <T> When<T> of(T t) {
            return new When<>(t);
        }

        When<T> when(Predicate<? super T> predicate, Consumer<? super T> consumer) {
            if (predicate.test(t)) {
                consumer.accept(t);
            }
            return this;
        }
    }
}
