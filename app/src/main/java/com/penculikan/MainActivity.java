package com.penculikan;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.Random;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView title, story, status, enemy, log, coins;
    Button attack, defend, potion, next;
    
    int level = 1;
    int playerHP = 100;
    int enemyHP = 50;
    int maxEnemyHP = 50;
    int gold = 0;
    int potions = 3;
    int playerDamage = 20;
    boolean defending = false;
    boolean gameOver = false;

    Random random = new Random();

    String[] locations = {
        "Hutan Terlarang",
        "Jembatan Kegelapan",
        "Desa yang Terbakar",
        "Gua Tengkorak",
        "Benteng Penjahat",
        "Lembah Naga",
        "Hutan Bayangan",
        "Kastil Kegelapan",
        "Menara Penyihir",
        "Istana Raja Kegelapan"
    };

    String[] enemies = {
        "Bandit Hutan",
        "Prajurit Hitam",
        "Perampok Desa",
        "Penjaga Tengkorak",
        "Kapten Penjahat",
        "Naga Penjaga",
        "Ksatria Bayangan",
        "Panglima Kegelapan",
        "Penyihir Jahat",
        "Raja Kegelapan"
    };

    String[] stories = {
        "Kamu memasuki hutan terlarang. Seorang bandit menghadang perjalananmu!",
        "Jembatan dijaga prajurit hitam. Kalahkan mereka untuk melanjutkan perjalanan!",
        "Desa terbakar akibat serangan penjahat. Temukan jalan menuju benteng!",
        "Gua dipenuhi penjaga tengkorak. Hati-hati terhadap serangan mereka!",
        "Kamu bertemu kapten penculik. Dia mengetahui lokasi sang putri!",
        "Seekor naga menjaga lembah. Kamu harus mengalahkannya!",
        "Pasukan bayangan menghadang jalan menuju istana!",
        "Panglima kegelapan menantangmu dalam pertarungan sengit!",
        "Penyihir jahat melindungi pintu menuju ruang kerajaan!",
        "Inilah pertarungan terakhir! Kalahkan Raja Kegelapan dan selamatkan sang putri!"
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showMenu();
    }

    GradientDrawable bg(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(22);
        return d;
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 12, 12, 12);
        return t;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setBackground(bg(Color.rgb(120, 65, 25)));
        return b;
    }

    void base(String heading) {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(18, 20, 18, 20);
        root.setBackgroundColor(Color.rgb(25, 25, 42));

        scroll.addView(root);
        setContentView(scroll);

        title = text(heading, 26);
        title.setTextColor(Color.rgb(255, 210, 90));
        root.addView(title);
    }

    void showMenu() {
        base("⚔ KERAJAAN LEGENDARIS ⚔");

        root.addView(text("PETUALANGAN PENYELAMATAN PUTRI", 18));

        root.addView(text(
            "Kerajaan diserang oleh Raja Kegelapan. " +
            "Putri kerajaan telah diculik dan dibawa ke istana musuh.\n\n" +
            "Kamu adalah seorang kesatria pemberani. " +
            "Jelajahi 10 wilayah, kalahkan para penjaga, " +
            "dan selamatkan sang putri!",
            17
        ));

        Button start = button("MULAI PETUALANGAN");
        root.addView(start);

        start.setOnClickListener(v -> {
            level = 1;
            playerHP = 100;
            gold = 0;
            potions = 3;
            playerDamage = 20;
            gameOver = false;
            startLevel();
        });
    }

    void startLevel() {
        if (level > 10) {
            victory();
            return;
        }

        gameOver = false;
        defending = false;

        maxEnemyHP = 40 + (level * 22);
        enemyHP = maxEnemyHP;

        base("⚔ LEVEL " + level + " / 10");

        root.addView(text("📍 " + locations[level - 1], 21));

        story = text(stories[level - 1], 16);
        story.setBackground(bg(Color.rgb(48, 48, 68)));
        root.addView(story);

        enemy = text(
            "👹 " + enemies[level - 1] +
            "\nHP MUSUH: " + enemyHP + "/" + maxEnemyHP,
            20
        );
        enemy.setBackground(bg(Color.rgb(110, 35, 35)));
        root.addView(enemy);

        status = text("", 17);
        root.addView(status);

        coins = text("💰 Koin: " + gold +
            " | 🧪 Ramuan: " + potions, 16);
        root.addView(coins);

        log = text("Musuh menghadang perjalananmu!", 16);
        root.addView(log);

        attack = button("⚔ SERANG");
        defend = button("🛡 BERTAHAN");
        potion = button("🧪 GUNAKAN RAMUAN");

        root.addView(attack);
        root.addView(defend);
        root.addView(potion);

        next = button("LANJUTKAN PETUALANGAN");
        root.addView(next);
        next.setVisibility(View.GONE);

        attack.setOnClickListener(v -> attackEnemy());
        defend.setOnClickListener(v -> defendEnemy());
        potion.setOnClickListener(v -> usePotion());

        next.setOnClickListener(v -> {
            level++;
            startLevel();
        });

        updateStatus();
    }

    void updateStatus() {
        status.setText(
            "❤️ HP Kesatria: " + playerHP + "/100\n" +
            "⚔ Kekuatan Serangan: " + playerDamage
        );

        enemy.setText(
            "👹 " + enemies[level - 1] +
            "\nHP MUSUH: " + Math.max(0, enemyHP) +
            "/" + maxEnemyHP
        );

        coins.setText(
            "💰 Koin: " + gold +
            " | 🧪 Ramuan: " + potions
        );
    }

    void attackEnemy() {
        if (gameOver) return;

        int damage = playerDamage + random.nextInt(11);

        enemyHP -= damage;

        log.setText("⚔ Kamu menyerang " +
            enemies[level - 1] +
            " dan memberikan " + damage + " kerusakan!");

        if (enemyHP <= 0) {
            winBattle();
            return;
        }

        enemyTurn();
    }

    void defendEnemy() {
        if (gameOver) return;

        defending = true;
        log.setText("🛡 Kamu bersiap melindungi diri!");

        enemyTurn();
    }

    void enemyTurn() {
        int damage = 10 + level * 3 + random.nextInt(8);

        if (defending) {
            damage /= 2;
            defending = false;
        }

        playerHP -= damage;

        if (playerHP < 0) playerHP = 0;

        log.append("\n👹 Musuh menyerang dan memberikan " +
            damage + " kerusakan!");

        updateStatus();

        if (playerHP <= 0) {
            defeat();
        }
    }

    void usePotion() {
        if (gameOver) return;

        if (potions <= 0) {
            log.setText("Ramuanmu sudah habis!");
            return;
        }

        if (playerHP >= 100) {
            log.setText("HP kamu masih penuh!");
            return;
        }

        potions--;
        playerHP += 40;

        if (playerHP > 100) playerHP = 100;

        log.setText("🧪 Kamu menggunakan ramuan dan memulihkan HP!");

        enemyTurn();
        updateStatus();
    }

    void winBattle() {
        gameOver = true;

        int reward = 50 + level * 25;
        gold += reward;

        attack.setVisibility(View.GONE);
        defend.setVisibility(View.GONE);
        potion.setVisibility(View.GONE);

        log.setText(
            "🏆 KEMENANGAN!\n\n" +
            "Kamu berhasil mengalahkan " +
            enemies[level - 1] +
            "!\n\nHadiah: " + reward + " koin."
        );

        next.setVisibility(View.VISIBLE);

        if (level == 10) {
            next.setText("SELAMATKAN SANG PUTRI!");
        } else {
            next.setText("LANJUT KE LEVEL " + (level + 1));
        }

        updateStatus();
    }

    void defeat() {
        gameOver = true;

        attack.setVisibility(View.GONE);
        defend.setVisibility(View.GONE);
        potion.setVisibility(View.GONE);
        next.setVisibility(View.VISIBLE);

        next.setText("ULANGI LEVEL");

        log.setText(
            "💀 KAMU KALAH!\n\n" +
            "Kesatria tumbang dalam pertarungan.\n" +
            "Jangan menyerah! Coba lagi."
        );

        next.setOnClickListener(v -> {
            playerHP = 100;
            startLevel();
        });
    }

    void victory() {
        base("👑 KERAJAAN DISELAMATKAN!");

        root.addView(text(
            "🏰 RAJA KEGELAPAN TELAH DIKALAHKAN!\n\n" +
            "Sang putri akhirnya berhasil diselamatkan.\n\n" +
            "\"Terima kasih, Kesatria. Kamu telah " +
            "menyelamatkan kerajaan dan seluruh rakyatku.\"\n\n" +
            "Raja memberikan penghargaan kepadamu.\n\n" +
            "🏆 PETUALANGAN SELESAI!\n" +
            "💰 Total koin: " + gold,
            20
        ));

        Button restart = button("MAIN LAGI");
        root.addView(restart);

        restart.setOnClickListener(v -> showMenu());
    }
}
