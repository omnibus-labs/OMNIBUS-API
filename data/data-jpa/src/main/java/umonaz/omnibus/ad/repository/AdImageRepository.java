package umonaz.omnibus.ad.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.ad.domain.model.entity.AdImage;

public interface AdImageRepository extends JpaRepository<AdImage, UUID> {

    /**
     * 내려지지 않은 전단지 이미지 전체.
     *
     * <p>카탈로그는 몇 종 수준이라 전체를 읽어 메모리에서 뽑는다. 캠페인 게재 기간 판정을 쿼리에 넣지 않는 것은
     * 배치 한 회차의 기준 시각을 하나로 고정하기 위해서다.
     */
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
