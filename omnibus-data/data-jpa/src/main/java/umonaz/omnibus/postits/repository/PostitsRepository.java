package umonaz.omnibus.postits.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.postits.domain.model.entity.Postit;

public interface PostitsRepository extends JpaRepository<Postit, UUID>{}
