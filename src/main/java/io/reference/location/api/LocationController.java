package io.reference.location.api;

import io.reference.location.cache.LocationReadThroughCache;
import io.reference.location.domain.LifecycleStatus;
import io.reference.location.domain.LocationSite;
import io.reference.location.mdm.LocationMdmService;
import io.reference.location.ratelimit.RedisRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationReadThroughCache cache;
    private final LocationMdmService mdmService;
    private final RedisRateLimiter rateLimiter;

    public LocationController(
            LocationReadThroughCache cache,
            LocationMdmService mdmService,
            RedisRateLimiter rateLimiter) {
        this.cache = cache;
        this.mdmService = mdmService;
        this.rateLimiter = rateLimiter;
    }

    @GetMapping("/{locationNbr}")
    public ResponseEntity<LocationSiteResponse> byLocationNbr(
            @PathVariable int locationNbr,
            HttpServletRequest request) {
        validateLocationNbr(locationNbr);
        if (!rateLimiter.allow(clientId(request))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        return cache.getByLocationNbr(locationNbr)
                .map(LocationSiteResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{locationNbr}/org-path")
    public ResponseEntity<String> orgPath(@PathVariable int locationNbr) {
        validateLocationNbr(locationNbr);
        return cache.getByLocationNbr(locationNbr)
                .map(LocationSite::orgPath)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/market/{baseDivision}/{region}/{market}")
    public List<LocationSiteResponse> byMarket(
            @PathVariable String baseDivision,
            @PathVariable String region,
            @PathVariable String market) {
        return mdmService.findByMarket(baseDivision, region, market).stream()
                .map(LocationSiteResponse::from)
                .toList();
    }

    private static void validateLocationNbr(int locationNbr) {
        if (locationNbr < 1 || locationNbr > 9999) {
            throw new IllegalArgumentException("location number must be between 1 and 9999");
        }
    }

    private static String clientId(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Client-Id");
        return forwarded != null ? forwarded : request.getRemoteAddr();
    }
}

@RestController
@RequestMapping("/api/admin")
class LocationAdminController {

    private final LocationMdmService mdmService;
    private final LocationReadThroughCache cache;
    private final io.reference.location.batch.CacheWarmJob warmJob;

    LocationAdminController(
            LocationMdmService mdmService,
            LocationReadThroughCache cache,
            io.reference.location.batch.CacheWarmJob warmJob) {
        this.mdmService = mdmService;
        this.cache = cache;
        this.warmJob = warmJob;
    }

    @PostMapping("/locations/{locationNbr}/simulate-change")
    public ResponseEntity<LocationSiteResponse> simulateChange(
            @PathVariable int locationNbr,
            @RequestParam(defaultValue = "REMODEL") LifecycleStatus status) {
        LocationSite updated = mdmService.applyLifecycleChange(locationNbr, status);
        return ResponseEntity.ok(LocationSiteResponse.from(updated));
    }

    @PostMapping("/cache/warm")
    public ResponseEntity<String> warmCache() {
        warmJob.warmAll();
        return ResponseEntity.accepted().body("cache warm complete");
    }
}
