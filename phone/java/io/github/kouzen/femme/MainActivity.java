package io.github.kouzen.femme;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.system.ErrnoException;
import android.system.Os;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.bloodlang.ui.BloodView;

/** Puts Femme's files where the library reads them and hands it a view and two threads. A third one brings what the library wants from Android. */
public final class MainActivity extends Activity {
    private static native long open(); // the first line to the shared channels
    private static native long share(long line);
    private static native void work(long line);
    private static native void play(long line);
    private static native int errand(long line); // waits for the next one

    private static final int OUT_OF_SIGHT = 1, IN_SIGHT = 2, CHOSEN = 3, CAME = 8;
    private static final int PICK = 1, COPY = 2, UPDATE = 3, STOP_UPDATE = 4, ADOPT = 5, SIDE = 1600;
    private static boolean loaded;
    private BloodView view; // none until there is a model
    private FirstStart first;
    private Updater updater;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            unpack("Femme", new File(getFilesDir(), "Femme"));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        if (Model.isIn(getFilesDir())) {
            show();
        } else {
            first = new FirstStart(this, () -> { show(); comeBack(); });
            setContentView(first);
        }
    }

    private void show() {
        first = null;
        File files = getFilesDir();
        try {
            Os.setenv("HOME", files.getPath(), true);
            Os.setenv("FEMME_MODEL", new File(files, "Femme/Femme.model3.json").getPath(), true);
            if (!loaded) System.loadLibrary("femme");
            loaded = true;
            long line = open(), ears = share(line), band = share(line), legs = share(line);
            Os.setenv("FEMME_LINE", Long.toUnsignedString(line), true);
            new Thread(() -> work(ears), "chat").start();
            new Thread(() -> play(band), "music").start();
            new Thread(() -> run(legs), "errands").start();
        } catch (ErrnoException e) {
            throw new IllegalStateException(e);
        }
        view = new BloodView(this);
        view.setDarkStatusBarIcons(false);
        updater = new Updater(this, how -> view.postEvent(how, null));
        setContentView(view);
    }

    @Override protected void onStart() {
        super.onStart();
        if (view != null) comeBack();
    }

    private void comeBack() {
        view.postEvent(IN_SIGHT, null);
        view.requestFrame();
    }

    @Override protected void onStop() {
        if (view != null) view.postEvent(OUT_OF_SIGHT, null);
        super.onStop();
    }

    @Override protected void onDestroy() {
        if (first != null) first.stop();
        if (updater != null) updater.stop();
        super.onDestroy();
    }

    private void run(long line) {
        for (int what; (what = errand(line)) != 0; ) {
            int errand = what;
            runOnUiThread(() -> {
                switch (errand) {
                    case PICK: pick(); break;
                    case ADOPT: pickCharacter(); break;
                    case COPY: copyText(); break;
                    case UPDATE: updater.start(); break;
                    case STOP_UPDATE: updater.stop(); break;
                }
            });
        }
    }

    private void pick() {
        Intent ask = Build.VERSION.SDK_INT >= 33 ? new Intent(MediaStore.ACTION_PICK_IMAGES)
            : new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(ask.setType("image/*"), PICK);
        } catch (ActivityNotFoundException e) {
            view.postEvent(CHOSEN, null); // no picture waits there, and the library says so
        }
    }

    private void pickCharacter() {
        try {
            // not every app gives a zip its kind, and the library looks at the name itself
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), ADOPT);
        } catch (ActivityNotFoundException e) {
            view.postEvent(CAME, null);
        }
    }

    /** Puts the chosen file where the library looks for it, under its own name. */
    private void bring(Uri from) {
        File folder = new File(getFilesDir(), "arriving");
        String name = "character";
        try (Cursor about = getContentResolver().query(from, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (about != null && about.moveToFirst() && !about.isNull(0)) name = about.getString(0);
        } catch (RuntimeException e) {
            android.util.Log.w("femme", "no name", e);
        }
        File to = new File(folder, name.replace('/', '_').replace('\\', '_'));
        folder.mkdirs();
        try (InputStream in = getContentResolver().openInputStream(from); OutputStream out = new FileOutputStream(to)) {
            if (in == null) throw new IOException("nothing to read");
            byte[] part = new byte[1 << 16];
            for (int n; (n = in.read(part)) > 0; ) out.write(part, 0, n);
        } catch (IOException | RuntimeException e) {
            android.util.Log.w("femme", "no character", e);
            to.delete();
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == ADOPT) {
            Uri chosen = result == RESULT_OK && data != null ? data.getData() : null;
            new Thread(() -> {
                if (chosen != null) bring(chosen);
                view.postEvent(CAME, null);
            }, "character").start();
            return;
        }
        if (request != PICK || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri from = data.getData();
        new Thread(() -> {
            File to = new File(getFilesDir(), "picked.jpg");
            try (OutputStream out = new FileOutputStream(to)) {
                // Android reads its cameras' own formats and turns the picture upright
                Bitmap picture = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), from), (decoder, info, source) -> {
                    int most = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    if (most > SIDE) decoder.setTargetSize(Math.max(1, info.getSize().getWidth() * SIDE / most), Math.max(1, info.getSize().getHeight() * SIDE / most));
                });
                picture.compress(Bitmap.CompressFormat.JPEG, 92, out);
            } catch (IOException | RuntimeException e) {
                to.delete();
            }
            view.postEvent(CHOSEN, null);
        }, "picture").start();
    }

    private void copyText() {
        try {
            File from = new File(getFilesDir(), "copied.txt");
            String text = new String(Files.readAllBytes(from.toPath()), StandardCharsets.UTF_8);
            from.delete();
            getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Femme", text));
        } catch (IOException e) {
            android.util.Log.w("femme", "nothing was copied", e);
        }
    }

    /** Copies a folder of the package once for each version of the app. An app without it leaves what is there. */
    private void unpack(String from, File to) throws IOException {
        if (getAssets().list(from).length == 0) return;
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
