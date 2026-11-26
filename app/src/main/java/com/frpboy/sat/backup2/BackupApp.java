package com.frpboy.sat.backup2;

import com.frpboy.sat.model.common.PackageMeta;

public interface BackupApp {

    PackageMeta packageMeta();

    boolean isInstalled();

    BackupStatus backupStatus();
}
