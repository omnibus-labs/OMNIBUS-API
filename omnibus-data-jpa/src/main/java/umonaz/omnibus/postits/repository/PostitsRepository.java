package umonaz.omnibus.postits.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.postits.rdb.entity.Postits;

public interface PostitsRepository extends JpaRepository<Postits, UUID>{}
