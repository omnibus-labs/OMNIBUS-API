package umonaz.omnibus.usercode.port.in;

import java.util.UUID;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;

public interface PreviewUserCodeService {

    public UserCodePreview preview(final UUID userId, final UserCodePreviewCommand command);
}
