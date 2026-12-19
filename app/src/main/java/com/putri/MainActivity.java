package com.putri;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.speech.tts.TextToSpeech;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    LinearLayout root, panel, controls;
    TextView title, story, status;
    TextToSpeech tts;

    MediaPlayer background;
    MediaPlayer effect;

    Random random = new Random();

    int level = 1;
    int hp = 100;
    int maxHp = 100;
    int coins = 0;
    int weapon = 10;
    int potions = 2;
    int enemyHp = 0;
    int enemyDamage = 0;
    int steps = 0;
    int difficulty = 1;

    boolean fighting = false;
    boolean gameStarted = false;
    boolean finished = false;

    String enemy = "";
    String location = "";

    String[] locations = {
        "Hutan Terlarang",
        "Gua Kegelapan",
        "Pegunungan Es",
        "Sungai Naga",
        "Lembah Monster",
        "Hutan Tengkorak",
        "Benteng Bayangan",
        "Gunung Api",
        "Gerbang Kegelapan",
        "Kastil Raja Kegelapan"
    };

    String[] enemies = {
        "Serigala Buas",
        "Beruang Raksasa",
        "Monster Gua",
        "Troll Pegunungan",
        "Ular Raksasa",
        "Ksatria Kegelapan",
        "Raksasa Bayangan",
        "Naga Api",
        "Jenderal Kegelapan",
        "Raja Naga Kegelapan"
    };

    String[] backgrounds = {
        "hutan.mp3",
        "goa.mp3",
        "pegunungan.mp3",
        "sungai.mp3",
        "goa.mp3",
        "hutan.mp3",
        "kastil.mp3",
        "naga.mp3",
        "kastil.mp3",
        "kastil.mp3"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN
        );

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("id", "ID"));
                tts.setSpeechRate(0.90f);
            }
        });

        createInterface();
        openingStory();
    }

    void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(12, 15, 24));
        root.setPadding(15, 15, 15, 15);

        setContentView(root);

        title = new TextView(this);
        title.setText("⚔ PETUALANGAN KERAJAAN ⚔");
        title.setTextSize(23);
        title.setTextColor(Color.YELLOW);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(5, 15, 5, 15);

        root.addView(title);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setPadding(10, 10, 10, 10);
        status.setContentDescription("Informasi kesehatan, koin dan level");

        root.addView(status);

        ScrollView scroll = new ScrollView(this);

        story = new TextView(this);
        story.setTextColor(Color.WHITE);
        story.setTextSize(19);
        story.setLineSpacing(8, 1.1f);
        story.setPadding(15, 20, 15, 20);
        story.setGravity(Gravity.CENTER_VERTICAL);
        story.setFocusable(true);

        scroll.addView(story);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setPadding(0, 5, 0, 5);

        root.addView(controls);

        refreshStatus();
    }

    Button addButton(String text, String description,
                     Runnable action) {

        Button b = new Button(this);

        b.setText(text);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(50, 65, 95)
            )
        );

        b.setContentDescription(description);

        b.setOnClickListener(v -> {
            if (action != null) action.run();
        });

        controls.addView(b, new LinearLayout.LayoutParams(
            -1, -2
        ));

        b.setPadding(10, 12, 10, 12);

        return b;
    }

    void clearButtons() {
        controls.removeAllViews();
    }

    void speak(String text) {

        if (tts != null) {
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "game_voice"
            );
        }
    }

    void show(String text) {

        story.setText(text);
        story.setContentDescription(text);

        story.sendAccessibilityEvent(
            AccessibilityEvent.TYPE_VIEW_FOCUSED
        );

        speak(text);
    }

    void refreshStatus() {

        status.setText(
            "LEVEL: " + level +
            " | DARAH: " + hp + "/" + maxHp +
            " | KOIN: " + coins +
            " | PEDANG: " + weapon +
            " | RAMUAN: " + potions
        );

        status.setContentDescription(
            "Level " + level +
            ". Darah " + hp +
            " dari " + maxHp +
            ". Koin emas " + coins +
            ". Kekuatan senjata " + weapon +
            ". Ramuan " + potions
        );
    }

    // AUDIO

    void playSound(String file, boolean loop) {

        stopBackground();

        try {

            AssetFileDescriptor afd =
                getAssets().openFd(file);

            background = new MediaPlayer();

            background.setDataSource(
                afd.getFileDescriptor(),
                afd.getStartOffset(),
                afd.getLength()
            );

            afd.close();

            background.setLooping(loop);
            background.setVolume(0.65f, 0.65f);
            background.prepare();
            background.start();

        } catch (Exception e) {
            // Game tetap berjalan tanpa audio.
        }
    }

    void stopBackground() {

        if (background != null) {
            try {
                background.stop();
                background.release();
            } catch (Exception e) {}

            background = null;
        }
    }

    void soundEffect(String file) {

        try {

            AssetFileDescriptor afd =
                getAssets().openFd(file);

            MediaPlayer mp = new MediaPlayer();

            mp.setDataSource(
                afd.getFileDescriptor(),
                afd.getStartOffset(),
                afd.getLength()
            );

            afd.close();

            mp.setOnCompletionListener(player -> {
                player.release();
            });

            mp.prepare();
            mp.start();

        } catch (Exception e) {
            // Efek audio opsional.
        }
    }

    // ADEGAN PEMBUKAAN

    void openingStory() {

        clearButtons();

        playSound("kastil.mp3", true);

        show(
            "PROLOG: MALAM KERAJAAN CAHAYA\n\n" +

            "Malam itu, kerajaan sedang mengadakan pesta " +
            "untuk merayakan kedamaian.\n\n" +

            "Tiba-tiba langit berubah menjadi hitam. " +
            "Petir menyambar menara kerajaan.\n\n" +

            "Raja Kegelapan: HAHAHA! " +
            "Malam ini kerajaan kalian akan menjadi milikku!\n\n" +

            "Putri: Tolong! Ayah! Tolong selamatkan aku!\n\n" +

            "Raja Cahaya: PENGAWAL! LINDUNGI PUTRI!\n\n" +

            "Raja Kegelapan: Terlambat! " +
            "Putrimu sekarang menjadi tawanan kerajaan kegelapan!\n\n" +

            "Sebuah portal hitam terbuka. " +
            "Sang putri dibawa menuju kastil kegelapan.\n\n" +

            "Raja Cahaya: Wahai kesatria pemberani! " +
            "Aku memohon kepadamu. Selamatkan putriku! " +
            "Bawalah kembali kedamaian kerajaan ini!\n\n" +

            "PETUALANGANMU DIMULAI..."
        );

        addButton("MULAI PETUALANGAN",
            "Mulai permainan petualangan",
            this::difficultyMenu);
    }

    // TINGKAT KESULITAN

    void difficultyMenu() {

        clearButtons();

        show(
            "PILIH TINGKAT KESULITAN\n\n" +
            "1. MUDAH: Musuh lebih lemah.\n" +
            "2. NORMAL: Pertarungan seimbang.\n" +
            "3. SULIT: Musuh lebih kuat dan ganas."
        );

        addButton("MUDAH", "Kesulitan mudah", () -> {
            difficulty = 1;
            startGame();
        });

        addButton("NORMAL", "Kesulitan normal", () -> {
            difficulty = 2;
            startGame();
        });

        addButton("SULIT", "Kesulitan sulit", () -> {
            difficulty = 3;
            startGame();
        });
    }

    void startGame() {

        level = 1;
        hp = 100;
        maxHp = 100;
        coins = 0;
        weapon = 10;
        potions = 2;
        steps = 0;

        gameStarted = true;
        finished = false;
        fighting = false;

        refreshStatus();

        travel();
    }

    // SISTEM PERJALANAN

    void travel() {

        if (hp <= 0) {
            gameOver();
            return;
        }

        if (level > 10) {
            victory();
            return;
        }

        fighting = false;
        location = locations[level - 1];

        playSound(backgrounds[level - 1], true);

        clearButtons();

        show(
            "LEVEL " + level + " DARI 10\n\n" +
            "LOKASI: " + location + "\n\n" +

            "Kamu sedang melakukan perjalanan " +
            "menuju kerajaan kegelapan.\n\n" +

            "Di hadapanmu terdapat tiga jalur perjalanan.\n\n" +

            "Pilih arah kiri, kanan, atau lurus.\n\n" +

            "Berhati-hatilah! Setiap jalur memiliki " +
            "rintangan, harta karun, dan musuh."
        );

        addButton("⬅ KIRI",
            "Tekan untuk berjalan ke arah kiri",
            () -> move("kiri"));

        addButton("⬆ LURUS",
            "Tekan untuk berjalan lurus",
            () -> move("lurus"));

        addButton("➡ KANAN",
            "Tekan untuk berjalan ke arah kanan",
            () -> move("kanan"));

        addButton("STATUS",
            "Bacakan status karakter",
            () -> speak(
                "Darah " + hp +
                ". Koin " + coins +
                ". Level " + level
            ));

        addButton("TAS DAN TOKO",
            "Buka toko dan persediaan",
            this::shop);
    }

    void move(String direction) {

        if (fighting || finished) return;

        steps++;

        soundEffect("berjalan.mp3");

        int chance = random.nextInt(100);

        show(
            "Kamu berjalan ke arah " + direction +
            " melewati " + location + ".\n\n" +
            "Kamu mendengar suara langkah kaki..."
        );

        if (chance < 35) {
            treasure();
        }

        else if (chance < 70) {
            encounter();
            return;
        }

        else {
            hp -= 5 * difficulty;

            if (hp < 0) hp = 0;

            show(
                "AWAS! Kamu terkena jebakan!\n\n" +
                "Darah berkurang.\n" +
                "Sisa darah: " + hp
            );
        }

        refreshStatus();

        if (hp <= 0) {
            gameOver();
            return;
        }

        if (steps >= 3) {
            level++;
            steps = 0;

            if (level > 10) {
                victory();
            } else {
                levelCompleted();
            }

            return;
        }

        addButton("LANJUTKAN PERJALANAN",
            "Lanjutkan perjalanan",
            this::travel);

        addButton("BELI OBAT",
            "Buka toko obat",
            this::shop);
    }

    void treasure() {

        int reward = 10 + random.nextInt(31);

        coins += reward;

        show(
            "SELAMAT!\n\n" +
            "Kamu berhasil melewati rintangan.\n\n" +
            "Kamu menemukan peti harta karun!\n\n" +
            "Koin emas diperoleh: " + reward +
            "\n\nTotal koin: " + coins
        );

        refreshStatus();
    }

    // MUSUH

    void encounter() {

        fighting = true;

        enemy = enemies[level - 1];

        enemyHp = (30 + level * 12) * difficulty;
        enemyDamage = (5 + level * 2) * difficulty;

        playSound(backgrounds[level - 1], true);

        if (level == 10) {
            enemyHp *= 2;
            enemyDamage *= 2;
        }

        show(
            "BAHAYA! MUSUH MUNCUL!\n\n" +
            "Di hadapanmu berdiri " + enemy + "!\n\n" +
            "Darah musuh: " + enemyHp +
            "\nKekuatan serangan musuh: " + enemyDamage +
            "\n\nBersiaplah untuk bertarung!"
        );

        combatMenu();
    }

    void combatMenu() {

        clearButtons();

        if (!fighting) return;

        addButton("⚔ SERANG DENGAN PEDANG",
            "Serang musuh menggunakan pedang",
            this::attack);

        addButton("🛡 BERTAHAN",
            "Bertahan untuk mengurangi serangan musuh",
            this::defend);

        addButton("🧪 MINUM RAMUAN",
            "Minum ramuan untuk memulihkan darah",
            this::heal);

        addButton("STATUS PERTARUNGAN",
            "Bacakan darah dan kekuatan musuh",
            () -> speak(
                "Darah kamu " + hp +
                ". Darah musuh " + enemyHp
            ));
    }

    void attack() {

        if (!fighting) return;

        soundEffect("ayunan_pedang1.mp3");

        int damage = weapon + random.nextInt(12);

        enemyHp -= damage;

        if (enemyHp <= 0) {

            winEnemy();
            return;
        }

        hp -= enemyDamage;

        if (hp <= 0) {
            hp = 0;
            refreshStatus();
            gameOver();
            return;
        }

        refreshStatus();

        show(
            "KAMU MENYERANG!\n\n" +
            "Pedang mengenai " + enemy + ".\n" +
            "Kerusakan: " + damage +
            "\n\nDarah musuh tersisa: " + enemyHp +
            "\nMusuh membalas serangan!\n" +
            "Darah kamu tersisa: " + hp
        );

        combatMenu();
    }

    void defend() {

        if (!fighting) return;

        int damage = Math.max(1, enemyDamage / 3);

        hp -= damage;

        if (hp <= 0) {
            hp = 0;
            gameOver();
            return;
        }

        refreshStatus();

        show(
            "Kamu mengangkat perisai!\n\n" +
            "Serangan musuh berhasil dikurangi.\n" +
            "Darah berkurang hanya " + damage +
            ".\n\nMusuh masih memiliki " + enemyHp +
            " darah."
        );

        combatMenu();
    }

    void heal() {

        if (!fighting) {
            shop();
            return;
        }

        if (potions <= 0) {

            show(
                "Ramuan habis!\n" +
                "Kamu harus membeli ramuan di toko."
            );

            combatMenu();
            return;
        }

        if (hp >= maxHp) {

            show("Darahmu masih penuh.");

            combatMenu();
            return;
        }

        potions--;

        hp = Math.min(maxHp, hp + 40);

        hp -= enemyDamage;

        if (hp <= 0) {
            hp = 0;
            gameOver();
            return;
        }

        refreshStatus();

        show(
            "Kamu meminum ramuan penyembuh.\n\n" +
            "Darah berhasil dipulihkan.\n" +
            "Sisa darah: " + hp +
            "\nRamuan tersisa: " + potions
        );

        combatMenu();
    }

    void winEnemy() {

        fighting = false;

        int reward = 20 + (level * 10);

        coins += reward;

        hp = Math.min(maxHp, hp + 10);

        refreshStatus();

        soundEffect("menang.mp3");

        show(
            "KEMENANGAN!\n\n" +
            "Kamu berhasil mengalahkan " + enemy + "!\n\n" +
            "Koin emas diperoleh: " + reward +
            "\nBonus darah: 10\n\n" +
            "Kamu semakin dekat dengan sang putri!"
        );

        clearButtons();

        addButton("LANJUTKAN",
            "Lanjutkan petualangan",
            () -> {
                steps++;

                if (steps >= 3) {
                    steps = 0;
                    level++;
                    levelCompleted();
                } else {
                    travel();
                }
            });

        addButton("TOKO",
            "Buka toko perlengkapan",
            this::shop);
    }

    // TOKO PERLENGKAPAN

    void shop() {

        clearButtons();

        show(
            "TOKO PERLENGKAPAN PETUALANG\n\n" +
            "Koin emas: " + coins +
            "\nDarah: " + hp +
            "\nKekuatan pedang: " + weapon +
            "\nRamuan: " + potions +
            "\n\nPilih barang yang ingin dibeli."
        );

        addButton("BELI RAMUAN - 20 KOIN",
            "Beli satu ramuan seharga 20 koin",
            () -> {

                if (coins >= 20) {
                    coins -= 20;
                    potions++;
                    refreshStatus();
                    show("Ramuan berhasil dibeli!");
                } else {
                    show("Koin tidak mencukupi.");
                }

                shopButtons();
            });

        addButton("BELI PEDANG BESI - 50 KOIN",
            "Beli peningkatan pedang seharga 50 koin",
            () -> {

                if (coins >= 50) {
                    coins -= 50;
                    weapon += 8;
                    refreshStatus();
                    show("Pedang besi berhasil dibeli. Serangan meningkat!");
                } else {
                    show("Koin tidak mencukupi.");
                }

                shopButtons();
            });

        addButton("BELI PEDANG API - 100 KOIN",
            "Beli pedang api seharga 100 koin",
            () -> {

                if (coins >= 100) {
                    coins -= 100;
                    weapon += 20;
                    refreshStatus();
                    show("PEDANG API BERHASIL DIBELI!");
                } else {
                    show("Koin tidak mencukupi.");
                }

                shopButtons();
            });

        addButton("BELI RAMUAN DARAH BESAR - 40 KOIN",
            "Beli ramuan besar untuk memulihkan darah",
            () -> {

                if (coins >= 40) {
                    coins -= 40;
                    hp = Math.min(maxHp, hp + 60);
                    refreshStatus();
                    show("Darah berhasil dipulihkan sebanyak 60 poin.");
                } else {
                    show("Koin tidak mencukupi.");
                }

                shopButtons();
            });

        addButton("KEMBALI",
            "Kembali ke permainan",
            this::travel);
    }

    void shopButtons() {
        shop();
    }

    // PENYELESAIAN LEVEL

    void levelCompleted() {

        clearButtons();

        if (level > 10) {
            victory();
            return;
        }

        playSound(backgrounds[level - 1], true);

        show(
            "LEVEL BERHASIL DISELESAIKAN!\n\n" +
            "Kamu berhasil melewati " +
            locations[level - 2] + ".\n\n" +
            "Perjalanan selanjutnya menuju " +
            locations[level - 1] + ".\n\n" +
            "Persiapkan dirimu. Musuh berikutnya " +
            "akan lebih kuat!"
        );

        addButton("MASUK LEVEL " + level,
            "Masuk ke level berikutnya",
            this::travel);

        addButton("BELI PERLENGKAPAN",
            "Buka toko sebelum melanjutkan",
            this::shop);
    }

    // KALAH

    void gameOver() {

        fighting = false;
        finished = true;

        stopBackground();

        clearButtons();

        show(
            "PETUALANGAN BERAKHIR...\n\n" +
            "Kamu kehabisan darah dalam perjalanan.\n\n" +
            "Sang putri masih berada dalam tawanan " +
            "kerajaan kegelapan.\n\n" +
            "Jangan menyerah! Persiapkan senjata " +
            "dan coba kembali."
        );

        addButton("ULANGI PERMAINAN",
            "Mulai kembali dari awal",
            this::openingStory);
    }

    // KEMENANGAN AKHIR

    void victory() {

        fighting = false;
        finished = true;

        stopBackground();

        playSound("menang.mp3", false);

        clearButtons();

        show(
            "SELAMAT! KAMU BERHASIL!\n\n" +
            "Kamu telah mengalahkan Raja Naga Kegelapan.\n\n" +
            "Gerbang kastil terbuka.\n\n" +
            "Putri: Terima kasih telah menyelamatkanku!\n\n" +
            "Raja Cahaya: Wahai kesatria pemberani, " +
            "engkau telah mengembalikan kedamaian kerajaan!\n\n" +
            "Putri: Aku tidak akan melupakan keberanianmu.\n\n" +
            "Raja Cahaya: Mulai hari ini, engkau menjadi " +
            "pahlawan kerajaan!\n\n" +
            "MISI SELESAI!\n" +
            "SEPULUH LEVEL BERHASIL DITAKLUKKAN!\n\n" +
            "Total koin emas: " + coins
        );

        addButton("MAIN LAGI",
            "Mainkan kembali petualangan",
            this::openingStory);
    }

    // PINTASAN KEYBOARD DAN TOMBOL FISIK

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (!gameStarted || finished) {
            return super.onKeyDown(keyCode, event);
        }

        if (fighting) {

            switch (keyCode) {

                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                    attack();
                    return true;

                case KeyEvent.KEYCODE_DPAD_DOWN:
                    defend();
                    return true;

                case KeyEvent.KEYCODE_DPAD_UP:
                    heal();
                    return true;
            }

        } else {

            switch (keyCode) {

                case KeyEvent.KEYCODE_DPAD_LEFT:
                    move("kiri");
                    return true;

                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    move("kanan");
                    return true;

                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                    move("lurus");
                    return true;

                case KeyEvent.KEYCODE_MENU:
                    shop();
                    return true;
            }
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {

        stopBackground();

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
}