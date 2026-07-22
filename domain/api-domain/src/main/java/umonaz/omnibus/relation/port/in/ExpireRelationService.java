package umonaz.omnibus.relation.port.in;

public interface ExpireRelationService {

    /**
     * 보관 기간이 지난 대기중(pending) 친구 요청을 만료(expired) 처리한다.
     *
     * @return 만료 처리된 요청 수
     */
    public int expireOverdueRequests();
}
