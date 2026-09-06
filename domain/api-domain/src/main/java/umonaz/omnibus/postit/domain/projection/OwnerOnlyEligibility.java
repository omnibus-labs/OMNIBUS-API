package umonaz.omnibus.postit.domain.projection;

/**
 * 특정 문 하나에 대한 「문 주인에게만 공개」 작성 가능 여부. 앱이 작성·공개 범위 변경 전에 물어본다.
 *
 * <p>세 값을 함께 내려주는 것은 앱이 <b>무엇을 보여 줄지</b>와 <b>지금 저장해도 되는지</b>가 다른 질문이기
 * 때문이다. {@link #canWriteOwnerOnly} 하나면 「왜 되는지」를 앱이 알 수 없어, 인연인 사람에게도 구매
 * 다이얼로그를 띄우거나 반대로 크레딧이 있는데 「인연이 아니라 안 된다」고 안내하게 된다.
 *
 * <p>판정은 서버가 한다. 앱이 {@code entitled || inyeon} 을 직접 계산하지 않도록
 * {@link #canWriteOwnerOnly} 를 함께 내려준다. 프리미엄 사용자처럼 두 값이 모두 false 인데도 통과하는
 * 경우가 있어, 앱이 계산하면 서버 판정과 어긋난다.
 *
 * @param canWriteOwnerOnly 지금 「문 주인에게만 공개」로 저장하면 통과하면 true. 앱은 이 값만 보고 저장 여부를 정한다
 * @param inyeon 이 문 주인과 인연(양방향 수락 완료)이면 true. 인연은 무료다
 * @param entitled 남은 유료 권한이 있으면 true. 인연이 아닐 때 구매 다이얼로그를 띄울지 가르는 값이다
 * @param remainingCredits 남은 유료 권한 횟수. 1회 소비형이라 저장 1회마다 하나씩 줄어든다
 */
public record OwnerOnlyEligibility(boolean canWriteOwnerOnly, boolean inyeon, boolean entitled, int remainingCredits) {

    public static OwnerOnlyEligibility of(final boolean inyeon, final boolean entitled, final int remainingCredits) {
        return new OwnerOnlyEligibility(inyeon || entitled, inyeon, entitled, remainingCredits);
    }
}
