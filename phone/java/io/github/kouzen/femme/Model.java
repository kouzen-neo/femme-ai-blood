package io.github.kouzen.femme;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.zip.GZIPInputStream;

/** Downloads Femme's model for an app that was built without it. */
final class Model {
    private final String from, sha256;
    private final long size;
    private final File folder, part;
    private volatile boolean stopped;

    /** The packed folder "Femme" comes out in {@code folder}. */
    Model(String from, String sha256, long size, File folder) {
        this.from = from;
        this.sha256 = sha256;
        this.size = size;
        this.folder = folder;
        // it stays after a break, and the next try goes on from there
        part = new File(folder, "part.tar.gz");
    }

    static boolean isIn(File folder) { return new File(folder, "Femme/Femme.model3.json").isFile(); }

    long got() { return Math.min(part.length(), size); }

    void stop() { stopped = true; }

    /** Returns when the model is there. */
    void fetch() throws IOException {
        // one that was stopped may still be letting go of the file
        synchronized (Model.class) { fetchAlone(); }
    }

    private void fetchAlone() throws IOException {
        if (stopped) throw new IOException("stopped");
        if (part.length() < size) download();
        if (stopped) throw new IOException("stopped");
        File fresh = new File(folder, "Femme.new");
        try {
            if (!sha256.equals(sum(part))) throw new IOException("not the file it should be");
            clear(fresh);
            unpack(part, fresh);
            File ready = new File(fresh, "Femme"), to = new File(folder, "Femme");
            clear(to);
            if (!ready.renameTo(to)) throw new IOException("can't make " + to);
        } finally {
            // of no more use, also when it is a wrong one
            part.delete();
            clear(fresh);
        }
    }

    private void download() throws IOException {
        long have = part.length();
        HttpURLConnection web = (HttpURLConnection) new URL(from).openConnection();
        try {
            web.setConnectTimeout(20_000);
            web.setReadTimeout(30_000);
            web.setRequestProperty("Accept-Encoding", "identity");
            if (have > 0) web.setRequestProperty("Range", "bytes=" + have + "-");
            int answer = web.getResponseCode();
            if (answer != 200 && answer != 206) throw new IOException("the server said " + answer);
            try (InputStream in = web.getInputStream(); OutputStream out = new FileOutputStream(part, answer == 206)) {
                byte[] some = new byte[1 << 15];
                for (int n; !stopped && (n = in.read(some)) > 0; ) {
                    out.write(some, 0, n);
                    if (part.length() > size) break;
                }
            }
        } finally {
            web.disconnect();
        }
        if (!stopped && part.length() < size) throw new EOFException("the download broke off");
    }

    private static String sum(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            MessageDigest all = MessageDigest.getInstance("SHA-256");
            byte[] some = new byte[1 << 16];
            for (int n; (n = in.read(some)) > 0; ) all.update(some, 0, n);
            StringBuilder hex = new StringBuilder();
            for (byte b : all.digest()) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }

    /** Takes the folders and files out of a tar.gz. */
    private static void unpack(File packed, File to) throws IOException {
        String inside = to.getCanonicalPath() + File.separator;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(packed))))) {
            byte[] head = new byte[512];
            while (true) {
                in.readFully(head);
                String name = text(head, 0, 100);
                if (name.isEmpty()) return;
                long size = Long.parseLong(text(head, 124, 12).trim(), 8);
                File file = new File(to, name);
                if (!(file.getCanonicalPath() + File.separator).startsWith(inside)) throw new IOException("a path leads out: " + name);
                if (head[156] == '5') {
                    if (!file.isDirectory() && !file.mkdirs()) throw new IOException("can't make " + file);
                } else if (head[156] == '0' || head[156] == 0) {
                    File above = file.getParentFile();
                    if (!above.isDirectory() && !above.mkdirs()) throw new IOException("can't make " + above);
                    byte[] some = new byte[1 << 15];
                    try (OutputStream out = new FileOutputStream(file)) {
                        for (long left = size; left > 0; ) {
                            int n = in.read(some, 0, (int) Math.min(left, some.length));
                            if (n < 0) throw new EOFException();
                            out.write(some, 0, n);
                            left -= n;
                        }
                    }
                    in.readFully(head, 0, (int) (-size & 511));
                } else {
                    throw new IOException("a kind of file that isn't expected: " + name);
                }
            }
        }
    }

    private static String text(byte[] head, int at, int most) {
        int end = at;
        while (end < at + most && head[end] != 0) end++;
        return new String(head, at, end - at, StandardCharsets.UTF_8);
    }

    private static void clear(File file) {
        File[] inside = file.listFiles();
        if (inside != null) for (File f : inside) clear(f);
        file.delete();
    }
}
