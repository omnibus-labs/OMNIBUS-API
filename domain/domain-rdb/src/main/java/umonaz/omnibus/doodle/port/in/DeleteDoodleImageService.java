package umonaz.omnibus.doodle.port.in;

import java.util.UUID;

public interface DeleteDoodleImageService {

    void execute(final UUID doorId);
}
