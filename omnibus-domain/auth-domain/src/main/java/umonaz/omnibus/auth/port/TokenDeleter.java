package umonaz.omnibus.auth.port;

import java.util.UUID;

public interface TokenDeleter {

    void deleteById(final UUID id);
}
