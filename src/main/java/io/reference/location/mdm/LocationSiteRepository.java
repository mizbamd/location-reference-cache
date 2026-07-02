package io.reference.location.mdm;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LocationSiteRepository extends JpaRepository<LocationSiteEntity, Integer> {

    @Query("""
            select e from LocationSiteEntity e
            where e.baseDivisionCode = :bd and e.regionCode = :region and e.marketCode = :market
            """)
    List<LocationSiteEntity> findByMarket(
            @Param("bd") String baseDivision,
            @Param("region") String region,
            @Param("market") String market);

    List<LocationSiteEntity> findByBaseDivisionCodeAndRegionCode(String baseDivision, String region);

    List<LocationSiteEntity> findByBaseDivisionCode(String baseDivision);
}
