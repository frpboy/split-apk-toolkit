package com.frpboy.sat.installerx.resolver.appmeta.apks;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.Nullable;

import com.frpboy.sat.installerx.resolver.appmeta.AppMeta;
import com.frpboy.sat.installerx.resolver.appmeta.AppMetaExtractor;
import com.frpboy.sat.installerx.resolver.meta.ApkSourceFile;
import com.frpboy.sat.model.backup.ArchiveMetadataNames;
import com.frpboy.sat.model.backup.SatExportedAppMeta;
import com.frpboy.sat.model.backup.SatExportedAppMeta2;
import com.frpboy.sat.utils.IOUtils;
import com.frpboy.sat.utils.Utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class SatAppMetaExtractor implements AppMetaExtractor {
    private static final String TAG = "SatMetaExtractor";

    private Context mContext;

    public SatAppMetaExtractor(Context context) {
        mContext = context.getApplicationContext();
    }

    @Nullable
    @Override
    public AppMeta extract(ApkSourceFile apkSourceFile, ApkSourceFile.Entry baseApkEntry) {
        try {
            boolean seenMetaFile = false;
            AppMeta appMeta = new AppMeta();

            for (ApkSourceFile.Entry entry : apkSourceFile.listEntries()) {

                if (ArchiveMetadataNames.isV1(entry.getLocalPath())) {
                    if (seenMetaFile)
                        continue;

                    try {
                        SatExportedAppMeta meta = SatExportedAppMeta.deserialize(IOUtils.readStream(apkSourceFile.openEntryInputStream(entry)));
                        appMeta.packageName = meta.packageName();
                        appMeta.appName = meta.label();
                        appMeta.versionName = meta.versionName();
                        appMeta.versionCode = meta.versionCode();
                        seenMetaFile = true;
                    } catch (Exception e) {
                        Log.w(TAG, "Unable to extract meta", e);
                    }
                } else if (ArchiveMetadataNames.isV2(entry.getLocalPath())) {
                    try {
                        SatExportedAppMeta2 meta = SatExportedAppMeta2.deserialize(IOUtils.readStream(apkSourceFile.openEntryInputStream(entry)));
                        appMeta.packageName = meta.packageName();
                        appMeta.appName = meta.label();
                        appMeta.versionName = meta.versionName();
                        appMeta.versionCode = meta.versionCode();
                        seenMetaFile = true;
                    } catch (Exception e) {
                        Log.w(TAG, "Unable to extract meta", e);
                    }
                } else if (entry.getLocalPath().equals(SatExportedAppMeta.ICON_FILE) || entry.getLocalPath().equals(SatExportedAppMeta2.ICON_FILE)) {
                    File iconFile = Utils.createTempFileInCache(mContext, "SatZipAppMetaExtractor", "png");
                    if (iconFile == null)
                        continue;

                    try (InputStream in = apkSourceFile.openEntryInputStream(entry); OutputStream out = new FileOutputStream(iconFile)) {
                        IOUtils.copyStream(in, out);
                        appMeta.iconUri = Uri.fromFile(iconFile);
                    } catch (IOException e) {
                        Log.w(TAG, "Unable to extract icon", e);
                    }
                }
            }

            if (seenMetaFile)
                return appMeta;

            return null;
        } catch (Exception e) {
            Log.w(TAG, "Error while extracting meta", e);
            return null;
        }
    }
}
