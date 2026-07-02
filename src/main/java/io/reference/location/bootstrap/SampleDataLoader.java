package io.reference.location.bootstrap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.location.batch.CacheWarmJob;
import io.reference.location.domain.LifecycleStatus;
import io.reference.location.domain.LocationSite;
import io.reference.location.domain.SiteType;
import io.reference.location.mdm.LocationMdmService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Configuration
public class SampleDataLoader {

    @Bean
    CommandLineRunner seedLocations(LocationMdmService mdmService, ObjectMapper objectMapper, CacheWarmJob warmJob) {
        return args -> {
            if (!mdmService.findAll().isEmpty()) {
                return;
            }
            List<Map<String, Object>> rows = objectMapper.readValue(
                    new ClassPathResource("data/locations.json").getInputStream(),
                    new TypeReference<>() {});
            for (Map<String, Object> row : rows) {
                mdmService.save(toSite(row));
            }
            warmJob.warmAll();
        };
    }

    private static LocationSite toSite(Map<String, Object> row) {
        String bd = (String) row.get("baseDivisionCode");
        String region = (String) row.get("regionCode");
        String market = (String) row.get("marketCode");
        return new LocationSite(
                ((Number) row.get("locationNbr")).intValue(),
                SiteType.valueOf((String) row.get("siteType")),
                (String) row.get("name"),
                bd,
                region,
                market,
                LocationSite.buildOrgPath(bd, region, market),
                (String) row.get("addressLine1"),
                (String) row.get("city"),
                (String) row.get("state"),
                (String) row.get("postalCode"),
                (String) row.getOrDefault("country", "US"),
                row.get("latitude") == null ? null : ((Number) row.get("latitude")).doubleValue(),
                row.get("longitude") == null ? null : ((Number) row.get("longitude")).doubleValue(),
                (String) row.get("timezone"),
                (String) row.get("tradeAreaId"),
                LifecycleStatus.valueOf((String) row.get("lifecycleStatus")),
                row.get("openDate") == null ? null : LocalDate.parse((String) row.get("openDate")),
                null,
                null,
                null,
                (String) row.get("format"),
                row.get("squareFootage") == null ? null : ((Number) row.get("squareFootage")).intValue(),
                1L,
                Instant.parse((String) row.get("lastUpdated")));
    }
}
