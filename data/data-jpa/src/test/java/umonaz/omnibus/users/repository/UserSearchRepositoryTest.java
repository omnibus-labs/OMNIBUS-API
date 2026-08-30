package umonaz.omnibus.users.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("UserRepository — 인연 찾기 검색")
class UserSearchRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users viewer;
    private Users hongGilDong;
    private Users hongGilSun;

    @BeforeEach
    void setUp() {
        viewer = persistUser("검색하는 사람", "APPLE-0001", "01000000000", false);
        hongGilDong = persistUser("홍길동", "APPLE-0042", "01012345678", false);
        hongGilSun = persistUser("홍길순", "banana-0042", "01087654321", true);

        entityManager.flush();
        entityManager.clear();
    }

    private Users persistUser(
            final String name, final String userCode, final String phoneNumber, final boolean allowPhoneSearch) {
        return persist(newUser(name, userCode, phoneNumber, allowPhoneSearch)
                .build()
                .setRelationShip(Door.builder().build()));
    }

    private Users.UsersBuilder newUser(
            final String name, final String userCode, final String phoneNumber, final boolean allowPhoneSearch) {
        return Users.builder()
                .name(name)
                .userCode(userCode)
                .phoneNumber(phoneNumber)
                .setting(Setting.builder().allowPhoneSearch(allowPhoneSearch).build())
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID());
    }

    private Users persist(final Users user) {
        return entityManager.persist(user);
    }

    /** setUp 에서 clear 한 뒤라 준영속 인스턴스를 그대로 연관에 걸면 안 된다. 같은 행을 가리키는 참조를 다시 얻는다. */
    private Users reference(final Users user) {
        return entityManager.getEntityManager().getReference(Users.class, user.getId());
    }

    /** 실제 호출부(UserSearchFacade)가 만드는 것과 같은 부분 일치 패턴. */
    private List<UUID> searchIds(final String keyword) {
        return searchIds(keyword, null);
    }

    private List<UUID> searchIds(final String keyword, final String phoneNumber) {
        return userRepository
                .searchUsers(viewer.getId(), "%" + keyword.toLowerCase() + "%", phoneNumber, PageRequest.of(0, 20))
                .stream()
                .map(Users::getId)
                .toList();
    }

    @Test
    @DisplayName("이름 일부로 찾는다")
    void findsByPartialName() {
        assertThat(searchIds("길동")).containsExactly(hongGilDong.getId());
    }

    @Test
    @DisplayName("이름 일부가 여럿에 걸리면 모두 내려준다")
    void findsEveryPartialNameMatch() {
        assertThat(searchIds("홍길")).containsExactlyInAnyOrder(hongGilDong.getId(), hongGilSun.getId());
    }

    @Test
    @DisplayName("고유번호 일부로 찾는다")
    void findsByPartialUserCode() {
        assertThat(searchIds("APPLE")).containsExactly(hongGilDong.getId());
    }

    @Test
    @DisplayName("고유번호는 대소문자를 가리지 않는다")
    void findsUserCodeIgnoringCase() {
        // MySQL 콜레이션은 이미 대소문자를 무시하지만 H2 는 가린다. lower 비교가 빠지면 여기서 걸린다.
        assertThat(searchIds("BANANA")).containsExactly(hongGilSun.getId());
    }

    @Test
    @DisplayName("연락처 검색을 허용한 사용자는 번호 전체로 찾는다")
    void findsByPhoneNumberWhenAllowed() {
        assertThat(searchIds("01087654321", "01087654321")).containsExactly(hongGilSun.getId());
    }

    @Test
    @DisplayName("연락처 검색을 허용하지 않은 사용자는 번호로 찾히지 않는다")
    void hidesPhoneNumberWhenNotAllowed() {
        assertThat(searchIds("01012345678", "01012345678")).isEmpty();
    }

    @Test
    @DisplayName("연락처 검색을 껐어도 이름·고유번호로는 그대로 찾힌다")
    void keepsNameSearchWhenPhoneSearchDisabled() {
        // 설정이 가리는 것은 「번호로 찾히는 것」이지 존재 자체가 아니다.
        assertThat(searchIds("길동")).containsExactly(hongGilDong.getId());
    }

    @Test
    @DisplayName("설정을 저장한 적 없는 사용자도 번호로 찾히지 않는다")
    void hidesPhoneNumberWhenSettingIsNull() {
        Users legacy = persist(newUser("설정없음", "APPLE-0777", "01011112222", false)
                .setting(null)
                .build()
                .setRelationShip(Door.builder().build()));
        entityManager.flush();
        entityManager.clear();

        assertThat(searchIds("01011112222", "01011112222")).doesNotContain(legacy.getId());
        assertThat(searchIds("설정없음")).containsExactly(legacy.getId());
    }

    @Test
    @DisplayName("본인은 결과에서 뺀다")
    void excludesSelf() {
        assertThat(searchIds("검색하는")).isEmpty();
    }

    @Test
    @DisplayName("내가 차단한 사용자는 결과에서 뺀다")
    void excludesUsersIBlocked() {
        entityManager.persist(UserBlock.of(reference(viewer), reference(hongGilDong)));
        entityManager.flush();
        entityManager.clear();

        assertThat(searchIds("홍길")).containsExactly(hongGilSun.getId());
    }

    @Test
    @DisplayName("나를 차단한 사용자도 결과에서 뺀다")
    void excludesUsersWhoBlockedMe() {
        // 검색으로 상대를 찾아 문까지 갈 수 있으면 차단이 막으려던 접촉이 그대로 남는다.
        entityManager.persist(UserBlock.of(reference(hongGilDong), reference(viewer)));
        entityManager.flush();
        entityManager.clear();

        assertThat(searchIds("홍길")).containsExactly(hongGilSun.getId());
    }

    @Test
    @DisplayName("문이 없는 사용자는 결과에서 뺀다")
    void excludesUsersWithoutDoor() {
        // 결과를 누르면 그 사람의 문으로 간다. 갈 곳이 없는 온보딩 미완료 사용자는 목록에 있어도 쓸모가 없다.
        Users notOnboarded =
                persist(newUser("홍길삼", "APPLE-0099", "01033334444", true).build());
        entityManager.flush();
        entityManager.clear();

        assertThat(searchIds("홍길")).doesNotContain(notOnboarded.getId());
    }

    @Test
    @DisplayName("와일드카드를 escape 한 검색어는 전체를 긁지 않는다")
    void doesNotMatchEveryoneOnEscapedWildcard() {
        // 호출부가 '%' 를 '!%' 로 바꿔 넘긴다. escape 가 빠지면 이 검색어 하나에 전 사용자가 실려 나간다.
        assertThat(userRepository.searchUsers(viewer.getId(), "%!%%", null, PageRequest.of(0, 20)))
                .isEmpty();
    }

    @Test
    @DisplayName("결과는 상한만큼만 내려준다")
    void limitsResultSize() {
        for (int index = 0; index < 5; index++) {
            persistUser("검색상한" + index, "LIMIT-000" + index, "0102222000" + index, false);
        }
        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.searchUsers(viewer.getId(), "%검색상한%", null, PageRequest.of(0, 3)))
                .hasSize(3);
    }
}
