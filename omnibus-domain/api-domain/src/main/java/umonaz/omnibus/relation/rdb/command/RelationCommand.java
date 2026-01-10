package umonaz.omnibus.relation.rdb.command;

import lombok.Builder;
import umonaz.omnibus.relation.rdb.core.constant.RelationName;
import umonaz.omnibus.relation.rdb.core.constant.Status;
import umonaz.omnibus.relation.rdb.entity.Relation;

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
