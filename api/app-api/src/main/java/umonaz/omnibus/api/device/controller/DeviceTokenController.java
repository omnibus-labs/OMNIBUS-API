package umonaz.omnibus.api.device.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.device.request.FcmTokenDeleteRequest;
import umonaz.omnibus.api.device.request.FcmTokenRequest;
import umonaz.omnibus.api.device.swagger.DeviceTokenControllerSwagger;
import umonaz.omnibus.device.facade.DeviceTokenFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/devices/fcm-token")
public class DeviceTokenController implements DeviceTokenControllerSwagger {

    private final DeviceTokenFacade deviceTokenFacade;

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<Void> requestRegisterFcmToken(
            @Valid @RequestBody FcmTokenRequest fcmTokenRequest, @LoginToken UUID loginUserId) {
        deviceTokenFacade.register(loginUserId, fcmTokenRequest.token(), fcmTokenRequest.platform());
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(method = RequestMethod.DELETE)
    public ApiEntity<Void> requestUnregisterFcmToken(
            @Valid @RequestBody FcmTokenDeleteRequest fcmTokenDeleteRequest, @LoginToken UUID loginUserId) {
        deviceTokenFacade.unregister(loginUserId, fcmTokenDeleteRequest.token());
        return ApiEntity.ok();
    }
}
