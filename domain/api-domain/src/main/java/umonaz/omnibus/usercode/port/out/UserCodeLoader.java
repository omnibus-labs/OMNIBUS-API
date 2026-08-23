package umonaz.omnibus.usercode.port.out;

import java.util.List;

public interface UserCodeLoader {

    /**
     * 해당 prefix 로 이미 확정된 suffix 목록.
     *
     * <p>탈퇴는 하드 삭제라 탈퇴자의 번호는 자연히 목록에서 빠지고 재배정 대상이 된다.
     */
    public List<Integer> loadAssignedSuffixes(final String prefix);
}
