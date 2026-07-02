package io.reference.location.mdm;

import io.reference.location.domain.LifecycleStatus;
import io.reference.location.domain.SiteType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "location_site")
public class LocationSiteEntity {

    @Id
    @Column(name = "location_nbr")
    private int locationNbr;

    @Enumerated(EnumType.STRING)
    private SiteType siteType;

    private String name;
    private String baseDivisionCode;
    private String regionCode;
    private String marketCode;
    private String orgPath;
    private String addressLine1;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private Double latitude;
    private Double longitude;
    private String timezone;
    private String tradeAreaId;

    @Enumerated(EnumType.STRING)
    private LifecycleStatus lifecycleStatus;

    private LocalDate openDate;
    private LocalDate closeDate;
    private LocalDate remodelStart;
    private LocalDate remodelEnd;
    private String format;
    private Integer squareFootage;
    private long version;
    private Instant lastUpdated;

    public int getLocationNbr() {
        return locationNbr;
    }

    public void setLocationNbr(int locationNbr) {
        this.locationNbr = locationNbr;
    }

    public SiteType getSiteType() {
        return siteType;
    }

    public void setSiteType(SiteType siteType) {
        this.siteType = siteType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBaseDivisionCode() {
        return baseDivisionCode;
    }

    public void setBaseDivisionCode(String baseDivisionCode) {
        this.baseDivisionCode = baseDivisionCode;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getMarketCode() {
        return marketCode;
    }

    public void setMarketCode(String marketCode) {
        this.marketCode = marketCode;
    }

    public String getOrgPath() {
        return orgPath;
    }

    public void setOrgPath(String orgPath) {
        this.orgPath = orgPath;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getTradeAreaId() {
        return tradeAreaId;
    }

    public void setTradeAreaId(String tradeAreaId) {
        this.tradeAreaId = tradeAreaId;
    }

    public LifecycleStatus getLifecycleStatus() {
        return lifecycleStatus;
    }

    public void setLifecycleStatus(LifecycleStatus lifecycleStatus) {
        this.lifecycleStatus = lifecycleStatus;
    }

    public LocalDate getOpenDate() {
        return openDate;
    }

    public void setOpenDate(LocalDate openDate) {
        this.openDate = openDate;
    }

    public LocalDate getCloseDate() {
        return closeDate;
    }

    public void setCloseDate(LocalDate closeDate) {
        this.closeDate = closeDate;
    }

    public LocalDate getRemodelStart() {
        return remodelStart;
    }

    public void setRemodelStart(LocalDate remodelStart) {
        this.remodelStart = remodelStart;
    }

    public LocalDate getRemodelEnd() {
        return remodelEnd;
    }

    public void setRemodelEnd(LocalDate remodelEnd) {
        this.remodelEnd = remodelEnd;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public Integer getSquareFootage() {
        return squareFootage;
    }

    public void setSquareFootage(Integer squareFootage) {
        this.squareFootage = squareFootage;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
