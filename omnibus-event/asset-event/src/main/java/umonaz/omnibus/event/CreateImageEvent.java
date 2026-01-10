package umonaz.omnibus.event;

import lombok.Builder;
import umonaz.omnibus.event.common.Event;
import umonaz.omnibus.file.UploadFile;

@Builder
public record CreateImageEvent( UploadFile image ) implements Event{
} 
