package umonaz.omnibus.doodle.port.out;

import umonaz.omnibus.doodle.domain.model.entity.Doodles;

public interface DoodleSaver {

    public Doodles execute(Doodles doodles);
} 
