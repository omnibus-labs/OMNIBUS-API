package umonaz.omnibus.client.admob;

/**
 * AdMob 공개키를 받아 오지 못한 경우.
 *
 * <p>「서명이 틀렸다」와는 다르다. 서명이 틀린 것은 판정이 끝난 결과이고, 이 예외는 <b>판정 자체를 할 수 없었다</b>는
 * 뜻이다. 둘을 같은 것으로 다루면 네트워크가 잠깐 끊긴 사이에 들어온 정상 콜백이 「위조」로 기록되고, 그 리워드는
 * 영영 쓸 수 없게 된다.
 *
 * <p>부르는 쪽은 이 예외를 5xx 로 올려 Google 이 다시 보내게 두어야 한다. 4xx 로 답하면 재시도를 받을 수 없다.
 */
public final class AdMobSsvApiException extends RuntimeException {

    public AdMobSsvApiException(final String message) {
        super(message);
    }
}
