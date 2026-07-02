package io.reference.location.api;

import io.reference.location.domain.LocationSite;

public record LocationSiteResponse(
        int locationNbr,
        String siteType,
        String name,
        String baseDivisionCode,
        String regionCode,
        String marketCode,
        String orgPath,
        String city,
        String state,
        String lifecycleStatus,
        long version) {

    static LocationSiteResponse from(LocationSite site) {
        return new LocationSiteResponse(
                site.locationNbr(),
                site.siteType().name(),
                site.name(),
                site.baseDivisionCode(),
                site.regionCode(),
                site.marketCode(),
                site.orgPath(),
                site.city(),
                site.state(),
                site.lifecycleStatus().name(),
                site.version());
    }
}
