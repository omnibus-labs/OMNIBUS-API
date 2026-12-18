package umonaz.omnibus.doodle.domain.command;

import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.file.UploadFile;

@Builder
public record DoodleImageCommand(UUID doorId, UUID uploaderId, UploadFile image) {}
