package umonaz.omnibus.postit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface PostitRepository extends JpaRepository<Postit, UUID>{

    public List<Postit> findByAuthorUser_Id( final UUID userId );
}
