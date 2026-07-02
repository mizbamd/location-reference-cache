package io.reference.location.batch;

import io.reference.location.cache.LocationReadThroughCache;
import io.reference.location.mdm.LocationMdmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CacheWarmJob {

    private static final Logger log = LoggerFactory.getLogger(CacheWarmJob.class);

    private final LocationMdmService mdmService;
    private final LocationReadThroughCache cache;

    public CacheWarmJob(LocationMdmService mdmService, LocationReadThroughCache cache) {
        this.mdmService = mdmService;
        this.cache = cache;
    }

    @Scheduled(cron = "${location.batch.warm-cron:0 0 3 * * *}")
    public void scheduledWarm() {
        warmAll();
    }

    public void warmAll() {
        log.info("warming location cache from MDM");
        mdmService.findAll().forEach(cache::warm);
        log.info("cache warm finished");
    }
}
