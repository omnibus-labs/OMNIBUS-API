package umonaz.omnibus.knock.projection;

/**
 * 대상 한 명에 대한 노크 가능 여부.
 *
 * <p>두 값이 같은 값인 것은 「추가 노크 1회」가 오버레이 노출 권한과 노크 전송을 한 결제로 묶은 단일 상품이기 때문이다. 결제와 전송이 한 번의 요청으로
 * 끝나므로 「결제했지만 아직 쓰지 않은 권한」이 서버에 남는 시점이 없다. 오버레이를 열 수 있는 조건은 곧 무료 1회가 남아 있는 조건이다.
 *
 * <p>필드를 하나로 합치지 않은 것은 상품이 「오버레이만 해제」로 쪼개질 때 값이 갈라지기 때문이다. 그때 서버만 고치면 된다.
 *
 * @param canKnockFreeToday 오늘 이 사람에게 무료 노크를 보낼 수 있으면 true
 * @param canOpenOverlay 문 중앙 노크 UI 를 열어도 되면 true
 */
public record KnockEligibility(boolean canKnockFreeToday, boolean canOpenOverlay) {

    public static KnockEligibility of(final boolean freeKnockAvailable) {
        return new KnockEligibility(freeKnockAvailable, freeKnockAvailable);
    }
}
