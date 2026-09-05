package umonaz.omnibus.timeline;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.policy.AssetAttachPolicy;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.timeline.exception.TimeLineNotFoundException;
import umonaz.omnibus.timeline.mapper.TimeLineMapper;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.command.TimeLineOrderCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

@Service
@RequiredArgsConstructor
public class TimeLineService {

    private final TimeLineRepository timeLineRepository;
    private final TimeLineMapper timeLineMapper;
    private final AssetLoader assetLoader;

    @Transactional(readOnly = true)
    public List<TimeLine> findTimeLines(final UUID userId) {
        return timeLineRepository.findAllByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<TimeLine> findTimeLinesOrderSorted(final UUID userId) {
        return timeLineRepository.findAllByUserId(userId, Sort.by(Order.asc("order")));
    }

    /**
     * 로그인 사용자가 가진 이야기 단건. 남의 이야기는 없는 것과 같이 다룬다.
     *
     * <p>인자는 저장소 시그니처 그대로 (이야기 id, 사용자 id) 순서다. 두 값이 모두 {@code UUID} 라 뒤집어 넘겨도
     * 컴파일이 되고, 조회는 언제나 빈 값을 돌려준다. 목록(GET /api/timeline)은 사용자 id 하나로 찾아 정상인데
     * 수정(PUT·PATCH /api/timeline/{id})만 TIMELINE-001 로 떨어지던 원인이다. 다른 도메인({@code SecretService})도
     * 같은 순서로 부른다.
     */
    @Transactional(readOnly = true)
    public TimeLine findTimeLine(final UUID userId, final String id) {
        return timeLineRepository
                .findByIdAndUserId(UUID.fromString(id), userId)
                .orElseThrow(TimeLineNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public List<TimeLine> findFavoriteTimeLine(final UUID userId) {
        return timeLineRepository.findByUserIdAndIsFavoriteTrue(userId);
    }

    @Transactional(readOnly = true)
    public boolean existTimeLines(final UUID userId, final Collection<UUID> timeLineIds) {
        return timeLineRepository.countByUserIdAndIdIn(userId, timeLineIds).equals(timeLineIds.size());
    }

    @Transactional(readOnly = true)
    public boolean existFavoriteTimeLines(final UUID userId, final Collection<UUID> favoriteTimeLineIds) {
        return timeLineRepository
                .countByUserIdAndIsFavoriteTrueAndIdIn(userId, favoriteTimeLineIds)
                .equals(favoriteTimeLineIds.size());
    }

    @Transactional
    public TimeLine createTimeLine(final Users user, final TimeLineCommand timeLineRequest) {
        final TimeLine timeLine = timeLineMapper.map(timeLineRequest);
        timeLine.assignUser(user);
        attachImages(timeLine, timeLineRequest.assets(), user.getId());
        return timeLineRepository.save(timeLine);
    }

    @Transactional
    public TimeLine createTimeLine(final Users user, final TimeLine timeLine) {
        timeLine.assignUser(user);
        return timeLineRepository.save(timeLine);
    }

    @Transactional
    public List<TimeLine> updateTimeLines(final UUID userId, final TimeLineOrderCommand timeLineOrderRequest) {
        Map<UUID, TimeLine> timeLines =
                timeLineRepository.findAllByUserIdAndIdIn(userId, timeLineOrderRequest.getUUIDTimeLineIds()).stream()
                        .collect(Collectors.toMap(TimeLine::getId, Function.identity()));

        List<TimeLine> sortedTimeLines = timeLineOrderRequest.orderedTimeLineIds().stream()
                .map(id -> timeLines.get(UUID.fromString(id)))
                .toList();

        List<Long> orders =
                sortedTimeLines.stream().map(TimeLine::getOrder).sorted().toList();

        IntStream.range(0, orders.size()).forEach((index) -> {
            TimeLine timeLine = sortedTimeLines.get(index);
            timeLineMapper.orderPutMap(timeLine, orders.get(index), timeLineOrderRequest.getDate());
        });

        return sortedTimeLines;
    }

    @Transactional
    public TimeLine updateTimeLine(final UUID userId, final String id, final TimeLineCommand timeLineRequest) {
        TimeLine timeLine = findTimeLine(userId, id);
        timeLineMapper.putMap(timeLine, timeLineRequest);
        attachImages(timeLine, timeLineRequest.assets(), userId);
        return timeLine;
    }

    @Transactional
    public TimeLine patchTimeLine(final UUID userId, final String id, final TimeLineCommand timeLineRequest) {
        TimeLine timeLine = findTimeLine(userId, id);
        timeLineMapper.patchMap(timeLine, timeLineRequest);
        attachImages(timeLine, timeLineRequest.assets(), userId);
        return timeLine;
    }

    /**
     * 요청에 실린 목록을 이 이야기에 붙는 이미지의 전부로 삼는다.
     *
     * <p>앞서 이 일은 {@code TimeLineMapper} 의 {@code @AfterMapping} 훅이 했다. 그 자리에는 요청한 사용자가 없어 소유자를 볼 수 없었고,
     * 자산 id 만 알면 남이 올린 사진이 그대로 이야기에 붙었다. 붙은 사진은 이야기 조회 응답으로 그대로 내려간다. 같은 검사가 비밀 저장
     * ({@code SecretService})과 프로필 이미지 교체({@code EditMyProfileUseCase})에는 이미 있었다.
     *
     * <p>빈 목록은 「안 보냈다」가 아니라 「이 목록을 비운다」는 지시다. {@code null} 인지만 보는 것은 비밀 쪽과 같은 규칙이다.
     */
    private void attachImages(final TimeLine timeLine, final Set<String> assetIds, final UUID userId) {
        if (Objects.isNull(assetIds)) {
            return;
        }
        timeLine.attachAssets(loadOwnedImages(assetIds, userId));
    }

    /** 빈 목록이면 조회하지 않는다. 아이디가 하나도 없는 {@code in ()} 질의는 DB 에 따라 문법 오류가 된다. */
    private List<Asset> loadOwnedImages(final Set<String> assetIds, final UUID userId) {
        if (assetIds.isEmpty()) {
            return List.of();
        }

        return AssetAttachPolicy.validateOwnedImages(
                assetLoader.loadByIds(assetIds.stream().map(UUID::fromString).toList()), userId);
    }

    @Transactional
    public void deleteTimeLine(final UUID userId, final String id) {
        timeLineRepository.deleteByIdAndUserId(UUID.fromString(id), userId);
    }
}
