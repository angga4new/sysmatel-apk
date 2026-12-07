package id.sysmatel.booking;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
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
 * <p>Layar ini dibangun lewat kode, tanpa layout XML: isinya cuma judul, satu
 * kolom, satu tombol. Berkas XML terpisah hanya menambah berkas untuk dirawat
 * tanpa membuatnya lebih mudah dibaca.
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

        int tepi = (int) (getResources().getDisplayMetrics().density * 24);

        LinearLayout akar = new LinearLayout(this);
        akar.setOrientation(LinearLayout.VERTICAL);
        akar.setGravity(Gravity.CENTER_VERTICAL);
        akar.setPadding(tepi, tepi, tepi, tepi);
        akar.setBackgroundColor(Color.parseColor("#fcfcf8"));

        TextView judul = new TextView(this);
        judul.setText(R.string.app_name);
        judul.setTextSize(26f);
        judul.setTextColor(Color.parseColor("#14150f"));
        akar.addView(judul);

        TextView keterangan = new TextView(this);
        keterangan.setText(R.string.alamat_judul);
        keterangan.setTextSize(15f);
        keterangan.setPadding(0, tepi / 2, 0, tepi / 2);
        keterangan.setTextColor(Color.parseColor("#4a4a44"));
        akar.addView(keterangan);

        isian = new EditText(this);
        isian.setHint(R.string.alamat_contoh);
        isian.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        isian.setSingleLine(true);
        isian.setTextColor(Color.parseColor("#14150f"));
        if (mengubah) {
            isian.setText(tersimpan);
            isian.setSelection(tersimpan.length());
        }
        akar.addView(isian, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        TextView bantuan = new TextView(this);
        bantuan.setText(R.string.alamat_bantuan);
        bantuan.setTextSize(12f);
        bantuan.setPadding(0, tepi / 2, 0, tepi / 2);
        bantuan.setTextColor(Color.parseColor("#72726b"));
        akar.addView(bantuan);

        pesan = new TextView(this);
        pesan.setTextSize(13f);
        pesan.setPadding(0, tepi / 3, 0, tepi / 3);
        pesan.setTextColor(Color.parseColor("#b4291f"));
        pesan.setVisibility(View.GONE);
        akar.addView(pesan);

        Button mulai = new Button(this);
        mulai.setText(R.string.alamat_mulai);
        mulai.setAllCaps(false);
        mulai.setTextSize(15f);
        mulai.setTextColor(Color.WHITE);
        GradientDrawable latar = new GradientDrawable();
        latar.setCornerRadius(getResources().getDisplayMetrics().density * 24);
        latar.setColor(Color.parseColor("#5b6f00"));
        mulai.setBackground(latar);
        mulai.setPadding(tepi, tepi / 2, tepi, tepi / 2);
        mulai.setOnClickListener(v -> mulai());
        LinearLayout.LayoutParams paramMulai =
                new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        paramMulai.topMargin = tepi / 2;
        akar.addView(mulai, paramMulai);

        ScrollView gulir = new ScrollView(this);
        gulir.addView(akar);
        setContentView(gulir);

        /*
         * Android 15+ menggambar sampai ke balik status bar. Tanpa padding
         * ini judul aplikasi tertutup jam dan ikon baterai.
         */
        final int tepiAwal = tepi;
        gulir.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getInsets(WindowInsets.Type.statusBars()).top, 0, 0);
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
