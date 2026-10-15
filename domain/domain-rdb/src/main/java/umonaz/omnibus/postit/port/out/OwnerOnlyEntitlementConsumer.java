package umonaz.omnibus.postit.port.out;

import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 「문 주인에게만 공개」 유료 권한을 <b>확인하고 한 번 쓰는</b> 포트.
 *
 * <p>확인과 차감을 한 호출로 묶는다. 나눠 두면 「있는지 보고 → 저장하고 → 뺀다」 사이에 다른 요청이
 * 같은 권한을 가져가, 한 번 산 권한으로 두 번 저장된다. 호출자가 순서를 지켜야 성립하는 규칙을 만들지 않는다.
 *
 * <p>1회 소비형(A안)이라 저장 1회에 한 번 줄어든다. 기간·영구형으로 상품이 바뀌면 구현체만 「차감 없이
 * 만료만 본다」로 갈아 끼우면 되고, 부르는 쪽({@code OwnerOnlyVisibilityValidator})은 그대로다.
 */
public interface OwnerOnlyEntitlementConsumer {

    /**
     * 유료 권한 1회분을 쓴다.
     *
     * @return 권한을 써서 통과시켰으면 true, 쓸 권한이 없으면 false
     */
    boolean consumeOwnerOnlyVisibilityEntitlement(Users user);
}
