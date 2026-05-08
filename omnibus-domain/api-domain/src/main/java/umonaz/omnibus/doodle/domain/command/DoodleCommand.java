package umonaz.omnibus.doodle.domain.command;

import lombok.Builder;

@Builder
public record DoodleCommand(
        DoodleContentCommand doodleContentCommand,

        // 포스트잇 작성자
        String senderUserId,

        // 포스트잇 소유자
        String ownerUserId) {}
