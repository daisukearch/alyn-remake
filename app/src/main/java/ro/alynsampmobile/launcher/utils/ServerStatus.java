package ro.alynsampmobile.launcher.utils;

/**
 * Hasil query satu server SA-MP (online/offline, pemain, ping).
 * Dipanggil dari thread latar, bukan thread UI.
 */
public class ServerStatus {
    public boolean online = false;
    public int players = 0;
    public int maxPlayers = 0;
    public long pingMs = -1;
    public String name = "";

    public static ServerStatus query(String host, String port) {
        ServerStatus status = new ServerStatus();
        SampQuery query = null;
        try {
            query = new SampQuery(host, Integer.parseInt(port.trim()));
            long start = System.currentTimeMillis();
            if (query.isOnline()) {
                status.pingMs = System.currentTimeMillis() - start;
                status.online = true;
                try {
                    String[] infos = query.getInfo();
                    if (infos != null) {
                        status.players = parse(infos[1]);
                        status.maxPlayers = parse(infos[2]);
                        status.name = infos[3] == null ? "" : infos[3].trim();
                    }
                } catch (Exception ignored) {
                    // info tidak lengkap: tetap dianggap online
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (query != null) {
                try {
                    query.close();
                } catch (Exception ignored) {
                }
            }
        }
        return status;
    }

    private static int parse(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
