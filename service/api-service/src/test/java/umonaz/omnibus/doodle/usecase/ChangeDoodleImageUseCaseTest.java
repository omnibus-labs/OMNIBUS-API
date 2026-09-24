package umonaz.omnibus.doodle.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;
import umonaz.omnibus.doodle.exception.DoodleBlockedException;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.file.UploadFile;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChangeDoodleImageUseCase — 문의 낙서 PNG 교체·삭제")
class ChangeDoodleImageUseCaseTest {

    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    @Mock
    private DoorLoader doorLoader;

    @Mock
    private AssetService assetService;

    @Mock
    private ReleaseAssetService releaseAssetService;

    @Mock
    private UserBlockRepository userBlockRepository;

    @Mock
    private DoorActivityNotifier doorActivityNotifier;

    @Mock
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @InjectMocks
    private ChangeDoodleImageUseCase changeDoodleImageUseCase;

    private final UUID doorId = UUID.randomUUID();

    private final UUID uploaderId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(changeDoodleImageUseCase, "assetFullUrl", "http://localhost:8808/api/asset/");
    }

    private static Asset assetOf(final UUID ownerId) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(ownerId)
                .contentType("image/png")
                .fileName(UUID.randomUUID() + ".png")
                .build();
    }

    private Door doorWith(final Asset doodleImage) {
        final Door door = Door.builder().id(doorId).doodleImage(doodleImage).build();
        given(doorLoader.loadById(doorId)).willReturn(door);
        return door;
    }

    private static UploadFile pngOf(final byte[] header) {
        final byte[] bytes = new byte[Math.max(header.length, 64)];
        System.arraycopy(header, 0, bytes, 0, header.length);
        return new UploadFile() {
            @Override
            public byte[] getBytes() {
                return bytes;
            }

            @Override
            public String originalFilename() {
                return "doodle.png";
            }

            @Override
            public String contentType() {
                return "image/png";
            }

            @Override
            public long getSize() {
                return bytes.length;
            }

            @Override
            public InputStream getInputStream() {
                return new ByteArrayInputStream(bytes);
            }

            @Override
            public String uuidFileName() {
                return "uuid-doodle.png";
            }

            @Override
            public String encryptFileName() {
                return "encrypted";
            }
        };
    }

    private DoodleImageCommand commandWith(final UploadFile image) {
        return DoodleImageCommand.builder()
                .doorId(doorId)
                .uploaderId(uploaderId)
                .image(image)
                .build();
    }

    @Test
    @DisplayName("낙서가 없던 문에 저장하면 새 자산을 붙이고 회수할 것은 없다")
    void 첫_저장은_회수하지_않는다() {
        Door door = doorWith(null);
        Asset uploaded = assetOf(uploaderId);
        given(assetService.createAsset(any(AssetCommand.class))).willReturn(uploaded);

        Asset result = changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

        assertThat(result).isEqualTo(uploaded);
        assertThat(door.getDoodleImage()).isEqualTo(uploaded);
        then(releaseAssetService).should(never()).execute(any(), any());
    }

    /**
     * 피드 낙서는 올린 사람과 이전 낙서를 올린 사람이 다르다. 「지금 요청한 사람」을 회수 주인으로 넘기면 {@code isUploadedBy} 가 false 라
     * 남이 올린 이전 낙서 파일이 영영 스토리지에 남는다.
     */
    @Test
    @DisplayName("교체하면 이전 자산을 그 자산의 업로더 앞으로 회수에 넘긴다")
    void 교체하면_이전_자산을_회수에_넘긴다() {
        UUID previousUploaderId = UUID.randomUUID();
        Asset previous = assetOf(previousUploaderId);
        Door door = doorWith(previous);
        Asset uploaded = assetOf(uploaderId);
        given(assetService.createAsset(any(AssetCommand.class))).willReturn(uploaded);

        changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

        assertThat(door.getDoodleImage()).isEqualTo(uploaded);
        then(releaseAssetService).should().execute(previous, previousUploaderId);
    }

    /** 거절할 요청이 스토리지에 파일을 하나 남긴 뒤여서는 안 된다. */
    @Test
    @DisplayName("PNG 가 아니면 문을 읽지도, 자산을 만들지도 않고 거절한다")
    void png_가_아니면_저장_전에_거절한다() {
        assertThatThrownBy(() -> changeDoodleImageUseCase.execute(
                        commandWith(pngOf(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}))))
                .isInstanceOf(DoodleInvalidImageException.class);

        then(doorLoader).should(never()).loadById(any());
        then(assetService).should(never()).createAsset(any());
    }

    @Test
    @DisplayName("삭제하면 낙서를 비우고 붙어 있던 자산을 회수에 넘긴다")
    void 삭제하면_자산을_회수에_넘긴다() {
        Asset previous = assetOf(uploaderId);
        Door door = doorWith(previous);

        changeDoodleImageUseCase.execute(doorId);

        assertThat(door.getDoodleImage()).isNull();
        then(releaseAssetService).should().execute(previous, uploaderId);
    }

    /** 두 번 눌러도 결과가 같아야 앱이 삭제 버튼을 언제 열어 둘지 따로 계산하지 않는다. */
    @Test
    @DisplayName("낙서가 없는 문을 삭제해도 오류 없이 넘어간다")
    void 낙서가_없어도_삭제는_성공한다() {
        Door door = doorWith(null);

        changeDoodleImageUseCase.execute(doorId);

        assertThat(door.getDoodleImage()).isNull();
        then(releaseAssetService).should(never()).execute(any(), any());
    }

    /**
     * 낙서를 그릴 자격.
     *
     * <p>{@code POST /api/doodles/{doorId}} 는 {@code doorId} 를 경로에서 그대로 받는다. 검사가 없으면
     * 로그인한 아무나 남의 문 낙서를 덮어쓸 수 있고, 특히 자신을 차단한 사용자의 문에도 계속 그릴 수
     * 있어 차단이 막으려던 접촉이 낙서 경로로만 살아남는다.
     */
    @Nested
    @DisplayName("차단 검사")
    class 차단_검사 {

        private final UUID ownerId = UUID.randomUUID();

        private Door doorOwnedBy(final UUID userId) {
            final Door door = Door.builder().id(doorId).build();
            door.setUser(Users.builder().id(userId).build());
            given(doorLoader.loadById(doorId)).willReturn(door);
            return door;
        }

        @Test
        @DisplayName("문 주인이 나를 차단했으면 거절한다")
        void 주인이_나를_차단하면_거절한다() {
            doorOwnedBy(ownerId);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(ownerId, uploaderId))
                    .willReturn(true);

            assertThatThrownBy(() -> changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER))))
                    .isInstanceOf(DoodleBlockedException.class);
        }

        @Test
        @DisplayName("내가 문 주인을 차단했어도 거절한다 — 차단은 양방향으로 막는다")
        void 내가_주인을_차단해도_거절한다() {
            doorOwnedBy(ownerId);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(ownerId, uploaderId))
                    .willReturn(false);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(uploaderId, ownerId))
                    .willReturn(true);

            assertThatThrownBy(() -> changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER))))
                    .isInstanceOf(DoodleBlockedException.class);
        }

        /** 거절이 자산 생성보다 앞서야 주인 없는 파일이 스토리지에 남지 않는다. */
        @Test
        @DisplayName("차단으로 거절되면 자산을 만들지 않는다")
        void 거절되면_자산을_만들지_않는다() {
            doorOwnedBy(ownerId);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(ownerId, uploaderId))
                    .willReturn(true);

            assertThatThrownBy(() -> changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER))))
                    .isInstanceOf(DoodleBlockedException.class);

            then(assetService).should(never()).createAsset(any());
            then(releaseAssetService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("차단 관계가 없으면 남의 문에도 그릴 수 있다 — 피드 낙서는 정상 동작이다")
        void 차단이_없으면_남의_문에도_그린다() {
            Door door = doorOwnedBy(ownerId);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(any(), any()))
                    .willReturn(false);
            Asset uploaded = assetOf(uploaderId);
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(uploaded);

            changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

            assertThat(door.getDoodleImage()).isEqualTo(uploaded);
        }

        /** 자기 차단은 만들어질 수 없으므로 조회해 봐야 늘 false 다. MY DOOR 경로에 쿼리를 늘리지 않는다. */
        @Test
        @DisplayName("자기 문에 그릴 때는 차단을 조회하지 않는다")
        void 자기_문은_차단을_조회하지_않는다() {
            doorOwnedBy(uploaderId);
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(assetOf(uploaderId));

            changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

            then(userBlockRepository).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("주인이 없는 문은 통과시킨다 — 온보딩 미완료 사용자의 MY DOOR 가 막히면 안 된다")
        void 주인이_없으면_통과시킨다() {
            doorWith(null);
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(assetOf(uploaderId));

            changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

            then(userBlockRepository).shouldHaveNoInteractions();
        }
    }

    /**
     * 피드 낙서만 광고 리워드를 쓴다. 유료·무료를 가르는 것은 요청이 아니라 「올린 사람이 문 주인인가」다 —
     * 요청에 실어 받으면 앱이 false 로 보내 무료로 만들 수 있다.
     */
    @Nested
    @DisplayName("광고 리워드")
    class 광고_리워드 {

        private final UUID ownerId = UUID.randomUUID();

        private Door doorOwnedBy(final UUID userId) {
            final Door door = Door.builder().id(doorId).build();
            door.setUser(Users.builder().id(userId).build());
            given(doorLoader.loadById(doorId)).willReturn(door);
            return door;
        }

        @Test
        @DisplayName("남의 문에 그리면 그 문 주인 몫의 리워드를 쓴다")
        void 피드_낙서는_문_주인_몫의_리워드를_쓴다() {
            doorOwnedBy(ownerId);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(any(), any()))
                    .willReturn(false);
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(assetOf(uploaderId));

            changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

            then(rewardedAdVerificationGuard)
                    .should()
                    .validateAndConsume(eq(uploaderId), eq(RewardPurchaseType.DOODLE), eq(ownerId), any());
        }

        @Test
        @DisplayName("내 문에 그리면 리워드를 묻지 않는다 — MY DOOR 낙서는 무료다")
        void 내_문은_무료다() {
            doorOwnedBy(uploaderId);
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(assetOf(uploaderId));

            changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

            then(rewardedAdVerificationGuard).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("주인이 없는 문도 무료다 — 리워드를 묶을 대상이 없어 앱이 custom_data 를 채울 수 없다")
        void 주인이_없으면_무료다() {
            doorWith(null);
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(assetOf(uploaderId));

            changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

            then(rewardedAdVerificationGuard).shouldHaveNoInteractions();
        }

        /** 거절이 자산 생성보다 앞서야 주인 없는 파일이 스토리지에 남지 않는다. */
        @Test
        @DisplayName("리워드가 없으면 자산을 만들지 않는다")
        void 리워드가_없으면_자산을_만들지_않는다() {
            doorOwnedBy(ownerId);
            given(userBlockRepository.existsByBlockerIdAndBlockedId(any(), any()))
                    .willReturn(false);
            willThrow(new RewardTransactionNotFoundException())
                    .given(rewardedAdVerificationGuard)
                    .validateAndConsume(eq(uploaderId), eq(RewardPurchaseType.DOODLE), eq(ownerId), any());

            assertThatThrownBy(() -> changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER))))
                    .isInstanceOf(RewardTransactionNotFoundException.class);

            then(assetService).should(never()).createAsset(any());
            then(releaseAssetService).shouldHaveNoInteractions();
        }
    }
}
