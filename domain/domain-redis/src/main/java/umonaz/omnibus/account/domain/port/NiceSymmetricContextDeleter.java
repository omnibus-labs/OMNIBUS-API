package umonaz.omnibus.account.domain.port;

public interface NiceSymmetricContextDeleter {

    public void deleteById(final String transactionId);
}
