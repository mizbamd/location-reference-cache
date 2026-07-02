package io.reference.location.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.location.domain.LocationSite;
import io.reference.location.hotkey.HotKeyLocalCache;
import io.reference.location.mdm.LocationMdmService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@Service
public class LocationReadThroughCache {

    private final StringRedisTemplate redis;
    private final LocationMdmService mdmService;
    private final ObjectMapper objectMapper;
    private final StampedeGuard stampedeGuard;
    private final HotKeyLocalCache hotKeyLocalCache;
    private final Duration baseTtl;
    private final Duration lockTtl;
    private final String defaultCountry;

    public LocationReadThroughCache(
            StringRedisTemplate redis,
            LocationMdmService mdmService,
            ObjectMapper objectMapper,
            StampedeGuard stampedeGuard,
            HotKeyLocalCache hotKeyLocalCache,
            @Value("${location.cache.base-ttl:PT15M}") Duration baseTtl,
            @Value("${location.cache.lock-ttl:PT5S}") Duration lockTtl,
            @Value("${location.cache.default-country:US}") String defaultCountry) {
        this.redis = redis;
        this.mdmService = mdmService;
        this.objectMapper = objectMapper;
        this.stampedeGuard = stampedeGuard;
        this.hotKeyLocalCache = hotKeyLocalCache;
        this.baseTtl = baseTtl;
        this.lockTtl = lockTtl;
        this.defaultCountry = defaultCountry;
    }

    public Optional<LocationSite> getByLocationNbr(int locationNbr) {
        if (hotKeyLocalCache.isHot(locationNbr)) {
            Optional<LocationSite> local = hotKeyLocalCache.get(locationNbr);
            if (local.isPresent()) {
                return local;
            }
        }

        String key = RedisKeySchema.locationKey(defaultCountry, locationNbr);
        String cached = redis.opsForValue().get(key);
        if (cached != null) {
            return Optional.of(readJson(cached));
        }

        String lockKey = RedisKeySchema.stampedeLockKey(defaultCountry, locationNbr);
        boolean acquired = stampedeGuard.tryAcquire(lockKey, lockTtl);
        if (!acquired) {
            cached = redis.opsForValue().get(key);
            if (cached != null) {
                return Optional.of(readJson(cached));
            }
            return mdmService.findByLocationNbr(locationNbr);
        }

        try {
            cached = redis.opsForValue().get(key);
            if (cached != null) {
                return Optional.of(readJson(cached));
            }

            Optional<LocationSite> loaded = mdmService.findByLocationNbr(locationNbr);
            loaded.ifPresent(site -> {
                writeToRedis(site);
                indexOrgMembership(site);
                if (hotKeyLocalCache.isHot(locationNbr)) {
                    hotKeyLocalCache.put(site);
                }
            });
            return loaded;
        } finally {
            stampedeGuard.release(lockKey);
        }
    }

    public void invalidateSite(int locationNbr) {
        String key = RedisKeySchema.locationKey(defaultCountry, locationNbr);
        redis.delete(key);
        hotKeyLocalCache.evict(locationNbr);
    }

    public void invalidateMarket(String baseDivision, String region, String market) {
        String setKey = RedisKeySchema.marketSitesKey(baseDivision, region, market);
        invalidateSetMembers(setKey);
    }

    public void invalidateRegion(String baseDivision, String region) {
        invalidateSetMembers(RedisKeySchema.regionSitesKey(baseDivision, region));
    }

    public void invalidateBaseDivision(String baseDivision) {
        invalidateSetMembers(RedisKeySchema.baseDivisionSitesKey(baseDivision));
    }

    public void warm(LocationSite site) {
        writeToRedis(site);
        indexOrgMembership(site);
        if (hotKeyLocalCache.isHot(site.locationNbr())) {
            hotKeyLocalCache.put(site);
        }
    }

    private void invalidateSetMembers(String setKey) {
        Set<String> members = redis.opsForSet().members(setKey);
        if (members == null || members.isEmpty()) {
            return;
        }
        for (String member : members) {
            int locationNbr = Integer.parseInt(member);
            invalidateSite(locationNbr);
        }
    }

    private void writeToRedis(LocationSite site) {
        String key = RedisKeySchema.locationKey(defaultCountry, site.locationNbr());
        redis.opsForValue().set(key, writeJson(site), stampedeGuard.jitteredTtl(baseTtl));
    }

    private void indexOrgMembership(LocationSite site) {
        String member = String.valueOf(site.locationNbr());
        redis.opsForSet().add(RedisKeySchema.marketSitesKey(
                site.baseDivisionCode(), site.regionCode(), site.marketCode()), member);
        redis.opsForSet().add(RedisKeySchema.regionSitesKey(
                site.baseDivisionCode(), site.regionCode()), member);
        redis.opsForSet().add(RedisKeySchema.baseDivisionSitesKey(site.baseDivisionCode()), member);
    }

    private LocationSite readJson(String json) {
        try {
            return objectMapper.readValue(json, LocationSite.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String writeJson(LocationSite site) {
        try {
            return objectMapper.writeValueAsString(site);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
