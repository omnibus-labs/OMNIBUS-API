package umonaz.omnibus.doodles.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.doodles.rdb.Doodles;

public interface DoodlesRepository extends JpaRepository<Doodles, UUID>{}
