package umonaz.omnibus.doodle.service;

import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.file.UploadFile;

public interface DoodleService {

    Asset saveDoodleImage(final UUID doorId, final UUID uploaderId, final UploadFile image);

    Asset saveMyDoodleImage(final String userId, final UploadFile image);

    void deleteMyDoodleImage(final String userId);
}
