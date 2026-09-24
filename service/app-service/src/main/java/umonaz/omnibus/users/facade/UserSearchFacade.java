package umonaz.omnibus.users.facade;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.users.domain.projection.UserSearchResult;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 인연 찾기 검색.
 *
 * <p>검색어 하나로 이름·고유번호·연락처를 한 번에 훑는다. 앱의 검색창은 입력이 무엇인지 묻지 않으므로 서버가 값의 생김새로 갈래를 정한다.
 */
@Service
@RequiredArgsConstructor
public class UserSearchFacade {

    /**
     * 한 번에 내려줄 최대 인원.
     *
     * <p>페이지네이션을 두지 않았다. 검색은 「찾는 사람이 보이면 누른다」라 20건 안에 없으면 다음 장을 넘기기보다 검색어를 고쳐 쓴다. 이름·고유번호 조회가
     * 풀 스캔이라 상한 없이 열어 두면 흔한 성씨 한 글자에 전 사용자가 실려 나가는 것도 막는다.
     */
    private static final int SEARCH_LIMIT = 20;

    /**
     * 국내 휴대폰·유선 번호. 하이픈과 공백을 지운 뒤 판정한다.
     *
     * <p>이 형태에 맞을 때만 연락처 갈래로 넘긴다. 숫자로 시작하는 검색어를 모두 번호로 보면 고유번호를 숫자로 검색한 요청이 번호 조회로 새 버린다.
     */
    private static final Pattern PHONE_NUMBER = Pattern.compile("^0\\d{8,10}$");

    private final UserRepository userRepository;

    /**
     * 검색어에 걸리는 사용자를 찾는다. 본인은 결과에서 뺀다.
     *
     * <p>본인 제외를 클라이언트에 맡기지 않은 것은, 앱이 걸러도 「20건」 상한을 이미 한 칸 잡아먹은 뒤이기 때문이다.
     */
    @Transactional(readOnly = true)
    public List<UserSearchResult> search(final UUID viewerUserId, final String keyword) {
        final String normalized = keyword.trim();

        return userRepository
                .searchUsers(
                        viewerUserId,
                        toLikePattern(normalized),
                        toPhoneNumberOrNull(normalized),
                        PageRequest.of(0, SEARCH_LIMIT))
                .stream()
                .map(UserSearchResult::of)
                .toList();
    }

    /**
     * 부분 일치 LIKE 패턴으로 바꾼다.
     *
     * <p>검색어에 섞인 와일드카드를 {@code !} 로 escape 한다. 그대로 넘기면 {@code %} 한 글자가 「전부」가 되어 상한만큼의 사용자가 무작위로
     * 실려 나간다. escape 문자 자신을 먼저 치환해야 뒤에 붙인 {@code !} 가 다시 escape 되지 않는다.
     *
     * <p>소문자로 낮춰 두는 쪽은 여기다. 쿼리에서 {@code lower(:keyword)} 로 감싸면 DB 마다 판정이 갈린다.
     */
    static String toLikePattern(final String keyword) {
        final String escaped =
                keyword.toLowerCase().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

    /**
     * 연락처로 볼 수 있는 검색어면 정규화한 번호를, 아니면 {@code null} 을 준다.
     *
     * <p>{@code null} 은 쿼리에서 어떤 행과도 같지 않아 연락처 갈래가 통째로 꺼진 것과 같다. 조건을 따로 분기하지 않아도 된다.
     *
     * <p>DB 는 하이픈 없이 저장하므로 하이픈·공백을 지우고 비교한다. 사용자는 「010-1234-5678」로도 「01012345678」로도 친다.
     */
    static String toPhoneNumberOrNull(final String keyword) {
        final String digits = keyword.replaceAll("[\\s-]", "");
        return PHONE_NUMBER.matcher(digits).matches() ? digits : null;
    }
}
