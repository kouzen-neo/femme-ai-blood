package io.github.kouzen.femme;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** A file from the web with a known size and checksum. */
final class Download {
    final File part; // it stays after a break, and the next try goes on from there
    private final String from, sha256;
    private final long size;
    private volatile boolean stopped;

    Download(String from, String sha256, long size, File part) {
        this.from = from;
        this.sha256 = sha256;
        this.size = size;
        this.part = part;
    }

    long got() { return Math.min(part.length(), size); }

    void stop() { stopped = true; }

    boolean stopped() { return stopped; }

    /** Returns when the whole file is there. A wrong one is deleted. */
    void fetch() throws IOException {
        if (stopped) throw new IOException("stopped");
        if (part.length() < size) download();
        if (stopped) throw new IOException("stopped");
        if (!sha256.equals(sum(part))) {
            part.delete();
            throw new IOException("not the file it should be");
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
}
