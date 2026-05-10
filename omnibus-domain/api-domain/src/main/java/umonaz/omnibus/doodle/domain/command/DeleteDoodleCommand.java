package umonaz.omnibus.doodle.domain.command;

import lombok.Builder;

@Builder
public record DeleteDoodleCommand(

        // 삭제할 낙서의 아이디
        String doodleId,

        // 포스트잇 작성자
        String senderUserId) {}
