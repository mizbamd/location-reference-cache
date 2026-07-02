package io.reference.location.hotkey;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.reference.location.domain.LocationSite;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@Component
public class HotKeyLocalCache {

    private final Cache<Integer, LocationSite> cache;
    private final Set<Integer> hotLocationNumbers;

    public HotKeyLocalCache(@Value("${location.hot-keys:1234,8888}") String hotKeys) {
        this.hotLocationNumbers = java.util.Arrays.stream(hotKeys.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(java.util.stream.Collectors.toSet());
        this.cache = Caffeine.newBuilder()
                .maximumSize(256)
                .expireAfterWrite(Duration.ofSeconds(30))
                .build();
    }

    public boolean isHot(int locationNbr) {
        return hotLocationNumbers.contains(locationNbr);
    }

    public Optional<LocationSite> get(int locationNbr) {
        return Optional.ofNullable(cache.getIfPresent(locationNbr));
    }

    public void put(LocationSite site) {
        if (isHot(site.locationNbr())) {
            cache.put(site.locationNbr(), site);
        }
    }

    public void evict(int locationNbr) {
        cache.invalidate(locationNbr);
    }
}
