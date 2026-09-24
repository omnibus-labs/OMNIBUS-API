package umonaz.omnibus.api.notification.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.notification.response.DoorActivitiesResponse;
import umonaz.omnibus.api.notification.response.UnreadCountResponse;
import umonaz.omnibus.api.notification.swagger.DoorActivityControllerSwagger;
import umonaz.omnibus.notification.facade.DoorActivityFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/door-activities")
public class DoorActivityController implements DoorActivityControllerSwagger {

    private final DoorActivityFacade doorActivityFacade;

    @Override
    @RequestMapping(value = "/received", method = RequestMethod.GET)
    public ApiEntity<DoorActivitiesResponse> requestFindReceivedDoorActivities(
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "20")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    @Max(value = 100, message = "최댓값이 100입니다.")
                    Integer pageSize,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(DoorActivitiesResponse.of(
                doorActivityFacade.findReceived(loginUserId, PageRequest.of(page - 1, pageSize)),
                doorActivityFacade.countUnread(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/unread-count", method = RequestMethod.GET)
    public ApiEntity<UnreadCountResponse> requestCountUnreadDoorActivities(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(UnreadCountResponse.of(doorActivityFacade.countUnread(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/read-all", method = RequestMethod.POST)
    public ApiEntity<Void> requestReadAllDoorActivities(@LoginToken UUID loginUserId) {
        doorActivityFacade.markAllRead(loginUserId);
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/{activityNotificationId}", method = RequestMethod.DELETE)
    public ApiEntity<Void> requestDismissDoorActivity(
            @PathVariable(value = "activityNotificationId") @ValidUUID String activityNotificationId,
            @LoginToken UUID loginUserId) {
        doorActivityFacade.dismiss(loginUserId, UUID.fromString(activityNotificationId));
        return ApiEntity.ok();
    }
}
