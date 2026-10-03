# test-quality

## 언제 사용하나
테스트 코드 작성, 테스트 리뷰, 테스트 전략 질문 시 적용한다.
"테스트 작성", "테스트 어떻게 써", "커버리지" 키워드에 반응한다.

## Spring Boot 3.4+ Mock 변경사항

`@MockBean` / `@SpyBean` 은 Spring Boot 3.4 부터 **deprecated**.
`@MockitoBean` / `@MockitoSpyBean` 으로 교체한다.

```java
// Deprecated (Spring Boot 3.4+)
@MockBean private DoorFacade doorFacade;

// 권장
@MockitoBean private DoorFacade doorFacade;
```

## 테스트 계층별 전략

### 단위 테스트 — Service / Facade
```java
@ExtendWith(MockitoExtension.class)
class DoorServiceTest {

    @InjectMocks private DoorService doorService;
    @Mock        private DoorRepository doorRepository;

    @Test
    @DisplayName("존재하지 않는 Door ID로 조회 시 DoorNotFoundException 발생")
    void findById_notFound_throwsException() {
        UUID id = UUID.randomUUID();
        given(doorRepository.findById(id)).willReturn(Optional.empty());

        assertThatThrownBy(() -> doorService.findById(id.toString()))
                .isInstanceOf(DoorNotFoundException.class);
    }
}
```

### 슬라이스 테스트 — Controller
```java
@WebMvcTest(DoorController.class)
class DoorControllerTest {

    @Autowired   private MockMvc mockMvc;
    @MockitoBean private DoorFacade doorFacade;  // Spring Boot 3.4+

    @Test
    @DisplayName("유효하지 않은 UUID로 조회 시 400 반환")
    void find_invalidUUID_returns400() throws Exception {
        mockMvc.perform(get("/api/door/invalid-uuid"))
               .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("존재하는 Door 조회 시 200 + ApiEntity 반환")
    void find_success_returns200() throws Exception {
        given(doorFacade.find(anyString())).willReturn(doorResponse());

        mockMvc.perform(get("/api/door/{id}", UUID.randomUUID()))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(true))
               .andExpect(jsonPath("$.data.id").exists());
    }
}
```

### 통합 테스트 — Repository (DataJpaTest)
```java
@DataJpaTest
@Import(QueryDslConfig.class)
class DoorRepositoryTest {

    @Autowired private DoorRepository doorRepository;

    @Test
    @DisplayName("문 이름으로 검색 시 일치하는 결과 반환")
    void findByName_returnsMatchingDoors() {
        Door door = Door.builder().name("테스트 문").build();
        doorRepository.save(door);

        List<Door> result = doorRepository.findByNameContaining("테스트");

        assertThat(result).hasSize(1)
                          .extracting(Door::getName)
                          .containsExactly("테스트 문");
    }
}
```

### 통합 테스트 — Testcontainers (실제 DB)
```java
@SpringBootTest
@Testcontainers
class DoorIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("omnibus_test");

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired private DoorRepository doorRepository;

    @Test
    @DisplayName("실제 MySQL 환경에서 Door 저장 및 조회")
    void save_and_find_withRealMySQL() {
        Door door = Door.builder().name("통합 테스트 문").build();
        doorRepository.save(door);

        Optional<Door> found = doorRepository.findById(door.getId());
        assertThat(found).isPresent();
    }
}
```

### 아키텍처 테스트 — ArchUnit
```java
@AnalyzeClasses(packages = "umonaz.omnibus")
class ArchitectureTest {

    @ArchTest
    static final ArchRule controllers_should_not_depend_on_repositories =
        noClasses().that().resideInAPackage("..controller..")
                   .should().dependOnClassesThat()
                   .resideInAPackage("..repository..");

    @ArchTest
    static final ArchRule domain_should_not_depend_on_spring =
        noClasses().that().resideInAPackage("..domain..")
                   .should().dependOnClassesThat()
                   .resideInAPackage("org.springframework..");

    @ArchTest
    static final ArchRule services_should_be_annotated =
        classes().that().resideInAPackage("..service..")
                 .and().haveSimpleNameEndingWith("Service")
                 .should().beAnnotatedWith(Service.class);
}
```

## AssertJ 패턴

```java
// 컬렉션
assertThat(result).hasSize(3)
                  .extracting("name")
                  .containsExactly("A", "B", "C");

// 예외
assertThatThrownBy(() -> service.method())
    .isInstanceOf(DoorNotFoundException.class)
    .hasMessageContaining("찾을 수 없습니다");

// 소프트 어서션 — 여러 조건 한번에
assertSoftly(softly -> {
    softly.assertThat(response.id()).isNotNull();
    softly.assertThat(response.name()).isEqualTo("테스트");
});
```

## 테스트 명명 규칙

```
{메서드}_{시나리오}_{기대결과}
find_notFound_throwsException
create_duplicateName_throwsConflictException
findAll_emptyResult_returnsEmptyPage
```

## 체크리스트

- [ ] `@DisplayName` 으로 한국어 설명 작성
- [ ] Arrange-Act-Assert (given-when-then) 구조
- [ ] 성공 케이스 + 실패 케이스 (예외, 빈 결과) 모두 작성
- [ ] Controller 테스트에서 `$.success` 필드 검증
- [ ] `@MockBean` 대신 `@MockitoBean` 사용 (Spring Boot 3.4+)
- [ ] Repository 테스트는 `@DataJpaTest` 또는 Testcontainers 사용
- [ ] `omnibus-test-support` 모듈의 공유 픽스처 활용
- [ ] 중요 아키텍처 규칙은 ArchUnit 으로 자동 검증

## 커버리지 목표
- 핵심 비즈니스 로직 (Service): 80% 이상
- Controller: 주요 성공/실패 경로 최소 커버
- Repository: 커스텀 QueryDSL 쿼리 전수 테스트
