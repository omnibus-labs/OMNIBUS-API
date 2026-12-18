package umonaz.omnibus.obituary.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;

@Repository
public interface ObituaryContactRepository extends JpaRepository<ObituaryContact, UUID> {

    @Query(
            value =
                    """
            select obituaryContact
            from ObituaryContact obituaryContact
            left join fetch obituaryContact.targetUser
            where obituaryContact.ownerUser.id = :ownerUserId
            order by obituaryContact.createdAt desc
            """)
    List<ObituaryContact> findAllByOwnerId(@Param("ownerUserId") UUID ownerUserId);

    long countByOwnerUserId(UUID ownerUserId);

    boolean existsByOwnerUserIdAndPhoneNumber(UUID ownerUserId, String phoneNumber);

    boolean existsByOwnerUserIdAndTargetUserId(UUID ownerUserId, UUID targetUserId);
}
