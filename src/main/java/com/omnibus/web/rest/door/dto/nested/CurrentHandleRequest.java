package com.omnibus.web.rest.door.dto.nested;

import java.util.Map;

public record CurrentHandleRequest(
    String handleId,

    Map<String, Object> settings
) {

}
