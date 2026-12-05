package ro.alynsampmobile.launcher.utils;

import android.os.SystemClock;

import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Mengukur latensi jaringan HP (waktu sambung TCP). Dipanggil dari thread latar.
 */
public final class NetworkPing {
    private NetworkPing() {
    }

    /** @return milidetik, atau -1 jika jaringan tidak terjangkau. */
    public static long measure() {
        long result = tcp("1.1.1.1", 443, 1500);
        if (result < 0) {
            result = tcp("8.8.8.8", 53, 1500);
        }
        return result;
    }

    private static long tcp(String host, int port, int timeoutMs) {
        Socket socket = new Socket();
        try {
            long start = SystemClock.elapsedRealtime();
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            return SystemClock.elapsedRealtime() - start;
        } catch (Exception e) {
            return -1;
        } finally {
            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }
}
