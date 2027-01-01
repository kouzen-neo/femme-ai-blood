package io.github.kouzen.femme;

import android.app.Activity;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.system.ErrnoException;
import android.system.Os;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import org.bloodlang.ui.BloodView;

/** Puts Femme's files where the library reads them and hands it a view and two threads. */
public final class MainActivity extends Activity {
    private static native long open(); // the first line to the shared channels
    private static native long share(long line);
    private static native void work(long line);
    private static native void play(long line);

    private static final int OUT_OF_SIGHT = 1, IN_SIGHT = 2;
    private static boolean loaded;
    private BloodView view;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        File files = getFilesDir();
        try {
            unpack("Femme", new File(files, "Femme"));
            Os.setenv("HOME", files.getPath(), true);
            Os.setenv("FEMME_MODEL", new File(files, "Femme/Femme.model3.json").getPath(), true);
            if (!loaded) System.loadLibrary("femme");
            loaded = true;
            long line = open(), ears = share(line), band = share(line);
            Os.setenv("FEMME_LINE", Long.toUnsignedString(line), true);
            new Thread(() -> work(ears), "chat").start();
            new Thread(() -> play(band), "music").start();
        } catch (IOException | ErrnoException e) {
            throw new IllegalStateException(e);
        }
        view = new BloodView(this);
        view.setDarkStatusBarIcons(false);
        setContentView(view);
    }

    @Override protected void onStart() {
        super.onStart();
        view.postEvent(IN_SIGHT, null);
        view.requestFrame();
    }

    @Override protected void onStop() {
        view.postEvent(OUT_OF_SIGHT, null);
        super.onStop();
    }

    /** Copies a folder of the package once for each version of the app. */
    private void unpack(String from, File to) throws IOException {
        long version = new File(getApplicationInfo().sourceDir).lastModified();
        File done = new File(getFilesDir(), "unpacked");
        if (done.exists() && done.lastModified() == version) return;
        copy(getAssets(), from, to);
        if (!done.exists() && !done.createNewFile()) throw new IOException("can't write " + done);
        done.setLastModified(version);
    }

    private static void copy(AssetManager assets, String from, File to) throws IOException {
        String[] inside = assets.list(from);
        if (inside != null && inside.length > 0) {
            if (!to.isDirectory() && !to.mkdirs()) throw new IOException("can't make " + to);
            for (String name : inside) copy(assets, from + "/" + name, new File(to, name));
            return;
        }
        try (InputStream in = assets.open(from); OutputStream out = new FileOutputStream(to)) {
            byte[] part = new byte[1 << 16];
            for (int n; (n = in.read(part)) > 0; ) out.write(part, 0, n);
        }
    }
}
