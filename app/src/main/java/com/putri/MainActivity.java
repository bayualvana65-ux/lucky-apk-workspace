package com.putri;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.media.AudioAttributes;
import android.content.Context;
import android.os.SystemClock;

import java.util.Locale;

public class MainActivity extends Activity {

    private GameView game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        game = new GameView(this);
        setContentView(game);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (game != null) game.pauseAudio();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (game != null) game.resumeAudio();
    }

    @Override
    protected void onDestroy() {
        if (game != null) game.releaseAudio();
        super.onDestroy();
    }

    public class GameView extends View {

        private Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Canvas c;

        private final int WHITE = Color.WHITE;
        private final int GOLD = Color.rgb(255, 196, 55);
        private final int DARK = Color.rgb(12, 18, 27);
        private final int GREEN = Color.rgb(34, 105, 57);
        private final int RED = Color.rgb(210, 45, 45);

        private int level = 0;

        private int hp = 100;
        private int stamina = 100;
        private int enemyHp = 100;

        private int maxEnemyHp = 100;

        private float distance = 0;
        private float totalDistance = 0;
        private float targetDistance = 0;

        private int segment = 0;
        private int wrongTurns = 0;

        private boolean turnRequired = false;
        private boolean playerDodged = false;
        private boolean playerBlocked = false;
        private boolean enemyWinding = false;

        private boolean victory = false;
        private boolean defeat = false;
        private boolean gameStarted = false;

        private boolean princessSaved = false;

        private long lastTick;
        private long enemyAttackTime;
        private long messageTime;

        private String phase = "TRAVEL";
        private String message = "Selamat datang, Pahlawan!";
        private String direction = "LURUS";

        private String environment = "HUTAN";

        private String[] levelNames = {
                "Hutan Terlarang",
                "Lembah Serigala",
                "Jembatan Berdarah",
                "Goa Kegelapan",
                "Rawa Beracun",
                "Pegunungan Es",
                "Hutan Monster",
                "Benteng Penjaga",
                "Gerbang Naga",
                "Kastil Raja Kegelapan"
        };

        private String[] enemyNames = {
                "Serigala Buas",
                "Beruang Raksasa",
                "Penjaga Jembatan",
                "Monster Goa",
                "Ular Rawa",
                "Raksasa Es",
                "Monster Kegelapan",
                "Ksatria Kastil",
                "Naga Penjaga",
                "NAGA RAJA KUNO"
        };

        // Jarak setiap perjalanan pada setiap level.
        // Angka adalah meter yang harus ditempuh.

        private int[][] routes = {
                {120, 80},
                {180, 120},
                {200, 150},
                {100, 180},
                {250, 150},
                {200, 200},
                {300, 180},
                {150, 250},
                {200, 250},
                {300, 300}
        };

        // Arah yang harus diambil setelah mencapai persimpangan.
        // KIRI, KANAN, atau LURUS.

        private String[][] turns = {
                {"KANAN", "LURUS"},
                {"KIRI", "KANAN"},
                {"KANAN", "KIRI"},
                {"LURUS", "KANAN"},
                {"KIRI", "LURUS"},
                {"KANAN", "KANAN"},
                {"KIRI", "KANAN"},
                {"KANAN", "LURUS"},
                {"KIRI", "KANAN"},
                {"KANAN", "KIRI"}
        };

        // Tingkat kesulitan setiap musuh.

        private int[] enemyPower = {
                12, 16, 19, 22, 25,
                29, 33, 37, 43, 55
        };

        // Aturan khusus untuk menghadapi setiap musuh.

        private String[] battleRules = {
                "HINDARI SERANGAN LALU TEBAS",
                "TUNGGU SERANGAN LALU BERTAHAN",
                "HANCURKAN PERTAHANANNYA",
                "SERANG SAAT MONSTER MEMBUKA MULUT",
                "HINDARI SEMBURAN RACUN",
                "SERANG SAAT RAKSASA KEHILANGAN KESEIMBANGAN",
                "GUNAKAN SERANGAN KHUSUS",
                "PATAHKAN PERTAHANAN KSATRIA",
                "HINDARI SEMBURAN API",
                "HINDARI API DAN SERANG SAAT NAGA LELAH"
        };

        private SoundPool soundPool;
        private int walkSound, swordSound;
        private MediaPlayer ambience;
        private boolean audioReady = false;

        private long lastFootstep = 0;

        public GameView(Context context) {
            super(context);

            setLayerType(View.LAYER_TYPE_SOFTWARE, null);

            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();

            soundPool = new SoundPool.Builder()
                    .setMaxStreams(5)
                    .setAudioAttributes(attributes)
                    .build();

            try {
                walkSound = soundPool.load(context, R.raw.berjalan, 1);
                swordSound = soundPool.load(context, R.raw.tebasan_pedang, 1);
                audioReady = true;
            } catch (Exception e) {
                audioReady = false;
            }

            lastTick = SystemClock.elapsedRealtime();
            enemyAttackTime = lastTick + 3000;
        }

        // AUDIO

        private void playWalk() {
            if (audioReady) {
                soundPool.play(walkSound, 0.8f, 0.8f, 1, 0, 1);
            }
        }

        private void playSword() {
            if (audioReady) {
                soundPool.play(swordSound, 1, 1, 1, 0, 1);
            }
        }

        private void stopAmbience() {
            if (ambience != null) {
                try {
                    ambience.stop();
                    ambience.release();
                } catch (Exception ignored) {}
                ambience = null;
            }
        }

        private void playAmbience(int resource) {
            stopAmbience();

            try {
                ambience = MediaPlayer.create(getContext(), resource);

                if (ambience != null) {
                    ambience.setLooping(true);
                    ambience.setVolume(0.45f, 0.45f);
                    ambience.start();
                }
            } catch (Exception ignored) {}
        }

        private void changeEnvironment() {
            stopAmbience();

            if (level == 3) {
                environment = "GOA";
                playAmbience(R.raw.goa);
            } else if (level == 9) {
                environment = "KASTIL";
                playAmbience(R.raw.alam);
            } else {
                environment = "HUTAN";
                playAmbience(R.raw.alam);
            }
        }

        public void pauseAudio() {
            if (ambience != null && ambience.isPlaying()) {
                ambience.pause();
            }
        }

        public void resumeAudio() {
            if (ambience != null) {
                try {
                    if (!ambience.isPlaying()) ambience.start();
                } catch (Exception ignored) {}
            }
        }

        public void releaseAudio() {
            stopAmbience();

            if (soundPool != null) {
                soundPool.release();
                soundPool = null;
            }
        }

        // SISTEM LEVEL

        private void startGame() {
            gameStarted = true;
            level = 0;
            hp = 100;
            stamina = 100;
            victory = false;
            defeat = false;
            princessSaved = false;

            startLevel();
        }

        private void startLevel() {
            phase = "TRAVEL";

            segment = 0;
            distance = 0;
            totalDistance = 0;
            targetDistance = routes[level][segment];

            enemyHp = 100 + level * 28;
            maxEnemyHp = enemyHp;

            wrongTurns = 0;

            playerDodged = false;
            playerBlocked = false;
            enemyWinding = false;

            enemyAttackTime = SystemClock.elapsedRealtime() + 3000;

            direction = turns[level][segment];

            changeEnvironment();

            message = "LEVEL " + (level + 1) + ": " + levelNames[level];

            messageTime = SystemClock.elapsedRealtime() + 4000;
        }

        private void nextSegment() {
            segment++;

            if (segment >= routes[level].length) {
                enterBattle();
                return;
            }

            distance = 0;
            targetDistance = routes[level][segment];
            direction = turns[level][segment];

            message = "Persimpangan! Arah berikutnya: " + direction;
            messageTime = SystemClock.elapsedRealtime() + 4000;
        }

        private void enterBattle() {
            phase = "BATTLE";

            enemyHp = 100 + level * 28;
            maxEnemyHp = enemyHp;

            enemyWinding = false;
            playerDodged = false;
            playerBlocked = false;

            enemyAttackTime = SystemClock.elapsedRealtime() + 3000;

            message = "MUSUH MUNCUL: " + enemyNames[level];

            messageTime = SystemClock.elapsedRealtime() + 5000;
        }

        private void finishBattle() {
            phase = "LEVEL_CLEAR";

            hp = Math.min(100, hp + 15);
            stamina = Math.min(100, stamina + 30);

            message = "MUSUH DIKALAHKAN!";

            stopAmbience();

            if (level == 9) {
                princessSaved = true;
                victory = true;
                phase = "ENDING";
                message = "PUTRI BERHASIL DISELAMATKAN!";
            }
        }

        private void nextLevel() {
            if (level >= 9) return;

            level++;
            startLevel();
        }

        // PERJALANAN

        private void walk() {
            if (phase.equals("TRAVEL")) {

                if (distance >= targetDistance) {
                    message = "Kamu telah mencapai persimpangan!";
                    return;
                }

                if (stamina < 3) {
                    message = "Stamina habis! Istirahat dahulu.";
                    return;
                }

                float step = 10f;

                distance += step;
                totalDistance += step;

                stamina = Math.max(0, stamina - 2);

                long now = SystemClock.elapsedRealtime();

                if (now - lastFootstep > 500) {
                    playWalk();
                    lastFootstep = now;
                }

                if (distance >= targetDistance) {
                    distance = targetDistance;

                    message = "Persimpangan ditemukan! Pilih arah.";
                } else {
                    message = "Berjalan menuju tujuan...";
                }

                invalidate();

            }
        }

        private void rest() {
            if (phase.equals("TRAVEL")) {
                stamina = Math.min(100, stamina + 25);
                message = "Kamu beristirahat dan memulihkan stamina.";
            }
        }

        private void chooseTurn(String selected) {
            if (!phase.equals("TRAVEL")) return;

            if (distance < targetDistance) {
                message = "Berjalan dahulu hingga mencapai persimpangan!";
                return;
            }

            if (selected.equals(direction)) {
                message = "Arah benar! Perjalanan dilanjutkan.";

                nextSegment();
            } else {
                wrongTurns++;
                stamina = Math.max(0, stamina - 12);

                message = "Jalan buntu! Arah salah. Coba lagi.";

                distance = Math.max(0, targetDistance - 30);

                if (wrongTurns >= 3) {
                    hp = Math.max(1, hp - 8);
                    wrongTurns = 0;
                    message = "Kamu tersesat! Kehilangan 8 HP.";
                }
            }
        }

        // PERTARUNGAN

        private boolean specialCondition() {
            switch (level) {
                case 0:
                    return playerDodged;
                case 1:
                    return playerBlocked;
                case 2:
                    return enemyWinding || playerBlocked;
                case 3:
                    return enemyWinding;
                case 4:
                    return playerDodged;
                case 5:
                    return playerDodged || enemyWinding;
                case 6:
                    return stamina >= 20;
                case 7:
                    return enemyWinding || playerBlocked;
                case 8:
                    return playerDodged;
                default:
                    return enemyWinding || playerDodged;
            }
        }

        private void attack() {
            if (!phase.equals("BATTLE")) return;

            playSword();

            if (stamina < 5) {
                message = "Stamina tidak cukup untuk menyerang!";
                return;
            }

            stamina -= 5;

            int damage = 12 + level * 2;

            if (specialCondition()) {
                damage *= 2;
                message = "SERANGAN KRITIS! Pertahanan musuh terbuka!";
            } else {
                damage = Math.max(5, damage / 2);
                message = "Pedang mengenai musuh, tetapi belum efektif!";
            }

            enemyHp -= damage;

            playerDodged = false;
            playerBlocked = false;

            if (enemyHp <= 0) {
                enemyHp = 0;
                finishBattle();
            }
        }

        private void heavyAttack() {
            if (!phase.equals("BATTLE")) return;

            if (stamina < 25) {
                message = "Stamina tidak cukup untuk serangan kuat!";
                return;
            }

            stamina -= 25;
            playSword();

            int damage = specialCondition()
                    ? 48 + level * 5
                    : 18 + level * 2;

            enemyHp -= damage;

            playerDodged = false;
            playerBlocked = false;

            message = "TEBASAN PEDANG DAHSYAT!";

            if (enemyHp <= 0) {
                enemyHp = 0;
                finishBattle();
            }
        }

        private void dodge() {
            if (!phase.equals("BATTLE")) return;

            if (stamina < 12) {
                message = "Stamina tidak cukup untuk menghindar!";
                return;
            }

            stamina -= 12;
            playerDodged = true;
            playerBlocked = false;

            message = "Kamu melakukan penghindaran!";
        }

        private void block() {
            if (!phase.equals("BATTLE")) return;

            if (stamina < 8) {
                message = "Stamina tidak cukup untuk bertahan!";
                return;
            }

            stamina -= 8;

            playerBlocked = true;
            playerDodged = false;

            message = "Pedang diangkat untuk bertahan!";
        }

        private void enemyAttack() {
            if (!phase.equals("BATTLE")) return;

            long now = SystemClock.elapsedRealtime();

            if (now >= enemyAttackTime) {

                enemyWinding = true;

                if (playerDodged) {
                    message = "Serangan musuh berhasil dihindari!";
                    playerDodged = false;
                } else if (playerBlocked) {

                    int damage = Math.max(1, enemyPower[level] / 5);

                    hp -= damage;

                    message = "Pertahanan berhasil mengurangi serangan!";
                    playerBlocked = false;

                } else {

                    hp -= enemyPower[level];

                    message = enemyNames[level] + " menyerang dengan ganas!";
                }

                if (hp <= 0) {
                    hp = 0;
                    defeat = true;
                    phase = "DEFEAT";
                    message = "KAMU TELAH DIKALAHKAN!";
                }

                enemyWinding = false;

                enemyAttackTime = now + Math.max(1400, 3500 - level * 180);
            }
        }

        // UPDATE GAME

        private void updateGame() {
            long now = SystemClock.elapsedRealtime();

            if (phase.equals("BATTLE")) {
                enemyAttack();
            }

            if (phase.equals("TRAVEL") && stamina < 100) {
                if (now - lastTick > 2500) {
                    stamina = Math.min(100, stamina + 2);
                }
            }

            lastTick = now;
        }

        // GAMBAR

        private void color(int color) {
            p.setColor(color);
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
        }

        private void rect(float x, float y, float w, float h, int color) {
            color(color);
            c.drawRect(x, y, x + w, y + h, p);
        }

        private void round(float x, float y, float w, float h,
                           float radius, int color) {
            color(color);
            c.drawRoundRect(
                    x, y, x + w, y + h,
                    radius, radius, p
            );
        }

        private void text(String value, float x, float y,
                          float size, int color) {
            color(color);
            p.setTextSize(size);
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            c.drawText(value, x, y, p);
        }

        private void centerText(String value, float x, float y,
                                float size, int color) {
            color(color);
            p.setTextSize(size);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText(value, x - p.measureText(value) / 2, y, p);
        }

        private void bar(float x, float y, float w, float h,
                         int value, int max, int barColor) {
            round(x, y, w, h, 8, Color.DKGRAY);

            float ratio = Math.max(0,
                    Math.min(1, (float) value / max));

            round(x, y, w * ratio, h, 8, barColor);
        }

        private void gradient(int top, int bottom) {
            p.setShader(new LinearGradient(
                    0, 0, 0, getHeight(),
                    top, bottom,
                    Shader.TileMode.CLAMP
            ));

            c.drawRect(0, 0, getWidth(), getHeight(), p);

            p.setShader(null);
        }

        private void drawForest() {
            int w = getWidth();
            int h = getHeight();

            gradient(
                    Color.rgb(26, 55, 65),
                    Color.rgb(13, 35, 27)
            );

            // Bulan / matahari
            color(Color.rgb(240, 214, 150));
            c.drawCircle(w * 0.80f, h * 0.20f, 25, p);

            // Pepohonan
            for (int i = 0; i < 9; i++) {

                float x = i * w / 8f;

                color(Color.rgb(60, 39, 26));
                c.drawRect(x, h * 0.25f, x + 18, h * 0.75f, p);

                color(i % 2 == 0
                        ? Color.rgb(20, 80, 45)
                        : Color.rgb(25, 105, 48));

                c.drawCircle(x + 8, h * 0.27f, 55, p);
                c.drawCircle(x - 15, h * 0.36f, 35, p);
            }

            // Tanah
            rect(0, h * 0.72f, w, h * 0.28f,
                    Color.rgb(55, 43, 28));

            // Jalan
            color(Color.rgb(116, 91, 57));

            c.drawOval(
                    w * 0.35f, h * 0.67f,
                    w * 0.70f, h * 1.05f, p
            );

            // Karakter pemain
            drawPlayer(w * 0.50f, h * 0.70f);
        }

        private void drawCave() {
            int w = getWidth();
            int h = getHeight();

            gradient(
                    Color.rgb(28, 29, 38),
                    Color.rgb(2, 3, 9)
            );

            color(Color.rgb(50, 49, 56));
            c.drawOval(-50, -40, w * 0.45f, h * 0.70f, p);
            c.drawOval(w * 0.65f, -40, w + 50, h * 0.72f, p);

            color(Color.rgb(70, 65, 58));
            c.drawOval(
                    w * 0.20f, h * 0.15f,
                    w * 0.80f, h * 1.10f, p
            );

            color(Color.rgb(12, 15, 24));
            c.drawOval(
                    w * 0.29f, h * 0.20f,
                    w * 0.71f, h * 1.05f, p
            );

            // Cahaya obor
            color(Color.rgb(255, 143, 45));
            c.drawCircle(w * 0.5f, h * 0.60f, 45, p);

            drawPlayer(w * 0.50f, h * 0.72f);
        }

        private void drawCastle() {
            int w = getWidth();
            int h = getHeight();

            gradient(
                    Color.rgb(35, 15, 29),
                    Color.rgb(8, 8, 15)
            );

            color(Color.rgb(78, 70, 77));

            c.drawRect(
                    w * 0.20f, h * 0.30f,
                    w * 0.80f, h * 0.82f, p
            );

            c.drawRect(
                    w * 0.12f, h * 0.40f,
                    w * 0.30f, h * 0.82f, p
            );

            c.drawRect(
                    w * 0.70f, h * 0.40f,
                    w * 0.88f, h * 0.82f, p
            );

            color(Color.rgb(45, 34, 45));

            c.drawRect(
                    w * 0.40f, h * 0.63f,
                    w * 0.60f, h * 0.83f, p
            );

            // Menara
            for (int i = 0; i < 3; i++) {
                float x = w * (0.20f + i * 0.30f);

                color(Color.rgb(95, 76, 85));

                c.drawRect(x, h * 0.17f, x + 45, h * 0.43f, p);

                color(Color.rgb(130, 28, 35));

                PathTriangle(x - 8, h * 0.17f,
                        x + 22, h * 0.05f,
                        x + 53, h * 0.17f);
            }

            drawPlayer(w * 0.50f, h * 0.76f);
        }

        private void PathTriangle(float x1, float y1,
                                  float x2, float y2,
                                  float x3, float y3) {

            color(Color.rgb(135, 35, 40));

            android.graphics.Path path =
                    new android.graphics.Path();

            path.moveTo(x1, y1);
            path.lineTo(x2, y2);
            path.lineTo(x3, y3);
            path.close();

            c.drawPath(path, p);
        }

        private void drawPlayer(float x, float y) {
            color(Color.rgb(28, 30, 35));

            c.drawCircle(x, y - 55, 17, p);

            color(Color.rgb(55, 76, 105));

            c.drawRoundRect(
                    x - 18, y - 38,
                    x + 18, y + 20,
                    8, 8, p
            );

            color(Color.rgb(30, 30, 30));

            c.drawRect(x - 13, y + 15, x - 5, y + 45, p);
            c.drawRect(x + 5, y + 15, x + 13, y + 45, p);

            // Pedang
            color(Color.LTGRAY);

            c.drawRect(
                    x + 18, y - 30,
                    x + 23, y + 12, p
            );

            color(GOLD);

            c.drawRect(
                    x + 12, y - 20,
                    x + 29, y - 16, p
            );
        }

        private void drawEnemy(float x, float y) {

            if (level == 9 || level == 8) {
                drawDragon(x, y);
                return;
            }

            int bodyColor;

            if (level <= 2) {
                bodyColor = Color.rgb(110, 73, 49);
            } else if (level <= 5) {
                bodyColor = Color.rgb(90, 95, 105);
            } else {
                bodyColor = Color.rgb(75, 30, 45);
            }

            color(bodyColor);

            c.drawOval(
                    x - 65, y - 25,
                    x + 65, y + 40, p
            );

            c.drawCircle(x + 48, y - 25, 28, p);

            // Mata
            color(Color.RED);

            c.drawCircle(x + 60, y - 32, 5, p);
            c.drawCircle(x + 38, y - 32, 5, p);

            // Kaki
            color(Color.rgb(32, 25, 22));

            for (int i = 0; i < 4; i++) {
                c.drawRect(
                        x - 45 + i * 30, y + 20,
                        x - 36 + i * 30, y + 55, p
                );
            }
        }

        private void drawDragon(float x, float y) {

            // Sayap
            color(Color.rgb(95, 28, 31));

            android.graphics.Path wing =
                    new android.graphics.Path();

            wing.moveTo(x - 20, y);
            wing.lineTo(x - 130, y - 100);
            wing.lineTo(x - 100, y + 15);
            wing.lineTo(x - 25, y + 25);
            wing.close();

            c.drawPath(wing, p);

            wing.reset();

            wing.moveTo(x + 20, y);
            wing.lineTo(x + 130, y - 100);
            wing.lineTo(x + 100, y + 15);
            wing.lineTo(x + 25, y + 25);
            wing.close();

            c.drawPath(wing, p);

            // Tubuh
            color(Color.rgb(105, 34, 27));

            c.drawOval(
                    x - 65, y - 20,
                    x + 65, y + 65, p
            );

            // Kepala
            c.drawCircle(x + 65, y - 35, 37, p);

            // Mata naga
            color(Color.YELLOW);

            c.drawCircle(x + 76, y - 44, 7, p);

            // Tanduk
            color(Color.rgb(220, 220, 210));

            c.drawRect(
                    x + 42, y - 75,
                    x + 50, y - 45, p
            );

            // Api
            if (enemyWinding) {
                color(Color.rgb(255, 105, 0));

                c.drawOval(
                        x + 80, y - 22,
                        x + 175, y + 25, p
                );

                color(Color.YELLOW);

                c.drawOval(
                        x + 85, y - 15,
                        x + 145, y + 15, p
                );
            }
        }

        private void drawHUD() {

            int w = getWidth();

            rect(0, 0, w, 115,
                    Color.argb(220, 8, 12, 19));

            text("LEGEND OF THE KINGDOM",
                    15, 30, 19, GOLD);

            text("LEVEL " + (level + 1) + "/10",
                    15, 57, 15, WHITE);

            text("HP", 15, 82, 12, WHITE);
            bar(50, 68, 120, 15, hp, 100, RED);

            text("STAMINA", 190, 82, 12, WHITE);
            bar(270, 68, 120, 15, stamina, 100, GREEN);

            text("JARAK: " + (int) totalDistance + " M",
                    w - 150, 30, 13, WHITE);
        }

        private void drawTravel() {

            int w = getWidth();
            int h = getHeight();

            if (environment.equals("GOA")) {
                drawCave();
            } else if (environment.equals("KASTIL")) {
                drawCastle();
            } else {
                drawForest();
            }

            drawHUD();

            round(12, 125, w - 24, 105, 12,
                    Color.argb(210, 8, 12, 18));

            text("LOKASI: " + levelNames[level],
                    25, 151, 15, GOLD);

            text("TUJUAN: " + enemyNames[level],
                    25, 178, 13, WHITE);

            text("Jarak: " + (int) distance +
                    " / " + (int) targetDistance + " meter",
                    25, 205, 14, WHITE);

            text("Arah selanjutnya: " + direction,
                    25, 225, 12, GOLD);

            drawMessage();

            button("JALAN", 12, h - 90, w * 0.35f, 65,
                    Color.rgb(33, 110, 62));

            button("ISTIRAHAT", w * 0.39f, h - 90,
                    w * 0.25f, 65,
                    Color.rgb(75, 82, 93));

            button("KIRI", w * 0.67f, h - 90,
                    w * 0.15f, 65,
                    Color.rgb(43, 75, 135));

            button("KANAN", w * 0.83f, h - 90,
                    w * 0.15f, 65,
                    Color.rgb(43, 75, 135));
        }

        private void drawBattle() {

            int w = getWidth();
            int h = getHeight();

            if (environment.equals("GOA")) {
                drawCave();
            } else if (level == 9) {
                drawCastle();
            } else {
                drawForest();
            }

            drawHUD();

            drawEnemy(w * 0.70f, h * 0.47f);

            round(12, 125, w - 24, 105, 12,
                    Color.argb(220, 5, 8, 15));

            text(enemyNames[level],
                    25, 153, 19, GOLD);

            text("HP MUSUH",
                    25, 180, 13, WHITE);

            bar(110, 165, w * 0.48f, 17,
                    enemyHp, maxEnemyHp, RED);

            text("STRATEGI: " + battleRules[level],
                    25, 211, 12, WHITE);

            drawMessage();

            button("TEBAS", 12, h - 160,
                    w * 0.45f, 65,
                    Color.rgb(166, 46, 42));

            button("SERANG KUAT", w * 0.52f, h - 160,
                    w * 0.45f, 65,
                    Color.rgb(135, 60, 20));

            button("HINDAR", 12, h - 85,
                    w * 0.45f, 65,
                    Color.rgb(36, 91, 139));

            button("BERTAHAN", w * 0.52f, h - 85,
                    w * 0.45f, 65,
                    Color.rgb(54, 91, 66));
        }

        private void drawMessage() {
            int w = getWidth();
            int h = getHeight();

            round(12, h - 210, w - 24, 40, 9,
                    Color.argb(220, 0, 0, 0));

            centerText(message, w / 2f,
                    h - 184, 13, WHITE);
        }

        private void button(String label,
                            float x, float y,
                            float width, float height,
                            int buttonColor) {

            round(x, y, width, height, 12, buttonColor);

            centerText(
                    label,
                    x + width / 2,
                    y + height / 2 + 6,
                    14,
                    WHITE
            );
        }

        private void drawStartScreen() {
            int w = getWidth();
            int h = getHeight();

            gradient(
                    Color.rgb(21, 32, 52),
                    Color.rgb(5, 7, 15)
            );

            drawCastle();

            round(15, h * 0.15f, w - 30, h * 0.48f,
                    20, Color.argb(225, 5, 9, 18));

            centerText("LEGEND OF THE",
                    w / 2f, h * 0.25f, 26, GOLD);

            centerText("KINGDOM",
                    w / 2f, h * 0.32f, 36, GOLD);

            centerText("PENYELAMATAN SANG PUTRI",
                    w / 2f, h * 0.39f, 15, WHITE);

            centerText("10 LEVEL PETUALANGAN",
                    w / 2f, h * 0.46f, 14, WHITE);

            centerText("Kalahkan musuh dan selamatkan putri raja!",
                    w / 2f, h * 0.52f, 11, WHITE);

            button("MULAI PETUALANGAN",
                    w * 0.15f, h * 0.72f,
                    w * 0.70f, 65, GREEN);
        }

        private void drawEnding() {
            int w = getWidth();
            int h = getHeight();

            gradient(
                    Color.rgb(57, 33, 20),
                    Color.rgb(7, 10, 22)
            );

            centerText("SELAMAT!",
                    w / 2f, h * 0.23f, 36, GOLD);

            centerText("NAGA RAJA TELAH DIKALAHKAN",
                    w / 2f, h * 0.33f, 17, WHITE);

            centerText("PUTRI KERAJAAN BERHASIL DISELAMATKAN",
                    w / 2f, h * 0.42f, 15, GOLD);

            centerText("Perjalanan panjangmu telah berakhir.",
                    w / 2f, h * 0.52f, 14, WHITE);

            centerText("Kerajaan kembali damai!",
                    w / 2f, h * 0.59f, 18, WHITE);

            button("MAIN LAGI",
                    w * 0.20f, h * 0.73f,
                    w * 0.60f, 60, GREEN);
        }

        private void drawDefeat() {
            int w = getWidth();
            int h = getHeight();

            gradient(
                    Color.rgb(50, 10, 10),
                    Color.rgb(5, 3, 8)
            );

            centerText("GAME OVER",
                    w / 2f, h * 0.35f, 38, RED);

            centerText("Kamu gugur dalam petualangan.",
                    w / 2f, h * 0.46f, 15, WHITE);

            button("COBA LAGI",
                    w * 0.20f, h * 0.62f,
                    w * 0.60f, 60, GREEN);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            c = canvas;

            if (!gameStarted) {
                drawStartScreen();
            } else if (phase.equals("TRAVEL")) {
                drawTravel();
            } else if (phase.equals("BATTLE")) {
                drawBattle();
            } else if (phase.equals("ENDING")) {
                drawEnding();
            } else if (phase.equals("DEFEAT")) {
                drawDefeat();
            } else if (phase.equals("LEVEL_CLEAR")) {

                if (environment.equals("GOA")) {
                    drawCave();
                } else {
                    drawForest();
                }

                drawHUD();

                centerText(
                        "LEVEL " + (level + 1) + " SELESAI!",
                        getWidth() / 2f,
                        getHeight() * 0.40f,
                        27, GOLD
                );

                centerText(
                        "Musuh berhasil dikalahkan!",
                        getWidth() / 2f,
                        getHeight() * 0.49f,
                        16, WHITE
                );

                button(
                        "LANJUT KE LEVEL BERIKUTNYA",
                        getWidth() * 0.08f,
                        getHeight() * 0.70f,
                        getWidth() * 0.84f,
                        65,
                        GREEN
                );
            }

            updateGame();

            postInvalidateDelayed(100);
        }

        // KONTROL SENTUH

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            if (event.getAction() != MotionEvent.ACTION_UP) {
                return true;
            }

            float x = event.getX();
            float y = event.getY();

            float w = getWidth();
            float h = getHeight();

            if (!gameStarted) {
                if (y > h * 0.65f) {
                    startGame();
                }

            } else if (phase.equals("TRAVEL")) {

                if (y > h - 100) {

                    if (x < w * 0.38f) {
                        walk();

                    } else if (x < w * 0.66f) {
                        rest();

                    } else if (x < w * 0.83f) {
                        chooseTurn("KIRI");

                    } else {
                        chooseTurn("KANAN");
                    }
                }

            } else if (phase.equals("BATTLE")) {

                if (y > h - 170 && y < h - 95) {

                    if (x < w * 0.50f) {
                        attack();
                    } else {
                        heavyAttack();
                    }

                } else if (y >= h - 95) {

                    if (x < w * 0.50f) {
                        dodge();
                    } else {
                        block();
                    }
                }

            } else if (phase.equals("LEVEL_CLEAR")) {

                if (y > h * 0.60f) {
                    nextLevel();
                }

            } else if (phase.equals("ENDING")
                    || phase.equals("DEFEAT")) {

                if (y > h * 0.55f) {
                    startGame();
                }
            }

            invalidate();
            return true;
        }
    }
}
MediaPlayer suaraJalan =
    MediaPlayer.create(this, R.raw.berjalan);

MediaPlayer suaraPedang =
    MediaPlayer.create(this, R.raw.tebasan_pedang);

// Suara berjalan berulang
suaraJalan.setLooping(true);
suaraJalan.start();

// Suara tebasan pedang
suaraPedang.start();