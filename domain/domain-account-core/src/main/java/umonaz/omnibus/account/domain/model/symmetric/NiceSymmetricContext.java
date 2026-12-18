package umonaz.omnibus.account.domain.model.symmetric;

import lombok.Builder;

@Builder
public record NiceSymmetricContext(
        String ticket, int iterators, String requestNo, String accessToken, String niceTransactionId) {

    public static NiceSymmetricContext of(
            String ticket, int iterators, String requestNo, String accessToken, String niceTransactionId) {
        return NiceSymmetricContext.builder()
                .ticket(ticket)
                .iterators(iterators)
                .requestNo(requestNo)
                .accessToken(accessToken)
                .niceTransactionId(niceTransactionId)
                .build();
    }
}
