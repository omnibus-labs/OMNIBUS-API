package com.omnibus.web.rest.door.dto.nested;

import java.util.Map;

public record CurrentPaintRequest(

    String paintId,

    Map<String, Object> settings
) {

}