package umonaz.omnibus.usercode.domain.command;

import java.util.Set;
import java.util.UUID;
import lombok.Builder;

/**
 * 미리보기 요청.
 *
 * @param prefix 영문 2~10자. 대문자 정규화는 도메인이 담당한다.
 * @param excludeSuffixes 이번 배정에서 제외할 suffix. "다시 생성하기" 시 현재 화면 번호를 담는다.
 * @param previousHoldId 직전 hold. 있으면 새 hold 를 발급하기 전에 해제한다. 없으면 {@code null}.
 */
@Builder
public record UserCodePreviewCommand(String prefix, Set<Integer> excludeSuffixes, UUID previousHoldId) {}
