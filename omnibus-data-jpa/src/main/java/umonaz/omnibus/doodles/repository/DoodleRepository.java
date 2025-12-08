package umonaz.omnibus.doodles.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.doodle.domain.model.entity.Doodles;

public interface DoodleRepository extends JpaRepository<Doodles, UUID>{}
