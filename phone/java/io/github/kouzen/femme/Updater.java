package io.github.kouzen.femme;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Build;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.function.IntConsumer;

/** Downloads a newer app and hands it to Android, which asks the person before it installs it. */
final class Updater {
    static final int ARRIVED = 4, BROKE_OFF = 5, NOT_INSTALLED = 6, NOT_WANTED = 7;
    private static Updater waiting; // for Android's answer
    private final Activity activity;
    private final IntConsumer tell;
    private final File folder;
    private Download download; // the one at work

    /** {@code tell} gets one of the numbers above, on any thread. */
    Updater(Activity activity, IntConsumer tell) {
        this.activity = activity;
        this.tell = tell;
        folder = activity.getFilesDir();
    }

    /** "update.txt" says what to get: the address, the checksum and the size. */
    void start() {
        stop();
        new Thread(() -> {
            Download now;
            try {
                String[] what = new String(Files.readAllBytes(new File(folder, "update.txt").toPath()), StandardCharsets.UTF_8).split("\n");
                now = new Download(what[0], what[1], Long.parseLong(what[2]), new File(folder, "update.apk"));
            } catch (IOException | RuntimeException e) {
                failed(BROKE_OFF, e);
                return;
            }
            synchronized (this) { download = now; }
            try {
                now.fetch();
            } catch (IOException | RuntimeException e) {
                if (!now.stopped()) failed(BROKE_OFF, e);
                return;
            }
            tell.accept(ARRIVED);
            try {
                install(now.part);
            } catch (IOException | RuntimeException e) {
                failed(NOT_INSTALLED, e);
            } finally {
                now.part.delete();
            }
        }, "update").start();
    }

    synchronized void stop() {
        if (download != null) download.stop();
        download = null;
    }

    private void failed(int how, Exception e) {
        android.util.Log.w("femme", "no update", e);
        tell.accept(how);
    }

    private void install(File app) throws IOException {
        PackageInstaller all = activity.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams like = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        like.setAppPackageName(activity.getPackageName());
        int id = all.createSession(like);
        try (PackageInstaller.Session session = all.openSession(id)) {
            try (InputStream in = new FileInputStream(app); OutputStream out = session.openWrite("femme", 0, app.length())) {
                byte[] some = new byte[1 << 16];
                for (int n; (n = in.read(some)) > 0; ) out.write(some, 0, n);
                session.fsync(out);
            }
            waiting = this;
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            session.commit(PendingIntent.getBroadcast(activity, id, new Intent(activity, Answer.class), flags).getIntentSender());
        } catch (IOException | RuntimeException e) {
            all.abandonSession(id);
            throw e;
        }
    }

    /** What Android says about the installation. */
    public static final class Answer extends BroadcastReceiver {
        @Override public void onReceive(Context context, Intent answer) {
            Updater u = waiting;
            if (u == null) return;
            int how = answer.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            if (how == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent ask = answer.getParcelableExtra(Intent.EXTRA_INTENT);
                if (ask != null) u.activity.startActivity(ask);
                return;
            }
            waiting = null;
            if (how == PackageInstaller.STATUS_SUCCESS) return; // the new app replaces this one
            android.util.Log.w("femme", "not installed: " + answer.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE));
            u.tell.accept(how == PackageInstaller.STATUS_FAILURE_ABORTED ? NOT_WANTED : NOT_INSTALLED);
        }
    }
}
