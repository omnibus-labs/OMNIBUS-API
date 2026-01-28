package umonaz.omnibus.room.facade;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.current.CurrentInterior;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

@Service
@RequiredArgsConstructor
public class RoomFacade {

    //service - usecase
    private final GetUserForRoomUseCase getUserUseCase;
    private final GetInteriorUseCase getInteriorUseCase;

    //repository
    private final UserRepository userRepository;


    //유저 정보를 찾아서 개인 방을 조회
    //방이 존재하지 않으면 새로 생성 
    public Room findMyRoomOrDefault(final String userId){
        //유저 검증
        Users user = getUserUseCase.execute(UUID.fromString(userId));
        
        return getOrHandle(user.getRoom(), () -> createRoom(user));
    }

    @Transactional
    public Room createRoom(Users user){
        //빈방 생성
        return userRepository.save(user.setRelationShip(Room.empty())).getRoom();
    }

    @Transactional
    public Room patchRoom(RoomCommand roomCommand, String userId){
        //유저 정보를 찾아서 개인 방을 조회
        //방이 존재하지 않으면 새로 생성 
        Room room = findMyRoomOrDefault(userId);
        final CurrentInterior currentInterior = room.getCurrentInterior();
        
        //방 정보 업데이트
        When.of(roomCommand)
            .when( (rq) -> rq.existsCurrentWall(), (rq) -> {
                Wall wall = getInteriorUseCase.execute(UUID.fromString(rq.wallParam().wallId()), Wall.class);
                currentInterior.setRelationShip(wall, rq.wallParam().toEntity(wall));
            })
            .when( (rq) -> rq.existsCurrentFloor(), (rq) -> {
                Floor floor = getInteriorUseCase.execute(UUID.fromString(rq.floorParam().floorId()), Floor.class);
                currentInterior.setRelationShip(floor, rq.floorParam().toEntity(floor));
            })
            .when( (rq) -> rq.existsCurrentSign(), (rq) -> {
                List<UUID> ids = rq.currentPropParams().stream().map(cr -> UUID.fromString(cr.propId())).toList();

                List<Prop> props = getInteriorUseCase.execute(ids, Prop.class);

                Map<UUID, Prop> byId = props.stream()
                                            .collect(Collectors.toMap((prop) -> prop.getId(), Function.identity()));
                
                Map<UUID, CurrentProp> byExistId = (currentInterior.getCurrentProps().isEmpty())?
                                                    Collections.emptyMap():
                                                    currentInterior.getCurrentProps().stream().collect(Collectors.toMap((prop) -> prop.getId().getPropId(), Function.identity()));

                List<CurrentProp> currentProps = rq.currentPropParams().stream()
                                                                       .filter(rq_ -> {
                                                                          UUID inspectId = UUID.fromString(rq_.propId());
                                                                          if(byExistId.containsKey(inspectId)){
                                                                              CurrentProp currentProp = byExistId.get(inspectId);
                                                                              currentProp.setSettings(rq_.toEntity(currentProp.getProp()));
                                                                              return false;
                                                                          }
                                                                          return true;
                                                                       })
                                                                       .map(rq_ -> {
                                                                          Prop prop = byId.get(UUID.fromString(rq_.propId()));
                                                                          return CurrentProp.of(byId.get(UUID.fromString(rq_.propId())), currentInterior, rq_.toEntity(prop));
                                                                       }).collect(Collectors.toList());

                //값 초기화
                currentInterior.setRelationShip(currentProps);
            });
        return room;
    }

    private <T> T getOrHandle(T obj, Supplier<? extends T> ifNull){
        if (Objects.isNull(obj)) {
            return ifNull.get();
        }
        return obj;
    }

    private static class When<T>{

        private final T t;

        private When(T t) { this.t = t; }

        static <T> When<T> of(T t) { return new When<>(t); }

        When<T> when(Predicate<? super T> predicate, Consumer<? super T> consumer) { if(predicate.test(t)) { consumer.accept(t); } return this;}
    }

}
