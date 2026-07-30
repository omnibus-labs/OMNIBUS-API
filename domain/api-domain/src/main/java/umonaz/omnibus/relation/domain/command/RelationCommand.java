package umonaz.omnibus.relation.domain.command;

import lombok.Builder;
import umonaz.omnibus.relation.domain.model.Relation;

@Builder
public record RelationCommand(String relationName, String targetId) {

    public Relation toEntity() {
        return Relation.builder().relationName(relationName).build();
    }
}
