package umonaz.omnibus.api.relation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.validator.ValidUUID;

import static umonaz.omnibus.common.CrudGroup.*;

public record RelationRequest(
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    RelationName relationName,

    @ValidUUID( 
    groups = {
        Create.class,
        Update.class
    })
    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String targetId

) {
    
    public RelationCommand toCommand() {
        return RelationCommand.builder()
                              .relationName(relationName)
                              .targetId(targetId)
                              .status( Status.PENDING )
                              .build();
    }
    
} 
