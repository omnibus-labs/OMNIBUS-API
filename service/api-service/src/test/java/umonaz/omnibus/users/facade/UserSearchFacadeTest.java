package umonaz.omnibus.users.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.users.repository.UserRepository;

@DisplayName("UserSearchFacade")
class UserSearchFacadeTest {

    private UserRepository userRepository;
    private UserSearchFacade userSearchFacade;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userSearchFacade = new UserSearchFacade(userRepository);
        given(userRepository.searchUsers(any(), any(), any(), any())).willReturn(List.of());
    }

    /** 한 테스트에서 검색어 여러 개를 확인할 수 있도록 호출마다 새 mock 으로 잰다. */
    private String capturedKeyword(final String query) {
        UserRepository repository = search(query);

        ArgumentCaptor<String> keyword = ArgumentCaptor.forClass(String.class);
        verify(repository).searchUsers(any(), keyword.capture(), any(), any());
        return keyword.getValue();
    }

    private String capturedPhoneNumber(final String query) {
        UserRepository repository = search(query);

        ArgumentCaptor<String> phoneNumber = ArgumentCaptor.forClass(String.class);
        verify(repository).searchUsers(any(), any(), phoneNumber.capture(), any());
        return phoneNumber.getValue();
    }

    private UserRepository search(final String query) {
        UserRepository repository = mock(UserRepository.class);
        given(repository.searchUsers(any(), any(), any(), any())).willReturn(List.of());

        new UserSearchFacade(repository).search(UUID.randomUUID(), query);

        return repository;
    }

    @Nested
    @DisplayName("검색어 정규화")
    class Keyword {

        @Test
        @DisplayName("앞뒤 와일드카드를 붙여 부분 일치로 만든다")
        void wrapsWithWildcards() {
            assertThat(capturedKeyword("길동")).isEqualTo("%길동%");
        }

        @Test
        @DisplayName("소문자로 낮춰 대소문자를 가리지 않게 한다")
        void lowersCase() {
            assertThat(capturedKeyword("APPLE-0042")).isEqualTo("%apple-0042%");
        }

        @Test
        @DisplayName("앞뒤 공백은 검색어로 보지 않는다")
        void trimsSurroundingSpaces() {
            assertThat(capturedKeyword("  길동  ")).isEqualTo("%길동%");
        }

        @Test
        @DisplayName("검색어에 섞인 와일드카드는 escape 한다")
        void escapesWildcards() {
            // escape 하지 않으면 '%' 한 글자로 상한만큼의 사용자가 무작위로 실려 나간다.
            assertThat(capturedKeyword("%")).isEqualTo("%!%%");
            assertThat(capturedKeyword("_")).isEqualTo("%!_%");
        }

        @Test
        @DisplayName("escape 문자 자신도 escape 한다")
        void escapesEscapeCharacter() {
            // '!' 를 먼저 치환하지 않으면 뒤에 붙인 escape 접두어가 다시 escape 되어 패턴이 깨진다.
            assertThat(capturedKeyword("!%")).isEqualTo("%!!!%%");
        }
    }

    @Nested
    @DisplayName("연락처 판정")
    class PhoneNumber {

        @ParameterizedTest(name = "{0} 은 연락처로 본다")
        @ValueSource(strings = {"01012345678", "010-1234-5678", "010 1234 5678", "0212345678"})
        @DisplayName("하이픈·공백을 지운 국내 번호는 연락처 갈래로 넘긴다")
        void normalizesPhoneNumber(final String query) {
            assertThat(capturedPhoneNumber(query)).isEqualTo(query.replaceAll("[\\s-]", ""));
        }

        @ParameterizedTest(name = "{0} 은 연락처로 보지 않는다")
        @ValueSource(strings = {"홍길동", "APPLE-0042", "0042", "01012345678901", "1012345678"})
        @DisplayName("번호 형태가 아니면 연락처 갈래를 끈다")
        void skipsNonPhoneNumber(final String query) {
            // null 은 쿼리에서 어떤 행과도 같지 않아 연락처 조건이 통째로 꺼진 것과 같다.
            assertThat(capturedPhoneNumber(query)).isNull();
        }

        @Test
        @DisplayName("번호 일부만으로는 연락처 검색이 되지 않는다")
        void rejectsPartialPhoneNumber() {
            // 뒷자리 몇 개로 걸리면 무작위 조합으로 남의 번호를 훑을 수 있다.
            assertThat(capturedPhoneNumber("5678")).isNull();
        }
    }

    @Test
    @DisplayName("한 번에 20건까지만 조회한다")
    void limitsResultSize() {
        userSearchFacade.search(UUID.randomUUID(), "홍길동");

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).searchUsers(any(), any(), any(), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(20);
    }

    @Test
    @DisplayName("본인을 뺀 조회를 요청한다")
    void excludesSelf() {
        UUID viewerUserId = UUID.randomUUID();

        userSearchFacade.search(viewerUserId, "홍길동");

        verify(userRepository).searchUsers(eq(viewerUserId), any(), any(), any());
    }
}
