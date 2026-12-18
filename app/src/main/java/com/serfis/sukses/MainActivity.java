package com.serfis.sukses;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout mainLayout;
    TextView uangText, skorText, statusText;
    
    int uang = 100000;
    int skor = 0;

    String[] kerusakan = {
        "Mesin motor rusak",
        "Ban motor bocor",
        "Rem motor bermasalah",
        "Oli motor habis",
        "Aki motor lemah"
    };

    int[] harga = {
        50000,
        20000,
        30000,
        25000,
        40000
    };

    int index = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tampilkanMenu();
    }

    void tampilkanMenu() {

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(25, 25, 25, 25);
        mainLayout.setBackgroundColor(Color.rgb(25, 30, 38));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(mainLayout);

        setContentView(scroll);

        TextView judul = new TextView(this);
        judul.setText("🏍 BENGKEL MOTOR");
        judul.setTextSize(27);
        judul.setTextColor(Color.WHITE);
        judul.setGravity(Gravity.CENTER);
        judul.setPadding(10, 30, 10, 30);
        mainLayout.addView(judul);

        TextView deskripsi = new TextView(this);
        deskripsi.setText("Selamat datang di bengkel motor!\nJadilah mekanik profesional.");
        deskripsi.setTextColor(Color.LTGRAY);
        deskripsi.setTextSize(16);
        deskripsi.setGravity(Gravity.CENTER);
        mainLayout.addView(deskripsi);

        uangText = buatText("💰 Uang: Rp " + uang);
        skorText = buatText("⭐ Reputasi: " + skor);

        mainLayout.addView(uangText);
        mainLayout.addView(skorText);

        tambahTombol("🔧 MULAI BEKERJA", v -> tampilkanPelanggan());

        tambahTombol("ℹ TENTANG GAME", v -> {
            new AlertDialog.Builder(this)
                .setTitle("Tentang Game")
                .setMessage("Game simulasi bengkel motor.\nPerbaiki motor pelanggan dan kumpulkan uang!")
                .setPositiveButton("OK", null)
                .show();
        });
    }

    void tampilkanPelanggan() {

        mainLayout.removeAllViews();

        TextView judul = buatText("🏍 PELANGGAN DATANG");
        mainLayout.addView(judul);

        statusText = buatText("Motor pelanggan membutuhkan perbaikan!");
        mainLayout.addView(statusText);

        if (index >= kerusakan.length) {
            index = 0;
        }

        TextView masalah = buatText(
            "Kerusakan: " + kerusakan[index] +
            "\nBiaya servis: Rp " + harga[index]
        );

        mainLayout.addView(masalah);

        tambahTombol("🔧 PERBAIKI MOTOR", v -> perbaikiMotor());

        tambahTombol("⬅ KEMBALI", v -> tampilkanMenu());
    }

    void perbaikiMotor() {

        int biaya = harga[index];

        if (uang < 10000) {
            new AlertDialog.Builder(this)
                .setTitle("Uang tidak cukup")
                .setMessage("Kamu tidak memiliki cukup uang untuk membeli perlengkapan servis.")
                .setPositiveButton("OK", null)
                .show();
            return;
        }

        uang += biaya;
        skor += 10;

        new AlertDialog.Builder(this)
            .setTitle("Servis Berhasil!")
            .setMessage(
                "Motor berhasil diperbaiki!\n\n" +
                "Pendapatan: Rp " + biaya +
                "\nReputasi: +10"
            )
            .setPositiveButton("Lanjut", (dialog, which) -> {
                index++;
                tampilkanPelanggan();
            })
            .show();
    }

    TextView buatText(String text) {

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(18);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(15, 25, 15, 25);

        return tv;
    }

    void tambahTombol(String text, View.OnClickListener listener) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(255, 152, 0)
            )
        );

        button.setTextColor(Color.BLACK);
        button.setPadding(10, 15, 10, 15);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2
            );

        params.setMargins(5, 12, 5, 12);

        mainLayout.addView(button, params);

        button.setOnClickListener(listener);
    }
}