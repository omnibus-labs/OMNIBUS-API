package umonaz.omnibus.relation.domain.command;

import lombok.Builder;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;

@Builder
public record RelationCommand(

    RelationName relationName,

    String targetId,

    Status status

) {
    
    public Relation toEntity(){
        return Relation.builder()
                       .relationName(relationName)
                       .status(status)
                       .build();
    }
    
} 
