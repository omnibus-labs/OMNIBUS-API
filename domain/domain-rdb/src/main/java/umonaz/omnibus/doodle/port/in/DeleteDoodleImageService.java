package umonaz.omnibus.doodle.port.in;

import java.util.UUID;

public interface DeleteDoodleImageService {

    /**
     * 문의 낙서를 통째로 지운다.
     *
     * <p>낙서가 없는 문에 불러도 아무 일도 하지 않는다. 「지워진 상태로 만든다」가 목적이라 두 번 눌러도
     * 결과가 같아야 하고, 이미 비어 있다고 오류로 돌려보내면 앱이 지우기 버튼을 언제 열어 둘지를 따로
     * 계산해야 한다.
     */
    void execute(final UUID doorId);
}
