package com.omnibus.web.rest.door.dto.nested;

import java.util.List;
import java.util.Map;

public record CurrentSignRequest(
    List<String> handleId,

    Map<String, Object> settings
) {

}