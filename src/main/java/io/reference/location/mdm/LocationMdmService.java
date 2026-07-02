package io.reference.location.mdm;

import io.reference.location.domain.InvalidationScope;
import io.reference.location.domain.LocationChangedEvent;
import io.reference.location.domain.LocationSite;
import io.reference.location.messaging.LocationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class LocationMdmService {

    private final LocationSiteRepository repository;
    private final LocationEventPublisher eventPublisher;

    public LocationMdmService(LocationSiteRepository repository, LocationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public Optional<LocationSite> findByLocationNbr(int locationNbr) {
        return repository.findById(locationNbr).map(LocationMapper::toDomain);
    }

    public List<LocationSite> findByMarket(String baseDivision, String region, String market) {
        return repository.findByMarket(baseDivision, region, market).stream()
                .map(LocationMapper::toDomain)
                .toList();
    }

    public List<LocationSite> findAll() {
        return repository.findAll().stream().map(LocationMapper::toDomain).toList();
    }

    @Transactional
    public LocationSite save(LocationSite site) {
        LocationSiteEntity entity = LocationMapper.toEntity(site);
        LocationSiteEntity saved = repository.save(entity);
        return LocationMapper.toDomain(saved);
    }

    @Transactional
    public LocationSite applyLifecycleChange(int locationNbr, io.reference.location.domain.LifecycleStatus status) {
        LocationSiteEntity entity = repository.findById(locationNbr)
                .orElseThrow(() -> new IllegalArgumentException("unknown location number: " + locationNbr));
        entity.setLifecycleStatus(status);
        entity.setVersion(entity.getVersion() + 1);
        entity.setLastUpdated(Instant.now());
        LocationSite updated = LocationMapper.toDomain(repository.save(entity));
        eventPublisher.publish(new LocationChangedEvent(
                InvalidationScope.SITE,
                locationNbr,
                entity.getBaseDivisionCode(),
                entity.getRegionCode(),
                entity.getMarketCode(),
                entity.getOrgPath(),
                updated.version(),
                Instant.now()));
        return updated;
    }
}
