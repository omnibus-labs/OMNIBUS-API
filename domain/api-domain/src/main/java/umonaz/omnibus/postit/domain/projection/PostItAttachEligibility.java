package umonaz.omnibus.postit.domain.projection;

/**
 * 특정 문 하나에 지금 포스트잇을 남길 수 있는지. 앱이 저장 전에 한도 초과 다이얼로그를 띄울지 정할 때 쓴다.
 *
 * <p>판정은 서버가 내린다. 앱이 {@code inyeon || freeRemainingToday > 0 || paidCreditsRemaining > 0} 을 직접 계산하지 않도록
 * {@link #canAttach} 를 함께 내려준다. 한도 검증을 꺼 둔 환경처럼 세 값과 무관하게 통과하는 경우가 있어, 앱이 계산하면 서버 판정과
 * 어긋난다. 나머지 값은 「왜 되는지·얼마나 남았는지」를 그리는 근거다.
 *
 * @param canAttach 지금 저장하면 한도에 막히지 않으면 true. 앱은 이 값만 보고 다이얼로그 여부를 정한다
 * @param inyeon 이 문 주인과 인연이면 true. 인연은 한도가 없고 무료·크레딧을 쓰지 않는다
 * @param freeRemainingToday 오늘(KST) 이 문에 남은 무료 횟수. 0 또는 1
 * @param paidCreditsRemaining 이 문에 쓸 수 있는 남은 유료 크레딧 수
 */
public record PostItAttachEligibility(
        boolean canAttach, boolean inyeon, int freeRemainingToday, int paidCreditsRemaining) {

    public static PostItAttachEligibility of(
            final boolean inyeon, final boolean freeAvailableToday, final int paidCreditsRemaining) {
        return new PostItAttachEligibility(
                inyeon || freeAvailableToday || paidCreditsRemaining > 0,
                inyeon,
                freeAvailableToday ? 1 : 0,
                paidCreditsRemaining);
    }

    /** 한도 검증이 꺼져 있을 때. 남은 횟수는 그대로 알리되 판정은 항상 통과다. */
    public static PostItAttachEligibility unrestricted(
            final boolean inyeon, final boolean freeAvailableToday, final int paidCreditsRemaining) {
        return new PostItAttachEligibility(true, inyeon, freeAvailableToday ? 1 : 0, paidCreditsRemaining);
    }
}
