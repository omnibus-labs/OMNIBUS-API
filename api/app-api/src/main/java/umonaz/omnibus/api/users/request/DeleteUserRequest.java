package umonaz.omnibus.api.users.request;

import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.common.CrudGroup;

public record DeleteUserRequest (
        @NotNull(
                message = "값이 포함되어야 합니다.",
                groups = {
                        CrudGroup.Delete.class,
                })
        ReasonCode reasonCode
){ }
