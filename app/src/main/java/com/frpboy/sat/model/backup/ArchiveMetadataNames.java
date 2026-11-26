package com.frpboy.sat.model.backup;

public final class ArchiveMetadataNames {
    public static final String V1 = "meta.sat_v1.json";
    public static final String V2 = "meta.sat_v2.json";

    private ArchiveMetadataNames() {}

    public static boolean isV1(String name) {
        return V1.equals(name) || "meta.sai_v1.json".equals(name);
    }

    public static boolean isV2(String name) {
        return V2.equals(name) || "meta.sai_v2.json".equals(name);
    }
}
