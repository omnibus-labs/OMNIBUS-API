package umonaz.omnibus.doodles.facade;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodles.DoodleService;
import umonaz.omnibus.doodles.rdb.Doodles;
import umonaz.omnibus.doodles.rdb.command.DoodlesCommand;
import umonaz.omnibus.users.UserService;
import umonaz.omnibus.users.rdb.entity.Users;

@Component
@RequiredArgsConstructor
@Transactional
public class DoodlesFacade {

    private final UserService  userService;

    private final DoodleService doodleService;

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param DoodlesCommand(doodlesCommand)
     * @return Doodles 
     */
    public Doodles createDoodle(final String authorUserId,final String ownerUserId, final DoodlesCommand doodlesCommand){
        List<String> ids = List.of(authorUserId,ownerUserId);
        List<Users> users = userService.findUsers(ids.stream().map(UUID::fromString).toList());

        Map<String, Users> map = users.stream().collect(
            Collectors.toMap(user -> user.getId().toString(), user -> user)
        );

        if(map.size() != 2){
            throw new UnsupportedOperationException("예기치 않은 오류가 발생했습니다.");
        }

        Users authorUser = map.get(authorUserId);
        Users ownerUser = map.get(ownerUserId);

        Doodles doodles = doodlesCommand.toEntity();
        ownerUser.getDoor().setRelationShip(doodles);
        doodles.setRelationShip(authorUser);

        return doodleService.createDoodle(doodles);
    }

}
