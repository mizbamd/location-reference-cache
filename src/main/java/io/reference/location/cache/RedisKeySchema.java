package io.reference.location.cache;

public final class RedisKeySchema {

    public static final String SCHEMA_VERSION = "v1";

    private RedisKeySchema() {}

    public static String locationKey(String country, int locationNbr) {
        return "loc:" + country + ":" + String.format("%04d", locationNbr) + ":" + SCHEMA_VERSION;
    }

    public static String stampedeLockKey(String country, int locationNbr) {
        return "lock:loc:" + country + ":" + String.format("%04d", locationNbr);
    }

    public static String marketSitesKey(String baseDivision, String region, String market) {
        return "org:" + baseDivision + ":" + region + ":" + market + ":stores";
    }

    public static String regionSitesKey(String baseDivision, String region) {
        return "org:" + baseDivision + ":" + region + ":stores";
    }

    public static String baseDivisionSitesKey(String baseDivision) {
        return "org:" + baseDivision + ":stores";
    }

    public static String rateLimitKey(String clientId, long minuteBucket) {
        return "ratelimit:" + clientId + ":" + minuteBucket;
    }
}
