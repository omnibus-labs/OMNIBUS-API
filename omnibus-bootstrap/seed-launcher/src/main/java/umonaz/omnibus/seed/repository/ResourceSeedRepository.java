package umonaz.omnibus.seed.repository;

public interface ResourceSeedRepository<S> {

    public boolean saveAll( Iterable<S> entities ); 
    
}
