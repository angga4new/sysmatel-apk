package id.sysmatel.booking;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Penyimpan alamat hotel yang dipasang.
 *
 * <p>Kenapa diisi manual, bukan dipaku di dalam APK: kalau alamatnya dipaku,
 * satu APK hanya untuk satu hotel. Menjual ke sepuluh hotel berarti membangun
 * sepuluh APK, dan setiap kali ada perbaikan web harus dibangun ulang
 * semuanya. Dengan satu kolom isian, satu APK yang sama dipakai semua
 * pelanggan dan semua kelas praktik.
 */
public final class Alamat {

    private static final String BERKAS = "sysmatel";
    private static final String KUNCI = "alamat";

    private Alamat() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(BERKAS, Context.MODE_PRIVATE);
    }

    public static String baca(Context context) {
        String nilai = prefs(context).getString(KUNCI, "");
        return nilai == null ? "" : nilai;
    }

    public static void simpan(Context context, String alamat) {
        prefs(context).edit().putString(KUNCI, alamat).apply();
    }

    /**
     * Rapikan ketikan pengguna: buang spasi, tambahkan {@code https://} kalau
     * skema tidak ditulis. Alamat {@code http://} dibiarkan apa adanya supaya
     * bisa ditolak dengan pesan jelas di layar, bukan gagal diam-diam.
     */
    public static String rapikan(String ketikan) {
        if (ketikan == null) return "";
        String bersih = ketikan.trim();
        if (bersih.isEmpty()) return "";
        if (bersih.startsWith("http://") || bersih.startsWith("https://")) return bersih;
        return "https://" + bersih;
    }

    /**
     * Alamat tanpa enkripsi yang masih boleh: server lokal di lab sekolah.
     *
     * <p>Daftar ini sengaja sempit. Domain publik harus https; hanya localhost
     * dan rentang IP privat yang lolos. Data tamu — termasuk nomor KTP — lewat
     * jaringan tanpa enkripsi bisa dibaca siapa pun di WiFi yang sama.
     */
    public static boolean bolehHttp(String alamat) {
        String tanpaSkema = alamat.startsWith("http://") ? alamat.substring(7) : alamat;
        String host = tanpaSkema;
        int titikDua = host.indexOf(':');
        if (titikDua >= 0) host = host.substring(0, titikDua);
        int garisMiring = host.indexOf('/');
        if (garisMiring >= 0) host = host.substring(0, garisMiring);

        if (host.equals("localhost") || host.equals("10.0.2.2")) return true;
        if (host.startsWith("192.168.") || host.startsWith("10.")) return true;

        // 172.16.0.0 - 172.31.255.255
        if (host.startsWith("172.")) {
            String[] bagian = host.split("\\.");
            if (bagian.length < 2) return false;
            try {
                int kedua = Integer.parseInt(bagian[1]);
                return kedua >= 16 && kedua <= 31;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return false;
    }
}
