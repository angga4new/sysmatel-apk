package id.sysmatel.booking;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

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

    /** Kembali berarti mundur satu halaman web, bukan menutup aplikasi. */
    @Override
    public void onBackPressed() {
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
    }
}
