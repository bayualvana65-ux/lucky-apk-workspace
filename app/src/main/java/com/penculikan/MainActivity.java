package com.penculikan;

import android.app.*;
import android.os.*;
import android.view.*;
import android.graphics.*;
import android.media.*;
import android.content.*;
import java.util.*;

public class MainActivity extends Activity {

    GameView game;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            5894 | 1024 | 512
        );
        game = new GameView(this);
        setContentView(game);
    }

    @Override
    protected void onPause() {
        super.onPause();
        game.pauseGame();
    }

    @Override
    protected void onResume() {
        super.onResume();
        game.resumeGame();
    }

    class GameView extends SurfaceView
            implements Runnable {

        Canvas canvas;
        Paint p = new Paint(3);
        SurfaceHolder holder;
        Thread thread;

        boolean running = true;
        boolean paused = false;
        boolean started = false;
        boolean victory = false;
        boolean gameOver = false;

        int level = 1;
        int playerHP = 100;
        int enemyHP = 50;
        int score = 0;

        float playerX = 180;
        float playerY = 0;
        float enemyX = 750;

        float velocity = 0;
        float gravity = 0.8f;

        boolean jumping = false;
        boolean attacking = false;
        boolean moving = false;

        int world = 0;
        int frame = 0;
        int attackTime = 0;
        int enemyCooldown = 0;
        int footTimer = 0;

        long lastTime = 0;

        Random random = new Random();
        SoundPool sounds;
        int swordSound, footSound, hitSound;
        int jumpSound, roarSound, victorySound;

        String[] locations = {
            "Hutan Terlarang",
            "Lembah Beruang",
            "Desa Terbengkalai",
            "Gua Kegelapan",
            "Jembatan Tengkorak",
            "Rawa Beracun",
            "Pegunungan Es",
            "Lembah Naga",
            "Benteng Kegelapan",
            "Kastil Raja Kegelapan"
        };

        String[] enemies = {
            "Serigala",
            "Beruang Buas",
            "Goblin",
            "Monster Gua",
            "Prajurit Tengkorak",
            "Monster Rawa",
            "Serigala Es",
            "Naga Kecil",
            "Panglima Monster",
            "Naga Raja Kegelapan"
        };

        float[] obstacles = {
            500, 1000, 1450, 1950, 2500
        };

        float worldX = 0;

        GameView(Context c) {
            super(c);
            holder = getHolder();

            setFocusable(true);

            AudioAttributes attr =
                new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(
                    AudioAttributes.CONTENT_TYPE_SONIFICATION
                ).build();

            sounds = new SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(attr)
                .build();

            swordSound = tone(880, 100);
            footSound = tone(120, 65);
            hitSound = tone(180, 160);
            jumpSound = tone(520, 120);
            roarSound = tone(75, 400);
            victorySound = tone(1000, 500);
        }

        int tone(int frequency, int duration) {
            int rate = 22050;
            short[] data =
                new short[rate * duration / 1000];

            for (int i = 0; i < data.length; i++) {
                double fade = 1.0 -
                    (double)i / data.length;
                data[i] = (short)(
                    Math.sin(2 * Math.PI *
                    frequency * i / rate) *
                    fade * 10000
                );
            }

            byte[] bytes = new byte[data.length * 2];

            for (int i = 0; i < data.length; i++) {
                bytes[i*2] = (byte)data[i];
                bytes[i*2+1] = (byte)(data[i] >> 8);
            }

            AudioTrack track = new AudioTrack(
                AudioManager.STREAM_MUSIC,
                rate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bytes.length,
                AudioTrack.MODE_STATIC
            );

            track.write(bytes, 0, bytes.length);

            // Generated audio is played through a separate
            // short-lived track when requested.
            track.release();

            return 0;
        }

        void play(int id) {
            if (id == swordSound)
                sound(880, 100);
            else if (id == footSound)
                sound(120, 65);
            else if (id == hitSound)
                sound(180, 160);
            else if (id == jumpSound)
                sound(520, 120);
            else if (id == roarSound)
                sound(75, 400);
            else
                sound(1000, 250);
        }

        void sound(int frequency, int duration) {
            new Thread(() -> {
                int rate = 22050;
                int count = rate * duration / 1000;
                short[] samples = new short[count];

                for (int i=0; i<count; i++) {
                    double fade = 1.0 - (double)i/count;
                    samples[i] = (short)(
                        Math.sin(2*Math.PI*frequency*i/rate)
                        * fade * 8000
                    );
                }

                AudioTrack t = new AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    rate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    count*2,
                    AudioTrack.MODE_STATIC
                );

                t.write(samples, 0, count);
                t.play();

                try {
                    Thread.sleep(duration + 50);
                } catch(Exception e) {}

                t.release();
            }).start();
        }

        void pauseGame() {
            paused = true;
        }

        void resumeGame() {
            paused = false;
            if (thread == null || !thread.isAlive()) {
                running = true;
                thread = new Thread(this);
                thread.start();
            }
        }

        @Override
        public void run() {
            while (running) {
                if (!paused) {
                    update();
                    drawGame();
                }

                try {
                    Thread.sleep(16);
                } catch(Exception e) {}
            }
        }

        void update() {
            frame++;

            if (!started || victory || gameOver)
                return;

            // Gravity and jumping.
            if (jumping) {
                playerY += velocity;
                velocity += gravity;

                if (playerY >= 0) {
                    playerY = 0;
                    velocity = 0;
                    jumping = false;
                }
            }

            // Walking animation and footstep audio.
            if (moving) {
                worldX += 3.5f;
                footTimer++;

                if (footTimer > 22) {
                    play(footSound);
                    footTimer = 0;
                }
            }

            // Camera follows player.
            playerX = 180;

            if (attacking) {
                attackTime++;

                if (attackTime == 5) {
                    play(swordSound);

                    if (Math.abs(enemyX - playerX) < 230) {
                        enemyHP -= 25;
                        play(hitSound);
                    }
                }

                if (attackTime > 14) {
                    attacking = false;
                    attackTime = 0;
                }
            }

            enemyX = 750 - worldX % 350;

            if (enemyHP <= 0) {
                score += 100;
                nextLevel();
            }

            if (enemyCooldown > 0)
                enemyCooldown--;

            if (enemyCooldown == 0 &&
                Math.abs(enemyX - playerX) < 85 &&
                !attacking) {

                playerHP -= level >= 8 ? 8 : 5;
                enemyCooldown = 65;
                play(hitSound);
            }

            if (playerHP <= 0)
                gameOver = true;
        }

        void nextLevel() {
            if (level >= 10) {
                victory = true;
                play(victorySound);
                return;
            }

            level++;
            enemyHP = 50 + level * 15;
            playerHP = Math.min(100, playerHP + 25);
            worldX = 0;
            enemyX = 750;
            play(roarSound);
        }

        void drawGame() {
            if (!holder.getSurface().isValid())
                return;

            canvas = holder.lockCanvas();

            if (canvas == null)
                return;

            int w = canvas.getWidth();
            int h = canvas.getHeight();

            drawBackground(w,h);

            if (!started) {
                drawStart(w,h);
            } else if (victory) {
                drawVictory(w,h);
            } else if (gameOver) {
                drawGameOver(w,h);
            } else {
                drawWorld(w,h);
                drawPlayer(w,h);
                drawEnemy(w,h);
                drawHUD(w,h);
                drawControls(w,h);
            }

            holder.unlockCanvasAndPost(canvas);
        }

        void color(int c) {
            p.setColor(c);
            p.setStyle(Paint.Style.FILL);
        }

        void text(String s,float x,float y,
                  int size,int c) {
            p.setTextSize(size);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setColor(c);
            canvas.drawText(s,x,y,p);
        }

        void drawBackground(int w,int h) {
            p.setShader(new LinearGradient(
                0,0,0,h,
                Color.rgb(20,35,65),
                Color.rgb(5,12,20),
                Shader.TileMode.CLAMP
            ));

            canvas.drawRect(0,0,w,h,p);
            p.setShader(null);

            color(Color.rgb(65,90,50));
            canvas.drawRect(0,h*0.72f,w,h,p);
        }

        void drawStart(int w,int h) {
            text("KINGDOM RESCUE",
                w/2-190,h/3,45,Color.WHITE);

            text("Petualangan Menyelamatkan Putri",
                w/2-210,h/3+60,22,Color.YELLOW);

            button(w/2-110,h/2,220,65,
                "MULAI PETUALANGAN");

            text("10 LEVEL • SWORD • DRAGON",
                w/2-175,h/2+110,18,Color.WHITE);
        }

        void drawWorld(int w,int h) {
            float ground = h*0.72f;

            // Distant mountains.
            color(Color.rgb(55,65,80));

            Path mountain = new Path();
            mountain.moveTo(0,ground);
            mountain.lineTo(w*0.25f,ground-160);
            mountain.lineTo(w*0.48f,ground);
            mountain.lineTo(w*0.7f,ground-190);
            mountain.lineTo(w,ground);
            mountain.close();
            canvas.drawPath(mountain,p);

            // Trees.
            for (int i=0;i<9;i++) {
                float x = (i*180-worldX%1800+w)%w;
                color(Color.rgb(75,45,25));
                canvas.drawRect(x,ground-100,
                    x+16,ground,p);

                color(Color.rgb(20,100,40));
                canvas.drawCircle(x+8,ground-115,
                    48,p);
            }

            // Ground texture.
            color(Color.rgb(75,90,45));
            canvas.drawRect(0,ground,w,h,p);

            // Obstacles.
            for (int i=0;i<obstacles.length;i++) {
                float x = obstacles[i]-worldX%2800;
                if (x > -60 && x < w+60) {
                    color(Color.DKGRAY);
                    canvas.drawRoundRect(
                        x,ground-35,x+60,ground,
                        10,10,p
                    );
                }
            }

            text(locations[level-1],
                25,55,24,Color.WHITE);
        }

        void drawPlayer(int w,int h) {
            float x=playerX;
            float y=h*0.72f+playerY;

            int step = moving ?
                (int)(Math.sin(frame*0.25)*10) : 0;

            // Legs.
            color(Color.rgb(35,40,60));
            canvas.drawRect(x-15,y-65,
                x-5,y+step,p);
            canvas.drawRect(x+5,y-65,
                x+15,y-step,p);

            // Body.
            color(Color.rgb(35,80,160));
            canvas.drawRoundRect(
                x-23,y-115,x+23,y-58,
                8,8,p
            );

            // Head.
            color(Color.rgb(220,170,120));
            canvas.drawCircle(x,y-135,18,p);

            // Helmet.
            color(Color.LTGRAY);
            canvas.drawArc(
                x-19,y-153,x+19,y-120,
                180,180,true,p
            );

            // Sword.
            p.setStrokeWidth(6);
            p.setColor(Color.LTGRAY);

            float swordX = attacking ? x+90 : x+40;
            canvas.drawLine(x+15,y-95,
                swordX,y-140,p);

            p.setStrokeWidth(2);

            color(Color.YELLOW);
            canvas.drawCircle(x+15,y-95,5,p);
        }

        void drawEnemy(int w,int h) {
            float x=enemyX;
            float y=h*0.72f;

            int c = level == 10 ?
                Color.rgb(170,25,20) :
                Color.rgb(100,40,40);

            color(c);

            float size = level == 10 ? 75 : 38;

            canvas.drawOval(
                x-size/2,y-size*1.5f,
                x+size/2,y-size/2,p
            );

            color(Color.RED);
            canvas.drawCircle(x-12,y-size*1.2f,
                5,p);
            canvas.drawCircle(x+12,y-size*1.2f,
                5,p);

            if (level >= 8) {
                color(Color.rgb(120,30,20));
                canvas.drawOval(
                    x-100,y-size,
                    x-25,y-size-55,p
                );
            }

            text(enemies[level-1],
                x-70,y-size*1.7f,16,Color.WHITE);

            // Enemy health bar.
            color(Color.DKGRAY);
            canvas.drawRect(x-45,y-size*2-15,
                x+45,y-size*2-5,p);

            color(Color.RED);
            canvas.drawRect(x-45,y-size*2-15,
                x-45+90*Math.max(0,enemyHP)/
                (50+level*15),
                y-size*2-5,p);
        }

        void drawHUD(int w,int h) {
            text("LEVEL "+level+"/10",
                25,95,22,Color.YELLOW);

            text("SKOR: "+score,
                25,125,17,Color.WHITE);

            text("HP PEMAIN",
                25,165,16,Color.WHITE);

            color(Color.DKGRAY);
            canvas.drawRect(25,175,225,193,p);

            color(Color.GREEN);
            canvas.drawRect(25,175,
                25+200*playerHP/100f,
                193,p);
        }

        void button(float x,float y,float w,
                    float h,String label) {
            color(Color.rgb(130,85,25));
            canvas.drawRoundRect(
                x,y,x+w,y+h,15,15,p
            );

            text(label,x+12,y+h/2+8,
                18,Color.WHITE);
        }

        void drawControls(int w,int h) {
            button(30,h-100,105,65,"KIRI");
            button(150,h-100,105,65,"KANAN");
            button(w-260,h-100,105,65,"LOMPAT");
            button(w-130,h-100,105,65,"PEDANG");
        }

        void drawVictory(int w,int h) {
            text("PUTRI BERHASIL DISELAMATKAN!",
                w/2-250,h/2,30,Color.YELLOW);
            text("KERAJAAN KEMBALI DAMAI",
                w/2-200,h/2+65,24,Color.WHITE);
            button(w/2-100,h/2+110,200,60,
                "SELESAI");
        }

        void drawGameOver(int w,int h) {
            text("PETUALANGAN BERAKHIR",
                w/2-210,h/2,30,Color.RED);
            text("Skor: "+score,
                w/2-65,h/2+55,24,Color.WHITE);
            button(w/2-100,h/2+100,200,60,
                "ULANGI");
        }

        @Override
        public boolean onTouchEvent(
                android.view.MotionEvent e) {

            float x=e.getX();
            float y=e.getY();
            int action=e.getAction();

            int w=getWidth();
            int h=getHeight();

            if (action==MotionEvent.ACTION_DOWN) {

                if (!started) {
                    started=true;
                    return true;
                }

                if (victory || gameOver) {
                    if (y>h/2) {
                        level=1;
                        playerHP=100;
                        enemyHP=50;
                        score=0;
                        worldX=0;
                        victory=false;
                        gameOver=false;
                    }
                    return true;
                }

                if (y>h-130) {
                    if (x<140) {
                        moving=true;
                        worldX=Math.max(0,worldX-20);
                    }
                    else if (x<280) {
                        moving=true;
                        worldX+=20;
                    }
                    else if (x<w-130) {
                        if (!jumping) {
                            jumping=true;
                            velocity=-16;
                            play(jumpSound);
                        }
                    }
                    else {
                        attacking=true;
                        attackTime=0;
                    }
                }
            }

            if (action==MotionEvent.ACTION_UP ||
                action==MotionEvent.ACTION_CANCEL) {
                moving=false;
            }

            return true;
        }
    }
}
