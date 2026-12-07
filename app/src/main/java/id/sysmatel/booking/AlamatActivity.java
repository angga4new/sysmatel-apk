package id.sysmatel.booking;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Layar pertama: isi alamat hotel.
 *
 * <p>Satu APK dipakai semua pelanggan dan semua kelas praktik, jadi alamatnya
 * tidak boleh dipaku di dalam aplikasi. Yang menyimpan hanya satu alamat;
 * untuk mengganti, tombol "Ganti alamat" ada di dalam layar web.
 *
 * <p>Layar ini dibangun lewat kode, tanpa layout XML: isinya cuma logo, satu
 * kolom, satu tombol. Berkas XML terpisah hanya menambah berkas untuk dirawat
 * tanpa membuatnya lebih mudah dibaca.
 *
 * <p>Seluruh isi diletakkan di tengah layar (`CENTER_VERTICAL`), bukan
 * menempel di atas: di layar HP tinggi, isian yang menempel atas membuat
 * halaman terlihat setengah kosong.
 */
public class AlamatActivity extends Activity {

    /** Diisi `true` saat dibuka dari tombol "Ganti alamat". */
    public static final String EXTRA_UBAH = "ubah";

    private EditText isian;
    private TextView pesan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*
         * `EXTRA_UBAH` dipasang oleh tombol "Ganti alamat" di layar web.
         * Tanpa penanda ini, alamat tersimpan langsung membuka layar web
         * lagi sehingga form tidak pernah muncul. Saat mengubah, form
         * tetap dibuka dan kolomnya diisi alamat yang sedang dipakai —
         * pengelola hotel biasanya hanya ingin membetulkan satu huruf,
         * bukan mengetik ulang seluruh alamat.
         */
        String tersimpan = Alamat.baca(this);
        boolean mengubah = getIntent().getBooleanExtra(EXTRA_UBAH, false);

        if (!tersimpan.isEmpty() && !mengubah) {
            bukaWeb(tersimpan);
            return;
        }

        float skala = getResources().getDisplayMetrics().density;
        int tepi = (int) (skala * 26);
        int lebarIsi = (int) (skala * 340);

        LinearLayout akar = new LinearLayout(this);
        akar.setOrientation(LinearLayout.VERTICAL);
        akar.setGravity(Gravity.CENTER);
        akar.setPadding(tepi, tepi, tepi, tepi);
        akar.setBackgroundColor(Color.parseColor("#fcfcf8"));

        /*
         * Semua isi dibungkus satu kolom selebar 340dp lalu kolom itu yang
         * ditengahkan. Tanpa pembungkus, di tablet isian akan melar selebar
         * layar dan terlihat seperti halaman web yang lupa diatur.
         */
        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_sysmatel);
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams paramLogo = new LinearLayout.LayoutParams(
                (int) (skala * 190), LayoutParams.WRAP_CONTENT);
        paramLogo.bottomMargin = (int) (skala * 22);
        kolom.addView(logo, paramLogo);

        TextView keterangan = new TextView(this);
        keterangan.setText(R.string.alamat_judul);
        keterangan.setTextSize(15f);
        keterangan.setGravity(Gravity.CENTER);
        keterangan.setTextColor(Color.parseColor("#4a4a44"));
        LinearLayout.LayoutParams paramKet = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        paramKet.bottomMargin = (int) (skala * 18);
        kolom.addView(keterangan, paramKet);

        isian = new EditText(this);
        isian.setHint(R.string.alamat_contoh);
        isian.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        isian.setSingleLine(true);
        isian.setTextSize(16f);
        isian.setGravity(Gravity.CENTER);
        isian.setTextColor(Color.parseColor("#14150f"));
        GradientDrawable latarIsian = new GradientDrawable();
        latarIsian.setCornerRadius(skala * 12);
        latarIsian.setColor(Color.WHITE);
        latarIsian.setStroke((int) Math.max(1, skala), Color.parseColor("#e0ded4"));
        isian.setBackground(latarIsian);
        isian.setPadding(tepi / 2, tepi / 3, tepi / 2, tepi / 3);
        if (mengubah) {
            isian.setText(tersimpan);
            isian.setSelection(tersimpan.length());
        }
        kolom.addView(isian, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        TextView bantuan = new TextView(this);
        bantuan.setText(R.string.alamat_bantuan);
        bantuan.setTextSize(12f);
        bantuan.setGravity(Gravity.CENTER);
        bantuan.setTextColor(Color.parseColor("#72726b"));
        LinearLayout.LayoutParams paramBantuan = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        paramBantuan.topMargin = (int) (skala * 12);
        kolom.addView(bantuan, paramBantuan);

        pesan = new TextView(this);
        pesan.setTextSize(13f);
        pesan.setGravity(Gravity.CENTER);
        pesan.setTextColor(Color.parseColor("#b4291f"));
        pesan.setVisibility(View.GONE);
        LinearLayout.LayoutParams paramPesan = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        paramPesan.topMargin = (int) (skala * 10);
        kolom.addView(pesan, paramPesan);

        Button mulai = new Button(this);
        mulai.setText(R.string.alamat_mulai);
        mulai.setAllCaps(false);
        mulai.setTextSize(15f);
        mulai.setTypeface(Typeface.DEFAULT_BOLD);
        mulai.setTextColor(Color.WHITE);
        GradientDrawable latar = new GradientDrawable();
        latar.setCornerRadius(skala * 26);
        latar.setColor(Color.parseColor("#5b6f00"));
        mulai.setBackground(latar);
        mulai.setPadding(tepi, (int) (skala * 13), tepi, (int) (skala * 13));
        mulai.setOnClickListener(v -> mulai());
        LinearLayout.LayoutParams paramMulai = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        paramMulai.topMargin = (int) (skala * 20);
        kolom.addView(mulai, paramMulai);

        LinearLayout pembungkus = new LinearLayout(this);
        pembungkus.setGravity(Gravity.CENTER);
        pembungkus.addView(kolom, new LinearLayout.LayoutParams(lebarIsi, LayoutParams.WRAP_CONTENT));
        akar.addView(pembungkus, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        ScrollView gulir = new ScrollView(this);
        gulir.setFillViewport(true);
        gulir.addView(akar, new ScrollView.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        setContentView(gulir);

        /*
         * Android 15+ menggambar sampai ke balik status bar. Tanpa padding
         * ini logo tertutup jam dan ikon baterai.
         */
        final int tepiAwal = tepi;
        gulir.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getInsets(WindowInsets.Type.statusBars()).top, 0,
                    insets.getInsets(WindowInsets.Type.navigationBars()).bottom);
            akar.setPadding(tepiAwal, tepiAwal, tepiAwal, tepiAwal);
            return insets;
        });
    }

    private void mulai() {
        String alamat = Alamat.rapikan(isian.getText().toString());

        if (alamat.isEmpty()) {
            tampilkanPesan(getString(R.string.alamat_kosong));
            return;
        }

        if (alamat.startsWith("http://") && !Alamat.bolehHttp(alamat)) {
            tampilkanPesan(getString(R.string.alamat_butuh_https));
            return;
        }

        Alamat.simpan(this, alamat);
        bukaWeb(alamat);
    }

    private void tampilkanPesan(String teks) {
        pesan.setText(teks);
        pesan.setVisibility(View.VISIBLE);
    }

    private void bukaWeb(String alamat) {
        Intent niat = new Intent(this, WebActivity.class);
        niat.putExtra(WebActivity.EXTRA_ALAMAT, alamat);
        startActivity(niat);
        finish();
    }
}
