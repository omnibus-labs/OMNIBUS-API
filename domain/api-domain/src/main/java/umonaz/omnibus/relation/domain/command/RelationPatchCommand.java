package umonaz.omnibus.relation.domain.command;

import lombok.Builder;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;

@Builder
public record RelationPatchCommand(Status status, RelationName relationName) {}
