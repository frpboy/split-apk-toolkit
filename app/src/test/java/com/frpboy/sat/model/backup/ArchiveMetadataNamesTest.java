package com.frpboy.sat.model.backup;

public class ArchiveMetadataNamesTest {
    public static void main(String[] args) {
        if (!ArchiveMetadataNames.isV1("meta.sat_v1.json")
                || !ArchiveMetadataNames.isV2("meta.sat_v2.json")
                || ArchiveMetadataNames.isV1("meta.sat_v2.json")
                || ArchiveMetadataNames.isV2("meta.sat_v1.json")
                || ArchiveMetadataNames.isV1(null)
                || ArchiveMetadataNames.isV2(null)) {
            throw new AssertionError("SAT archive metadata filename validation failed");
        }
    }
}
