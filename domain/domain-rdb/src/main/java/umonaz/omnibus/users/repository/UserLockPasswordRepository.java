package umonaz.omnibus.users.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;

public interface UserLockPasswordRepository extends JpaRepository<UserLockPassword, UUID> {

    boolean existsByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select lockPassword from UserLockPassword lockPassword where lockPassword.user.id = :userId")
    Optional<UserLockPassword> findForUpdateByUserId(@Param("userId") UUID userId);
}
