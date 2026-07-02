package io.reference.location.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationSiteTest {

    @Test
    void buildsOrgPath() {
        assertEquals("03:R2:M4", LocationSite.buildOrgPath("03", "R2", "M4"));
    }

    @Test
    void rejectsInvalidLocationNumber() {
        assertThrows(IllegalArgumentException.class, () -> sample(0));
        assertThrows(IllegalArgumentException.class, () -> sample(10000));
    }

    private static LocationSite sample(int locationNbr) {
        return new LocationSite(
                locationNbr,
                SiteType.STORE,
                "Test",
                "01",
                "R1",
                "M1",
                "01:R1:M1",
                "1 Main",
                "City",
                "ST",
                "00000",
                "US",
                0.0,
                0.0,
                "UTC",
                "TA",
                LifecycleStatus.OPEN,
                null,
                null,
                null,
                null,
                "SC",
                1000,
                1L,
                java.time.Instant.now());
    }
}
