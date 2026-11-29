package com.frpboy.sat.model.backup;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ArchiveMetadataNamesTest {
    @Test
    public void recognizesOnlyTheMatchingSatMetadataVersion() {
        assertTrue(ArchiveMetadataNames.isV1("meta.sat_v1.json"));
        assertTrue(ArchiveMetadataNames.isV2("meta.sat_v2.json"));
        assertFalse(ArchiveMetadataNames.isV1("meta.sat_v2.json"));
        assertFalse(ArchiveMetadataNames.isV2("meta.sat_v1.json"));
    }

    @Test
    public void rejectsNullMetadataNames() {
        assertFalse(ArchiveMetadataNames.isV1(null));
        assertFalse(ArchiveMetadataNames.isV2(null));
    }
}
