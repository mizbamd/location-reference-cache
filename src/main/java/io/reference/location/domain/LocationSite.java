package io.reference.location.domain;

import java.time.Instant;
import java.time.LocalDate;

public record LocationSite(
        int locationNbr,
        SiteType siteType,
        String name,
        String baseDivisionCode,
        String regionCode,
        String marketCode,
        String orgPath,
        String addressLine1,
        String city,
        String state,
        String postalCode,
        String country,
        Double latitude,
        Double longitude,
        String timezone,
        String tradeAreaId,
        LifecycleStatus lifecycleStatus,
        LocalDate openDate,
        LocalDate closeDate,
        LocalDate remodelStart,
        LocalDate remodelEnd,
        String format,
        Integer squareFootage,
        long version,
        Instant lastUpdated) {

    public LocationSite {
        if (locationNbr < 1 || locationNbr > 9999) {
            throw new IllegalArgumentException("locationNbr must be 1..9999");
        }
        if (!baseDivisionCode.matches("0[1-4]")) {
            throw new IllegalArgumentException("baseDivisionCode must be 01..04");
        }
        if (!regionCode.matches("R[1-3]")) {
            throw new IllegalArgumentException("regionCode must be R1..R3");
        }
        if (!marketCode.matches("M[1-6]")) {
            throw new IllegalArgumentException("marketCode must be M1..M6");
        }
    }

    public static String buildOrgPath(String baseDivision, String region, String market) {
        return baseDivision + ":" + region + ":" + market;
    }
}
