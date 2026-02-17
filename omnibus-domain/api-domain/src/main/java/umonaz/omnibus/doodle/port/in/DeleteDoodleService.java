package umonaz.omnibus.doodle.port.in;

import java.util.List;
import umonaz.omnibus.doodle.domain.command.DeleteDoodleCommand;

public interface DeleteDoodleService {

    public boolean delete( final List<DeleteDoodleCommand> deleteDoodleCommand );
    
} 
