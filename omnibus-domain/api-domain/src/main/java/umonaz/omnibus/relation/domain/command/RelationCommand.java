package umonaz.omnibus.relation.domain.command;

import lombok.Builder;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
@Builder
public record RelationCommand(

    RelationName relationName,

    String targetId

) {
    
    public Relation toEntity(){
        return Relation.builder()
                       .relationName(relationName)
                       .build();
    }
    
} 
