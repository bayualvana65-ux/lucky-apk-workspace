package com.putri;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.speech.tts.TextToSpeech;
import android.view.KeyEvent;
import android.view.View;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private LinearLayout root;
    private TextView title, status, story;
    private TextToSpeech tts;
    private SoundPool soundPool;

    private int walkSound, swordSound;

    private int level = 1;
    private int health = 100;
    private int maxHealth = 100;
    private int gold = 0;
    private int weapon = 1;
    private int potions = 2;

    private int enemyHealth = 0;
    private int enemyMaxHealth = 0;
    private int enemyDamage = 0;

    private int travelSteps = 0;
    private int totalEnemies = 0;

    private boolean fighting = false;
    private boolean gameOver = false;
    private boolean finished = false;

    private String enemyName = "";

    private final Random random = new Random();

    private final String[] locations = {
        "",
        "Hutan Permulaan",
        "Hutan Berkabut",
        "Gua Kegelapan",
        "Lembah Beracun",
        "Jembatan Kematian",
        "Hutan Terlarang",
        "Benteng Kegelapan",
        "Gua Api",
        "Gerbang Kerajaan",
        "Kastil Kegelapan"
    };

    private final String[] enemies = {
        "",
        "Serigala Buas",
        "Beruang Raksasa",
        "Monster Batu",
        "Ular Raksasa",
        "Troll Penghancur",
        "Manusia Serigala",
        "Ksatria Hitam",
        "Naga Api Kecil",
        "Panglima Kegelapan",
        "Raja Naga Kegelapan"
    };

    private final String[] directions = {
        "kiri",
        "kanan",
        "lurus"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initializeAudio();
        initializeSpeech();
        createInterface();
        updateScreen();

        speak("Selamat datang di petualangan penyelamatan putri kerajaan. "
            + "Misi dimulai dari Hutan Permulaan. "
            + "Gunakan tombol kiri, kanan, atau lurus untuk berjalan.");
    }

    // AUDIO GAME

    private void initializeAudio() {

        AudioAttributes attributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build();

        soundPool = new SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build();

        walkSound = soundPool.load(this, R.raw.berjalan, 1);
        swordSound = soundPool.load(this, R.raw.ayunan_pedang1, 1);
    }

    private void playWalk() {
        if (soundPool != null) {
            soundPool.play(walkSound, 1f, 1f, 1, 0, 1f);
        }
    }

    private void playSword() {
        if (soundPool != null) {
            soundPool.play(swordSound, 1f, 1f, 1, 0, 1f);
        }
    }

    // SUARA PANDUAN DAN AKSESIBILITAS

    private void initializeSpeech() {

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("id", "ID"));
                tts.setSpeechRate(0.90f);
            }
        });
    }

    private void speak(String message) {

        if (tts != null) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "game_voice"
            );
        }
    }

    // MEMBUAT TAMPILAN TANPA XML

    private void createInterface() {

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 25, 25, 30);
        root.setBackgroundColor(0xFF151923);

        scroll.addView(root);
        setContentView(scroll);

        title = new TextView(this);
        title.setText("⚔ PENYELAMATAN PUTRI KERAJAAN ⚔");
        title.setTextColor(0xFFFFD700);
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        status = new TextView(this);
        status.setTextColor(0xFFFFFFFF);
        status.setTextSize(17);
        status.setPadding(10, 25, 10, 25);
        root.addView(status);

        story = new TextView(this);
        story.setTextColor(0xFFFFE4B5);
        story.setTextSize(18);
        story.setPadding(10, 20, 10, 20);
        root.addView(story);

        addButton("⬅ BERGERAK KE KIRI", this::moveLeft);
        addButton("⬆ BERGERAK LURUS", this::moveStraight);
        addButton("➡ BERGERAK KE KANAN", this::moveRight);

        addButton("⚔ SERANG MUSUH", this::attack);
        addButton("🧪 MINUM OBAT", this::heal);
        addButton("💰 TOKO PERLENGKAPAN", this::openShop);

        addButton("🔊 BACA INFORMASI", this::readInformation);
        addButton("📖 PETUNJUK PERMAINAN", this::showInstructions);
        addButton("🔄 MULAI ULANG", this::restartGame);
    }

    private void addButton(String text, Runnable action) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setPadding(10, 14, 10, 14);

        button.setContentDescription(text);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        params.setMargins(0, 8, 0, 8);

        root.addView(button, params);

        button.setOnClickListener(v -> {
            if (action != null) {
                action.run();
            }
        });
    }

    // INFORMASI PERMAINAN

    private void updateScreen() {

        status.setText(
            "LEVEL: " + level + " / 10\n\n" +
            "LOKASI: " + locations[level] + "\n\n" +
            "DARAH: " + health + " / " + maxHealth + "\n\n" +
            "KOIN EMAS: " + gold + "\n\n" +
            "PEDANG: LEVEL " + weapon + "\n\n" +
            "OBAT: " + potions + "\n\n" +
            "LANGKAH: " + travelSteps + " / 3\n\n" +
            "MUSUH DIKALAHKAN: " + totalEnemies
        );

        status.setContentDescription(status.getText().toString());

        if (fighting) {
            story.setText(
                "BAHAYA! Kamu sedang menghadapi " + enemyName +
                "\nDarah musuh: " + enemyHealth +
                " dari " + enemyMaxHealth +
                "\nKerahkan kemampuan terbaikmu!"
            );
        }

        story.setContentDescription(story.getText().toString());
    }

    // PERJALANAN

    private void moveLeft() {
        move("kiri");
    }

    private void moveRight() {
        move("kanan");
    }

    private void moveStraight() {
        move("lurus");
    }

    private void move(String direction) {

        if (!canPlay()) return;

        if (fighting) {
            speak("Kamu sedang bertarung. Kalahkan musuh terlebih dahulu.");
            return;
        }

        playWalk();

        travelSteps++;

        String[] obstacles = {
            "akar pohon besar",
            "batu tajam",
            "lubang tersembunyi",
            "ranting berduri",
            "jembatan kayu rapuh",
            "genangan lumpur"
        };

        String obstacle = obstacles[random.nextInt(obstacles.length)];

        int reward = 10 + random.nextInt(21);
        gold += reward;

        String message =
            "Kamu berjalan ke arah " + direction +
            " melewati " + obstacle +
            ". Kamu berhasil melewati rintangan dan memperoleh " +
            reward + " koin emas.";

        story.setText(message);
        speak(message);

        // SETIAP TIGA LANGKAH MUNCUL MUSUH

        if (travelSteps >= 3) {
            startBattle();
        }

        updateScreen();
    }

    // MEMUNCULKAN MUSUH

    private void startBattle() {

        fighting = true;

        enemyName = enemies[level];

        enemyMaxHealth = 45 + (level * 18);
        enemyHealth = enemyMaxHealth;

        enemyDamage = 5 + (level * 3);

        if (level == 10) {
            enemyMaxHealth = 300;
            enemyHealth = 300;
            enemyDamage = 25;
        }

        String message =
            "Waspada! " + enemyName +
            " menghadang perjalananmu. " +
            "Siapkan pedang dan hadapi pertempuran!";

        story.setText(message);
        speak(message);
    }

    // PERTARUNGAN

    private void attack() {

        if (!canPlay()) return;

        if (!fighting) {
            speak("Tidak ada musuh di hadapanmu.");
            return;
        }

        playSword();

        int damage = 12 + (weapon * 9);

        // KELEMAHAN MUSUH MEMUDAHKAN PERTARUNGAN

        if (weapon >= 2 && level <= 3) {
            damage += 12;
        }

        if (weapon >= 3 && level >= 4 && level <= 7) {
            damage += 15;
        }

        if (weapon >= 4 && level >= 8) {
            damage += 20;
        }

        // SERANGAN KRITIS

        if (random.nextInt(100) < 25) {
            damage *= 2;
            speak("SERANGAN KRITIS! Serangan pedangmu sangat kuat!");
        }

        enemyHealth -= damage;

        if (enemyHealth < 0) {
            enemyHealth = 0;
        }

        String message =
            "Kamu mengayunkan pedang dan memberikan " +
            damage + " kerusakan kepada " + enemyName +
            ". Sisa darah musuh " + enemyHealth + ".";

        story.setText(message);
        speak(message);

        if (enemyHealth <= 0) {
            defeatEnemy();
        } else {
            enemyAttack();
        }

        updateScreen();
    }

    // SERANGAN BALASAN MUSUH

    private void enemyAttack() {

        int damage = enemyDamage;

        // PERTAHANAN OTOMATIS

        if (weapon >= 3) {
            damage -= 3;
        }

        damage = Math.max(1, damage);

        health -= damage;

        if (health < 0) health = 0;

        String message =
            enemyName + " menyerang balik! " +
            "Kamu kehilangan " + damage + " darah.";

        speak(message);

        if (health <= 0) {
            gameOver = true;
            fighting = false;

            story.setText(
                "KAMU TELAH DIKALAHKAN!\n" +
                "Perjalanan menyelamatkan putri terhenti."
            );

            speak("Kamu telah dikalahkan. Tekan mulai ulang untuk mencoba lagi.");
        } else {
            story.setText(
                message +
                "\nSisa darahmu: " + health
            );
        }
    }

    // HADIAH SETELAH MENGALAHKAN MUSUH

    private void defeatEnemy() {

        fighting = false;

        int reward = 50 + (level * 20);

        gold += reward;
        totalEnemies++;

        String message =
            "HEBAT! Kamu berhasil mengalahkan " + enemyName +
            ". Kamu mendapatkan " + reward + " koin emas.";

        story.setText(message);
        speak(message);

        travelSteps = 0;

        if (level == 10) {
            finishGame();
        } else {
            level++;

            String next =
                "Selamat! Kamu berhasil menyelesaikan level " +
                (level - 1) + ". Sekarang perjalanan berlanjut menuju " +
                locations[level] + ".";

            story.setText(next);
            speak(next);
        }

        updateScreen();
    }

    // OBAT PEMULIH DARAH

    private void heal() {

        if (!canPlay()) return;

        if (potions <= 0) {
            speak("Obat habis. Silakan membeli obat di toko.");
            return;
        }

        if (health >= maxHealth) {
            speak("Darahmu masih penuh.");
            return;
        }

        potions--;

        health += 40;

        if (health > maxHealth) {
            health = maxHealth;
        }

        story.setText(
            "Kamu meminum ramuan penyembuh. " +
            "Darahmu sekarang " + health + "."
        );

        speak("Ramuan berhasil digunakan. Darahmu pulih.");

        updateScreen();
    }

    // TOKO PERLENGKAPAN

    private void openShop() {

        if (!canPlay()) return;

        speak(
            "Selamat datang di toko perlengkapan. " +
            "Kamu dapat membeli obat atau meningkatkan pedang."
        );

        Button medicine = new Button(this);
        medicine.setText("BELI OBAT - 50 KOIN");
        medicine.setContentDescription("Beli satu obat dengan harga 50 koin");
        root.addView(medicine);

        medicine.setOnClickListener(v -> {

            if (gold >= 50) {
                gold -= 50;
                potions++;

                speak("Pembelian berhasil. Kamu mendapatkan satu obat.");
            } else {
                speak("Koin emas tidak mencukupi.");
            }

            updateScreen();
        });

        Button upgrade = new Button(this);
        upgrade.setText("TINGKATKAN PEDANG - 100 KOIN");
        upgrade.setContentDescription("Tingkatkan pedang dengan harga 100 koin");
        root.addView(upgrade);

        upgrade.setOnClickListener(v -> {

            if (weapon >= 5) {
                speak("Pedangmu sudah mencapai tingkat maksimal.");
            } else if (gold >= 100) {
                gold -= 100;
                weapon++;

                speak(
                    "Pedang berhasil ditingkatkan menjadi level " +
                    weapon + ". Seranganmu semakin kuat."
                );
            } else {
                speak("Koin emas tidak mencukupi.");
            }

            updateScreen();
        });

        Button close = new Button(this);
        close.setText("TUTUP TOKO");
        root.addView(close);

        close.setOnClickListener(v -> {
            root.removeView(medicine);
            root.removeView(upgrade);
            root.removeView(close);
            speak("Toko ditutup. Selamat melanjutkan petualangan.");
        });
    }

    // INFORMASI DAN PETUNJUK

    private void readInformation() {

        String information =
            "Level " + level +
            ". Lokasi " + locations[level] +
            ". Darah " + health +
            ". Koin emas " + gold +
            ". Jumlah obat " + potions +
            ". Tingkat pedang " + weapon +
            (fighting
                ? ". Musuh yang dihadapi " + enemyName +
                  ". Darah musuh " + enemyHealth
                : ". Tidak sedang bertarung.");

        speak(information);
    }

    private void showInstructions() {

        String instruction =
            "Petunjuk permainan. " +
            "Gunakan tombol kiri, kanan, dan lurus untuk berjalan. " +
            "Setiap perjalanan memberikan koin emas. " +
            "Setelah tiga langkah kamu akan menghadapi musuh. " +
            "Tekan serang untuk mengayunkan pedang. " +
            "Gunakan obat untuk memulihkan darah. " +
            "Kunjungi toko untuk membeli obat dan meningkatkan senjata. " +
            "Selesaikan sepuluh level untuk menyelamatkan putri kerajaan.";

        speak(instruction);

        story.setText(instruction);
    }

    // MENYELESAIKAN GAME

    private void finishGame() {

        finished = true;
        fighting = false;

        String message =
            "SELAMAT! KAMU BERHASIL MENAKLUKKAN RAJA NAGA! " +
            "Putri kerajaan berhasil diselamatkan. " +
            "Kerajaan kegelapan telah dikalahkan. " +
            "Kamu adalah pahlawan kerajaan!";

        story.setText(message);
        speak(message);
    }

    // CEK KONDISI PERMAINAN

    private boolean canPlay() {

        if (gameOver) {
            speak("Permainan telah berakhir. Silakan mulai ulang.");
            return false;
        }

        if (finished) {
            speak("Kamu sudah berhasil menyelamatkan putri kerajaan.");
            return false;
        }

        return true;
    }

    // MEMULAI ULANG

    private void restartGame() {

        level = 1;
        health = 100;
        maxHealth = 100;
        gold = 0;
        weapon = 1;
        potions = 2;

        enemyHealth = 0;
        travelSteps = 0;
        totalEnemies = 0;

        fighting = false;
        gameOver = false;
        finished = false;

        story.setText(
            "Petualangan baru dimulai. " +
            "Putri kerajaan harus segera diselamatkan!"
        );

        updateScreen();
        speak("Permainan dimulai kembali. Selamat berpetualang!");
    }

    // PINTASAN KEYBOARD

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {

        if (event.getAction() == KeyEvent.ACTION_DOWN) {

            switch (event.getKeyCode()) {

                case KeyEvent.KEYCODE_DPAD_LEFT:
                    moveLeft();
                    return true;

                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    moveRight();
                    return true;

                case KeyEvent.KEYCODE_DPAD_UP:
                    moveStraight();
                    return true;

                case KeyEvent.KEYCODE_SPACE:
                    attack();
                    return true;

                case KeyEvent.KEYCODE_H:
                    heal();
                    return true;

                case KeyEvent.KEYCODE_S:
                    readInformation();
                    return true;

                case KeyEvent.KEYCODE_T:
                    openShop();
                    return true;

                case KeyEvent.KEYCODE_ENTER:
                    showInstructions();
                    return true;
            }
        }

        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onDestroy() {

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        if (soundPool != null) {
            soundPool.release();
        }

        super.onDestroy();
    }
}
