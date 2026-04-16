package umonaz.omnibus.postit.port.in;

import java.util.UUID;

import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface EditPostitService {

    public Postit patch( final UUID postitId, final PostitCommand postitCommand );

    public Postit archive( final UUID postitId ,final UUID userId );
} 
