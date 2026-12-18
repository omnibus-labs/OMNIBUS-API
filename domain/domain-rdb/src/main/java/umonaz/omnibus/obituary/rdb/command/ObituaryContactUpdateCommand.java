package umonaz.omnibus.obituary.rdb.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 부고 연락처 수정 요청 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ObituaryContactUpdateCommand {

    /**
     * 수신자의 이름 (필수)
     */
    private String name;

    private String phoneNumber;

    private String targetUserId;

    /**
     * phoneNumber나 targetUserId 중 하나는 반드시 존재하는지 검증
     */
    public boolean hasValidContact() {
        return (phoneNumber != null && !phoneNumber.trim().isEmpty())
                || (targetUserId != null && !targetUserId.trim().isEmpty());
    }
}
