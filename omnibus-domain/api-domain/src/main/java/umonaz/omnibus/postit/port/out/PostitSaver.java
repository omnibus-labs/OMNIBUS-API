package umonaz.omnibus.postit.port.out;

import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface PostitSaver {

    public Postit execute( final Postit postit );
    
} 
