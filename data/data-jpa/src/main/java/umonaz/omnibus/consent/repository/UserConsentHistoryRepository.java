package umonaz.omnibus.consent.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;

public interface UserConsentHistoryRepository extends JpaRepository<UserConsentHistory, UUID> {

    List<UserConsentHistory> findAllByUserIdOrderByConsentedAtDesc(final UUID userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM UserConsentHistory h WHERE h.userId = :userId")
    void deleteAllByUserId(final UUID userId);
}
