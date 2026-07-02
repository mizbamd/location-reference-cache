package io.reference.location.mdm;

import io.reference.location.domain.LocationSite;

final class LocationMapper {

    private LocationMapper() {}

    static LocationSite toDomain(LocationSiteEntity entity) {
        return new LocationSite(
                entity.getLocationNbr(),
                entity.getSiteType(),
                entity.getName(),
                entity.getBaseDivisionCode(),
                entity.getRegionCode(),
                entity.getMarketCode(),
                entity.getOrgPath(),
                entity.getAddressLine1(),
                entity.getCity(),
                entity.getState(),
                entity.getPostalCode(),
                entity.getCountry(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getTimezone(),
                entity.getTradeAreaId(),
                entity.getLifecycleStatus(),
                entity.getOpenDate(),
                entity.getCloseDate(),
                entity.getRemodelStart(),
                entity.getRemodelEnd(),
                entity.getFormat(),
                entity.getSquareFootage(),
                entity.getVersion(),
                entity.getLastUpdated());
    }

    static LocationSiteEntity toEntity(LocationSite site) {
        LocationSiteEntity entity = new LocationSiteEntity();
        entity.setLocationNbr(site.locationNbr());
        entity.setSiteType(site.siteType());
        entity.setName(site.name());
        entity.setBaseDivisionCode(site.baseDivisionCode());
        entity.setRegionCode(site.regionCode());
        entity.setMarketCode(site.marketCode());
        entity.setOrgPath(site.orgPath());
        entity.setAddressLine1(site.addressLine1());
        entity.setCity(site.city());
        entity.setState(site.state());
        entity.setPostalCode(site.postalCode());
        entity.setCountry(site.country());
        entity.setLatitude(site.latitude());
        entity.setLongitude(site.longitude());
        entity.setTimezone(site.timezone());
        entity.setTradeAreaId(site.tradeAreaId());
        entity.setLifecycleStatus(site.lifecycleStatus());
        entity.setOpenDate(site.openDate());
        entity.setCloseDate(site.closeDate());
        entity.setRemodelStart(site.remodelStart());
        entity.setRemodelEnd(site.remodelEnd());
        entity.setFormat(site.format());
        entity.setSquareFootage(site.squareFootage());
        entity.setVersion(site.version());
        entity.setLastUpdated(site.lastUpdated());
        return entity;
    }
}
