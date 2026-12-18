package umonaz.omnibus.ad.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.ad.domain.model.entity.AdImage;

public interface AdImageRepository extends JpaRepository<AdImage, UUID> {

    @Query(
            value =
                    """
            select adImage
            from AdImage adImage
            join fetch adImage.image
            left join fetch adImage.campaign
            where adImage.active = true
            """)
    List<AdImage> findAllActive();
}
