package umonaz.omnibus.postit.domain.model.constant;

/**
 * {@code POST /api/postIt/purchase} 로 사는 포스트잇 상품.
 *
 * <p>지금은 「추가 작성 1회」 하나뿐이다. 요청 본문에 종류를 받아 두는 것은 앱이 결제 결과를 상품 종류와 함께 넘기는 구조라서이고,
 * 상품이 늘 때 엔드포인트를 새로 열지 않고 값만 더하기 위해서다. 「문 주인에게만 공개」 권한은 이미 열린
 * {@code POST /api/postIt/owner-only/purchase} 를 그대로 쓴다.
 */
public enum PostItProductType {

    /** 무료 1회를 다 쓴 날, 같은 문에 포스트잇을 한 번 더 남기는 크레딧. */
    EXTRA_ATTACH
}
