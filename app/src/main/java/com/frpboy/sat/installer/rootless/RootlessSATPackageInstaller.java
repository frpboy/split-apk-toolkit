package com.frpboy.sat.installer.rootless;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.util.SparseLongArray;

import com.frpboy.sat.R;
import com.frpboy.sat.installer.SATPackageInstaller;
import com.frpboy.sat.model.apksource.ApkSource;
import com.frpboy.sat.utils.IOUtils;
import com.frpboy.sat.utils.PreferencesHelper;
import com.frpboy.sat.utils.Utils;

import java.io.InputStream;
import java.io.OutputStream;

public class RootlessSATPackageInstaller extends SATPackageInstaller {
    private static final String TAG = "RootlessSATPI";

    @SuppressLint("StaticFieldLeak")//This is application context, lul
    private static RootlessSATPackageInstaller sInstance;

    private BroadcastReceiver mFurtherInstallationEventsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            long sessionId = mSessionsMap.get(intent.getIntExtra(RootlessSATPIService.EXTRA_SESSION_ID, -1), -1);
            if (sessionId == -1)
                return;
            switch (intent.getIntExtra(RootlessSATPIService.EXTRA_INSTALLATION_STATUS, -1)) {
                case RootlessSATPIService.STATUS_SUCCESS:
                    dispatchSessionUpdate(sessionId, SATPackageInstaller.InstallationStatus.INSTALLATION_SUCCEED, intent.getStringExtra(RootlessSATPIService.EXTRA_PACKAGE_NAME));
                    if (getOngoingInstallation() != null && sessionId == getOngoingInstallation().getId())
                        installationCompleted();
                    break;
                case RootlessSATPIService.STATUS_FAILURE:
                    dispatchSessionUpdate(sessionId, SATPackageInstaller.InstallationStatus.INSTALLATION_FAILED, intent.getStringExtra(RootlessSATPIService.EXTRA_ERROR_DESCRIPTION));
                    if (getOngoingInstallation() != null && sessionId == getOngoingInstallation().getId())
                        installationCompleted();
                    break;
            }
        }
    };

    private PackageInstaller mPackageInstaller;

    /**
     * Maps Android PackageInstaller session id to SATPackageInstaller QueuedInstallation id
     */
    private SparseLongArray mSessionsMap = new SparseLongArray();


    public static RootlessSATPackageInstaller getInstance(Context c) {
        return sInstance != null ? sInstance : new RootlessSATPackageInstaller(c);
    }

    private RootlessSATPackageInstaller(Context c) {
        super(c);
        mPackageInstaller = getContext().getPackageManager().getPackageInstaller();
        getContext().registerReceiver(mFurtherInstallationEventsReceiver, new IntentFilter(RootlessSATPIService.ACTION_INSTALLATION_STATUS_NOTIFICATION));
        sInstance = this;
    }

    @SuppressLint("DefaultLocale")
    @Override
    protected void installApkFiles(ApkSource aApkSource) {
        cleanOldSessions();

        PackageInstaller.Session session = null;
        try (ApkSource apkSource = aApkSource) {
            PackageInstaller.SessionParams sessionParams = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            sessionParams.setInstallLocation(PreferencesHelper.getInstance(getContext()).getInstallLocation());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                sessionParams.setInstallReason(PackageManager.INSTALL_REASON_USER);

            int sessionID = mPackageInstaller.createSession(sessionParams);
            mSessionsMap.put(sessionID, getOngoingInstallation().getId());

            session = mPackageInstaller.openSession(sessionID);
            int currentApkFile = 0;
            while (apkSource.nextApk()) {
                try (InputStream inputStream = apkSource.openApkInputStream(); OutputStream outputStream = session.openWrite(String.format("%d.apk", currentApkFile++), 0, apkSource.getApkLength())) {
                    IOUtils.copyStream(inputStream, outputStream);
                    session.fsync(outputStream);
                }
            }

            Intent callbackIntent = new Intent(getContext(), RootlessSATPIService.class);
            PendingIntent pendingIntent = PendingIntent.getService(getContext(), 0, callbackIntent, 0);
            session.commit(pendingIntent.getIntentSender());
        } catch (Exception e) {
            Log.w(TAG, e);
            dispatchCurrentSessionUpdate(InstallationStatus.INSTALLATION_FAILED, getContext().getString(R.string.installer_error_rootless, Utils.throwableToString(e)));
            installationCompleted();
        } finally {
            if (session != null)
                session.close();
        }
    }

    private void cleanOldSessions() {
        int cleanedSessions = 0;
        long start = System.currentTimeMillis();

        for (PackageInstaller.SessionInfo sessionInfo : mPackageInstaller.getMySessions()) {
            try {
                mPackageInstaller.abandonSession(sessionInfo.getSessionId());
                cleanedSessions++;
            } catch (Exception e) {
                Log.w(TAG, "Unable to abandon session", e);
            }
        }

        Log.d(TAG, String.format("Cleaned %d sessions in %d ms.", cleanedSessions, (System.currentTimeMillis() - start)));
    }
}
