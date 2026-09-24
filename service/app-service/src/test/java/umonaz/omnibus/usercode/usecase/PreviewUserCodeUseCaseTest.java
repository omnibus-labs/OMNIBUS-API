package umonaz.omnibus.usercode.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.never;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.InvalidPrefixException;
import umonaz.omnibus.usercode.exception.PrefixExhaustedException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.port.out.UserCodeHoldSaver;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("PreviewUserCodeUseCase")
class PreviewUserCodeUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserCodeLoader userCodeLoader;

    @Mock
    private UserCodeHoldSaver userCodeHoldSaver;

    @InjectMocks
    private PreviewUserCodeUseCase previewUserCodeUseCase;

    private final UUID userId = UUID.randomUUID();

    private void givenUserWithoutUserCode() {
        given(userLoader.loadById(userId)).willReturn(Users.builder().id(userId).build());
    }

    /** 요청받은 번호를 그대로 예약해 주는 저장소. */
    private void givenAllSuffixesFree() {
        willAnswer(invocation -> Optional.of(hold(invocation.getArgument(1))))
                .given(userCodeHoldSaver)
                .reserve(eq(userId), any(UserCode.class));
    }

    /** suffix 1, 2 만 남기고 나머지를 확정 처리한다. */
    private List<Integer> allAssignedExceptFirstTwo() {
        return IntStream.rangeClosed(3, UserCode.MAX_SUFFIX).boxed().toList();
    }

    private UserCodeHold hold(final UserCode userCode) {
        return UserCodeHold.builder()
                .holdId(UUID.randomUUID())
                .userId(userId)
                .userCode(userCode)
                .expiresAt(OffsetDateTime.now().plus(UserCodeHold.TTL))
                .build();
    }

    private UserCodePreviewCommand command(final String prefix, final Set<Integer> excluded) {
        return UserCodePreviewCommand.builder()
                .prefix(prefix)
                .excludeSuffixes(excluded)
                .build();
    }

    @Nested
    @DisplayName("preview — 번호 배정")
    class Preview {

        @Test
        @DisplayName("prefix 를 대문자로 정규화해 배정한다")
        void preview_normalizesPrefix() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE")).willReturn(List.of());
            givenAllSuffixesFree();

            UserCodePreview preview = previewUserCodeUseCase.preview(userId, command("apple", Set.of()));

            assertThat(preview.userCode().prefix()).isEqualTo("APPLE");
            assertThat(preview.userCode().value()).matches("^APPLE-[0-9]{4}$");
        }

        @RepeatedTest(20)
        @DisplayName("이미 확정된 suffix 는 배정하지 않는다")
        void preview_skipsAssignedSuffixes() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE")).willReturn(allAssignedExceptFirstTwo());
            givenAllSuffixesFree();

            UserCodePreview preview = previewUserCodeUseCase.preview(userId, command("APPLE", Set.of()));

            assertThat(preview.userCode().suffix()).isIn(1, 2);
        }

        @RepeatedTest(20)
        @DisplayName("excludeSuffixes 로 넘긴 현재 화면 번호는 다시 나오지 않는다")
        void preview_skipsExcludedSuffixes() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE")).willReturn(allAssignedExceptFirstTwo());
            givenAllSuffixesFree();

            UserCodePreview preview = previewUserCodeUseCase.preview(userId, command("APPLE", Set.of(1)));

            assertThat(preview.userCode().suffix()).isEqualTo(2);
        }

        @Test
        @DisplayName("다른 사용자가 예약 중인 번호는 건너뛰고 다음 후보를 잡는다")
        void preview_skipsHeldSuffixes() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE")).willReturn(allAssignedExceptFirstTwo());
            // 1 번은 다른 사용자가 잡고 있고 2 번만 비어 있다
            willAnswer(invocation -> {
                        UserCode candidate = invocation.getArgument(1);
                        return candidate.suffix() == 2 ? Optional.of(hold(candidate)) : Optional.empty();
                    })
                    .given(userCodeHoldSaver)
                    .reserve(eq(userId), any(UserCode.class));

            UserCodePreview preview = previewUserCodeUseCase.preview(userId, command("APPLE", Set.of()));

            assertThat(preview.userCode().suffix()).isEqualTo(2);
        }

        @Test
        @DisplayName("배정은 무작위다 — 같은 조건에서 매번 같은 번호가 나오지 않는다")
        void preview_isRandom() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE")).willReturn(List.of());
            givenAllSuffixesFree();

            Set<Integer> drawn = new HashSet<>();
            for (int attempt = 0; attempt < 20; attempt++) {
                drawn.add(previewUserCodeUseCase
                        .preview(userId, command("APPLE", Set.of()))
                        .userCode()
                        .suffix());
            }

            assertThat(drawn).hasSizeGreaterThan(1);
        }

        @Test
        @DisplayName("잔여 개수는 9999에서 확정된 개수를 뺀 값이다")
        void preview_reportsRemainingCount() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE")).willReturn(List.of(1, 2, 3));
            givenAllSuffixesFree();

            UserCodePreview preview = previewUserCodeUseCase.preview(userId, command("APPLE", Set.of()));

            assertThat(preview.remainingCount()).isEqualTo(UserCode.CAPACITY_PER_PREFIX - 3);
        }

        @Test
        @DisplayName("1~9999 가 모두 확정되어 있으면 PREFIX_EXHAUSTED")
        void preview_throwsWhenPrefixExhausted() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE"))
                    .willReturn(IntStream.rangeClosed(UserCode.MIN_SUFFIX, UserCode.MAX_SUFFIX)
                            .boxed()
                            .toList());

            assertThatThrownBy(() -> previewUserCodeUseCase.preview(userId, command("APPLE", Set.of())))
                    .isInstanceOf(PrefixExhaustedException.class);
            then(userCodeHoldSaver).should(never()).reserve(any(), any());
        }

        @Test
        @DisplayName("남은 번호를 전부 다른 사용자가 예약 중이면 PREFIX_EXHAUSTED")
        void preview_throwsWhenAllCandidatesHeld() {
            givenUserWithoutUserCode();
            given(userCodeLoader.loadAssignedSuffixes("APPLE"))
                    .willReturn(IntStream.rangeClosed(2, UserCode.MAX_SUFFIX)
                            .boxed()
                            .toList());
            given(userCodeHoldSaver.reserve(eq(userId), any(UserCode.class))).willReturn(Optional.empty());

            assertThatThrownBy(() -> previewUserCodeUseCase.preview(userId, command("APPLE", Set.of())))
                    .isInstanceOf(PrefixExhaustedException.class);
        }

        @Test
        @DisplayName("이미 고유번호가 확정된 사용자는 USER_CODE_ALREADY_ASSIGNED")
        void preview_throwsWhenAlreadyAssigned() {
            given(userLoader.loadById(userId))
                    .willReturn(
                            Users.builder().id(userId).userCode("APPLE-0001").build());

            assertThatThrownBy(() -> previewUserCodeUseCase.preview(userId, command("APPLE", Set.of())))
                    .isInstanceOf(UserCodeAlreadyAssignedException.class);
            then(userCodeLoader).should(never()).loadAssignedSuffixes(any());
        }

        @Test
        @DisplayName("prefix 형식이 어긋나면 사용자 조회 전에 INVALID_PREFIX")
        void preview_throwsWhenPrefixInvalid() {
            assertThatThrownBy(() -> previewUserCodeUseCase.preview(userId, command("A1", Set.of())))
                    .isInstanceOf(InvalidPrefixException.class);
            then(userLoader).should(never()).loadById(any());
        }
    }
}
