package umonaz.omnibus.postit.port.in;

import java.util.UUID;

public interface DeletePostItService {

    public void delete(final UUID postItId, final UUID requesterUserId);
}
