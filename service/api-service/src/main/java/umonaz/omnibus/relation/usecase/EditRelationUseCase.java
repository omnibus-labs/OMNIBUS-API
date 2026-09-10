package umonaz.omnibus.relation.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.exception.RelationErrorCode;
import umonaz.omnibus.relation.exception.RelationInvalidRequestException;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.port.in.EditRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class EditRelationUseCase implements EditRelationService {

    private final RelationWriterPort.Saver relationSaver;

    private final RelationLoader relationLoader;
    private final UserLoader userLoader;

    private final RelationMapper relationMapper;

    private final RelationRequestPolicy relationRequestPolicy;

    private final RegisterRelationValidator registerRelationValidator;

    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public Relation patch(UUID relationId, UUID userId, RelationPatchCommand relationPatchCommand) {
        Relation relation = relationLoader.loadByIdAndRelationUserId(relationId, userId);

        // 보관 기간이 지난 요청은 수락/거절할 수 없다. (발신자 목록에서 이미 사라진 요청이므로)
        if (relationPatchCommand.status() != null && isExpired(relation)) {
            throw new RelationInvalidRequestException(
                    RelationErrorCode.RELATION_INVALID_REQUEST, "보관 기간이 지나 만료된 요청입니다.");
        }

        // 친구 요청 수락 시, 양방향으로 친구 관계가 생성되어야 함. (ex. A가 B에게 친구 요청을 보냈고, B가 수락하면 A와 B는 서로 친구 관계가 되어야 함.)
        // 이미 Relation이 ACCEPTED 상태가 아닌 경우에만 역방향 친구 관계를 생성해야함
        // 관계명만 수정하는 요청은 status가 null이므로 역방향 생성 없이 매핑만 수행함
        if (Status.ACCEPTED.equals(relationPatchCommand.status()) && !Status.ACCEPTED.equals(relation.getStatus())) {
            accept(relation, userId, relation.getRelationName());
        }

        relationMapper.patchMap(relation, relationPatchCommand);

        return relationSaver.execute(relation);
    }

    /**
     * 보낸 친구 요청을 요청자(발신자) 본인의 '보낸 요청 목록'에서만 숨김 처리한다.
     * 요청 자체는 취소되지 않으며, 상대방의 받은 요청 목록/알림에는 영향이 없다.
     *
     * <p>수락된 요청도 목록에 남으므로 함께 숨길 수 있다. 숨겨도 인연은 그대로 유지되며,
     * 인연을 끊으려면 DELETE /api/relation/{id} 를 사용해야 한다.
     * 목록에 노출되지 않는 거절/만료된 요청은 숨길 대상이 아니다.
     */
    @Override
    @Transactional
    public Relation dismissSent(UUID relationId, UUID userId) {
        Relation relation = relationLoader.loadByIdAndUserId(relationId, userId);

        if (!Status.PENDING.equals(relation.getStatus()) && !Status.ACCEPTED.equals(relation.getStatus())) {
            throw new RelationInvalidRequestException(
                    RelationErrorCode.RELATION_INVALID_REQUEST, "대기중(pending)이거나 수락된(accepted) 보낸 요청만 숨길 수 있습니다.");
        }

        relation.dismiss();

        return relationSaver.execute(relation);
    }

    /**
     * 받은 인연 요청을 확인(읽음) 처리한다. 요청의 상태(pending)는 그대로 두고 확인 시각만 남기므로
     * 수락/거절과는 독립이며, 이미 확인한 요청에 다시 호출해도 시각을 덮어쓰지 않고 성공한다.
     *
     * <p>수신자 본인이 아니면 조회 단계에서 걸러진다. 수락/거절/만료로 목록에서 이미 사라진 요청은
     * 확인할 대상이 아니므로 거절한다.
     */
    @Override
    @Transactional
    public Relation markReceivedAsRead(UUID relationId, UUID userId) {
        Relation relation = relationLoader.loadByIdAndRelationUserId(relationId, userId);

        if (!Status.PENDING.equals(relation.getStatus()) || isExpired(relation)) {
            throw new RelationInvalidRequestException(
                    RelationErrorCode.RELATION_INVALID_REQUEST, "대기중(pending)인 받은 요청만 확인 처리할 수 있습니다.");
        }

        relation.markRead();

        return relationSaver.execute(relation);
    }

    private boolean isExpired(final Relation relation) {
        return Status.EXPIRED.equals(relation.getStatus())
                || (Status.PENDING.equals(relation.getStatus())
                        && relationRequestPolicy.isExpired(relation.getCreatedAt()));
    }

    private void accept(Relation relation, UUID userId, String relationName) {

        final UUID relationUserId = relation.getUser().getId();

        // 유저 조회
        Map<UUID, Users> loadUsers = userLoader.loadByIds(List.of(relationUserId, userId)).stream()
                .collect(Collectors.toMap(Users::getId, Function.identity()));

        // 역방향 친구 관계 생성
        /**
         * 요청을 받을 때 기준은( '나' 가 relation 즉 target )이므로
         * 역방향 친구 관계를 생성할 때 기준은( '나'는 owner, '상대방' 이 relation 즉 target )이 된다.
         */
        Users ownerUser = loadUsers.get(userId);

        Users relationUser = loadUsers.get(relationUserId);

        // 인연 인원 제한은 관계가 늘어나는 쪽에만 적용한다. 요청자는 신청 시점에 이미 검증했으므로 여기서는 수락자만 검증한다.
        // 동시에 들어온 수락 요청까지는 막지 못한다. (정원 경계에서 동시 수락 시 1건 초과 가능)
        registerRelationValidator.validateMaxLimitNotExceeded(ownerUser);

        // 역방향 행은 수락자가 보낸 적 없는 요청이므로, 수락자의 '보낸 요청 목록'에서는 처음부터 숨긴다.
        // 인연 목록과 정원 계산은 dismissed 를 보지 않으므로 영향이 없다.
        Relation reverseRelation = Relation.builder()
                .relationName(relationName)
                .status(Status.ACCEPTED)
                .dismissed(true)
                .build();

        ownerUser.setRelationShip(relationUser, reverseRelation);

        relationSaver.execute(reverseRelation);

        // 요청을 보낸 사람에게 「수락되었다」를 알린다. 보낼지는 커밋 뒤 그 사람의 inyeonAcceptance 설정이 가른다.
        eventPublisher.publish(
                new PushRequestedEvent(PushCategory.INYEON_ACCEPTANCE, relationUserId, userId, relation.getId(), null));
    }
}
