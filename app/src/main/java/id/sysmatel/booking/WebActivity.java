package id.sysmatel.booking;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * Layar web: seluruh aplikasi hotel berjalan di dalam WebView.
 *
 * <p>Tidak ada logika hotel di sini. Semua fitur — ketersediaan kamar, tarif,
 * form pemesanan — datang dari server, jadi siswa yang memakai APK versi lama
 * tetap mendapat perbaikan terbaru tanpa membangun ulang APK.
 *
 * <p>Bilangan pengaman: alamat wajib https (kecuali IP lokal, lihat
 * {@link Alamat#bolehHttp}). Tanpa itu, data tamu di WiFi sekolah bisa dibaca
 * siapa pun yang memasang penyadap paket.
 */
public class WebActivity extends Activity {

    public static final String EXTRA_ALAMAT = "alamat";

    private WebView web;
    private ProgressBar progres;

    /**
     * Kotak "tidak ada sambungan" yang menggantikan layar error bawaan Chrome.
     *
     * <p>Layar bawaan Chrome menampilkan "ERR_INTERNET_DISCONNECTED" dan tombol
     * bahasa Inggris. Di lab sekolah WiFi-nya sering putus; pesan seperti itu
     * membuat siswa mengira aplikasinya rusak.
     */
    private View mati;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String alamat = getIntent().getStringExtra(EXTRA_ALAMAT);
        if (alamat == null || alamat.isEmpty()) alamat = Alamat.baca(this);
        if (alamat == null || alamat.isEmpty()) {
            finish();
            return;
        }
        final String alamatAwal = alamat;

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setLoadWithOverviewMode(true);
        web.getSettings().setUseWideViewPort(true);
        web.getSettings().setSupportZoom(false);
        web.setWebViewClient(new Klien());
        web.setBackgroundColor(Color.WHITE);

        progres = new ProgressBar(this);
        progres.setVisibility(View.GONE);

        mati = buatLayarMati();

        Button ganti = new Button(this);
        ganti.setText(R.string.ganti_alamat);
        ganti.setAllCaps(false);
        ganti.setTextSize(12f);
        ganti.setBackgroundColor(Color.parseColor("#f0efe8"));
        ganti.setTextColor(Color.parseColor("#4a4a44"));
        ganti.setOnClickListener(v -> {
            Intent ke = new Intent(WebActivity.this, AlamatActivity.class);
            ke.putExtra(AlamatActivity.EXTRA_UBAH, true);
            startActivity(ke);
            finish();
        });

        /*
         * Bilah tipis di atas berisi tombol ganti alamat. Ada di setiap layar
         * karena kalau alamat salah ketik, satu-satunya jalan keluar adalah
         * membersihkan data aplikasi — terlalu berat untuk kesalahan sepele.
         */
        LinearLayout bilah = new LinearLayout(this);
        bilah.setOrientation(LinearLayout.HORIZONTAL);
        bilah.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        bilah.setBackgroundColor(Color.parseColor("#f0efe8"));
        bilah.addView(ganti);

        LinearLayout akar = new LinearLayout(this);
        akar.setOrientation(LinearLayout.VERTICAL);
        akar.addView(bilah, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        akar.addView(web, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout bingkai = new FrameLayout(this);
        bingkai.addView(akar);
        // Progres melayang di tengah layar, bukan mendorong isi.
        bingkai.addView(progres, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        bingkai.addView(mati, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        setContentView(bingkai);

        /*
         * Android 15+ memaksa aplikasi menggambar sampai ke balik status bar
         * (edge-to-edge). Tanpa padding ini, bilah "Ganti alamat" tertutup
         * jam dan ikon baterai sehingga tombolnya tidak bisa ditekan.
         */
        akar.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(
                    0,
                    insets.getInsets(WindowInsets.Type.statusBars()).top,
                    0,
                    /*
                     * Tombol navigasi Android juga melayang di atas aplikasi.
                     * Tanpa padding bawah, tautan terakhir di halaman web
                     * tertutup tombol segitiga/lingkaran/kotak.
                     */
                    insets.getInsets(WindowInsets.Type.navigationBars()).bottom);
            return insets;
        });

        web.loadUrl(alamatAwal);
    }

    /** Kotak ajakan mencoba lagi. Disembunyikan sampai jaringan benar-benar gagal. */
    private View buatLayarMati() {
        int tepi = (int) (getResources().getDisplayMetrics().density * 28);

        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER);
        kotak.setPadding(tepi, tepi, tepi, tepi);
        kotak.setBackgroundColor(Color.parseColor("#fcfcf8"));
        kotak.setVisibility(View.GONE);

        TextView judul = new TextView(this);
        judul.setText(R.string.mati_judul);
        judul.setTextSize(19f);
        judul.setGravity(Gravity.CENTER);
        judul.setTextColor(Color.parseColor("#14150f"));
        kotak.addView(judul);

        TextView isi = new TextView(this);
        isi.setText(R.string.mati_isi);
        isi.setTextSize(14f);
        isi.setGravity(Gravity.CENTER);
        isi.setTextColor(Color.parseColor("#4a4a44"));
        isi.setPadding(0, tepi / 3, 0, 0);
        kotak.addView(isi);

        TextView alamat = new TextView(this);
        alamat.setText(Alamat.baca(this));
        alamat.setTextSize(12f);
        alamat.setGravity(Gravity.CENTER);
        alamat.setTextColor(Color.parseColor("#72726b"));
        alamat.setPadding(0, tepi / 2, 0, 0);
        kotak.addView(alamat);

        Button coba = new Button(this);
        coba.setText(R.string.mati_coba);
        coba.setAllCaps(false);
        coba.setTextSize(15f);
        coba.setBackgroundColor(Color.parseColor("#5b6f00"));
        coba.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = tepi;
        coba.setOnClickListener(v -> {
            mati.setVisibility(View.GONE);
            web.loadUrl(Alamat.baca(WebActivity.this));
        });
        kotak.addView(coba, lp);

        return kotak;
    }

    /** Kembali berarti mundur satu halaman web, bukan menutup aplikasi. */
    @Override
    public void onBackPressed() {
        if (mati != null && mati.getVisibility() == View.VISIBLE) {
            mati.setVisibility(View.GONE);
            return;
        }
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private class Klien extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri tujuan = request.getUrl();

            /*
             * Tautan di luar situs hotel (WhatsApp, telepon, peta) dibuka di
             * aplikasi yang tepat, bukan di dalam WebView yang tidak bisa
             * menanganinya.
             */
            String asal = Uri.parse(Alamat.baca(WebActivity.this)).getHost();
            if (tujuan.getHost() != null && !tujuan.getHost().equals(asal)) {
                startActivity(new Intent(Intent.ACTION_VIEW, tujuan));
                return true;
            }
            return false;
        }

        @Override
        public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
            progres.setVisibility(View.VISIBLE);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            progres.setVisibility(View.GONE);
        }

        /**
         * Hanya galat pada permintaan halaman utama yang memunculkan layar
         * mati. Gambar atau skrip yang gagal dimuat tidak boleh menutupi
         * halaman yang sebenarnya sudah terbuka.
         */
        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                progres.setVisibility(View.GONE);
                mati.setVisibility(View.VISIBLE);
            }
        }
    }
}
