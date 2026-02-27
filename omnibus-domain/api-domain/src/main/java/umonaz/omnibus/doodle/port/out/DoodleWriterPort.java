package umonaz.omnibus.doodle.port.out;

import java.util.Collection;
import java.util.UUID;

import umonaz.omnibus.doodle.domain.model.entity.Doodles;

public sealed interface DoodleWriterPort permits DoodleWriterPort.Saver, DoodleWriterPort.Deleter {

    non-sealed interface Saver extends DoodleWriterPort {
        public Doodles execute(Doodles doodles);
    }

    non-sealed interface Deleter extends DoodleWriterPort{
        public boolean execute( final UUID doodleId );
        public boolean execute( final Collection<UUID> doodleIds );
    }

} 
