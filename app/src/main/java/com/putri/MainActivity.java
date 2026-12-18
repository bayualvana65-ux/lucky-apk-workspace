package com.putri;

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
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );
        game = new GameView(this);
        setContentView(game);
    }

    @Override
    protected void onPause() {
        super.onPause();
        game.stopSounds();
    }

    class GameView extends View {

        Canvas c;
        Paint p = new Paint(3);
        Random random = new Random();

        int level = 1;
        int hp = 100;
        int enemyHP = 100;
        int gold = 0;
        int scene = 0;

        float playerX = 0;
        float playerY = 0;
        float enemyX = 0;

        String location = "HUTAN TERLARANG";
        String enemy = "SERIGALA BUAS";
        String message = "Selamatkan Putri Kerajaan!";
        String direction = "LURUS";

        boolean fighting = false;
        boolean gameOver = false;
        boolean victory = false;

        MediaPlayer walkSound;
        MediaPlayer swordSound;

        long lastAttack = 0;

        GameView(Context context) {
            super(context);

            setLayerType(View.LAYER_TYPE_SOFTWARE, null);

            int walkId = getResources().getIdentifier(
                "langkah_kaki_di_tanah",
                "raw", getPackageName());

            int swordId = getResources().getIdentifier(
                "ayunan_pedang1",
                "raw", getPackageName());

            if (walkId != 0) {
                walkSound = MediaPlayer.create(context, walkId);
                if (walkSound != null) {
                    walkSound.setLooping(true);
                }
            }

            if (swordId != 0) {
                swordSound = MediaPlayer.create(context, swordId);
            }
        }

        void stopSounds() {
            if (walkSound != null && walkSound.isPlaying())
                walkSound.pause();
        }

        void playWalk() {
            if (walkSound != null && !walkSound.isPlaying()) {
                walkSound.start();
            }
        }

        void stopWalk() {
            if (walkSound != null && walkSound.isPlaying()) {
                walkSound.pause();
            }
        }

        void playSword() {
            if (swordSound != null) {
                if (swordSound.isPlaying()) {
                    swordSound.seekTo(0);
                } else {
                    swordSound.start();
                }
            }
        }

        void color(int color) {
            p.setColor(color);
        }

        void text(String s, float x, float y, int size,
                  int color) {
            p.setColor(color);
            p.setTextSize(size);
            p.setTypeface(Typeface.create(
                "sans-serif-condensed", Typeface.BOLD));
            c.drawText(s, x, y, p);
        }

        void rect(float x, float y, float w, float h,
                  int color) {
            p.setColor(color);
            c.drawRect(x, y, x+w, y+h, p);
        }

        void circle(float x, float y, float r, int color) {
            p.setColor(color);
            c.drawCircle(x, y, r, p);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            c = canvas;

            float w = getWidth();
            float h = getHeight();

            drawBackground(w,h);

            if (gameOver) {
                drawEnd("PETUALANGAN BERAKHIR",
                    "Pahlawan telah gugur.");
                return;
            }

            if (victory) {
                drawEnd("PUTRI BERHASIL DISELAMATKAN!",
                    "Kerajaan kembali damai.");
                return;
            }

            drawHUD(w,h);
            drawPlayer(w,h);

            if (fighting) {
                drawEnemy(w,h);
                drawCombatControls(w,h);
            } else {
                drawObstacles(w,h);
                drawTravelControls(w,h);
            }

            invalidate();
        }

        void drawBackground(float w,float h) {

            int sky = Color.rgb(12,20,30);
            int ground = Color.rgb(45,54,39);

            rect(0,0,w,h,sky);
            rect(0,h*.58f,w,h*.42f,ground);

            if (level <= 3) {
                location = "HUTAN TERLARANG";

                for (int i=0;i<9;i++) {
                    float x = i*w/8;
                    rect(x,h*.25f,20,h*.4f,
                        Color.rgb(42,32,25));
                    circle(x+10,h*.22f,48,
                        Color.rgb(17,58,35));
                }

            } else if (level <= 6) {
                location = "GOA KERAJAAN GELAP";

                rect(0,0,w,h*.28f,
                    Color.rgb(30,29,38));

                for (int i=0;i<8;i++) {
                    float x = i*w/7;
                    circle(x,h*.10f,35,
                        Color.rgb(48,44,57));
                }

            } else {
                location = "KASTIL KERAJAAN KEGELAPAN";

                rect(0,h*.12f,w,h*.5f,
                    Color.rgb(35,30,48));

                for(int i=0;i<5;i++) {
                    rect(i*w/5,h*.1f,35,h*.4f,
                        Color.rgb(63,48,60));
                }
            }

            // Jalan petualangan
            p.setColor(Color.rgb(105,91,69));
            Path path = new Path();
            path.moveTo(w*.32f,h);
            path.lineTo(w*.43f,h*.48f);
            path.lineTo(w*.58f,h*.48f);
            path.lineTo(w*.72f,h);
            path.close();
            c.drawPath(path,p);

        }

        void drawHUD(float w,float h) {
            rect(0,0,w,95,Color.argb(220,0,0,0));

            text("LEVEL "+level+"/10",20,30,20,
                Color.YELLOW);

            text("NYAWA: "+hp,20,62,18,
                Color.WHITE);

            text(location,w*.48f,35,18,
                Color.CYAN);

            text("EMAS: "+gold,w*.48f,65,17,
                Color.YELLOW);

            text("MISI: SELAMATKAN PUTRI RAJA",
                20,88,13,Color.WHITE);
        }

        void drawPlayer(float w,float h) {

            float x=w*.5f;
            float y=h*.69f;

            // Bayangan
            circle(x,y+48,24,
                Color.argb(100,0,0,0));

            // Tubuh
            rect(x-14,y-10,28,43,
                Color.rgb(35,65,120));

            // Kepala
            circle(x,y-30,17,
                Color.rgb(224,174,130));

            // Helm
            p.setColor(Color.rgb(160,160,170));
            c.drawArc(x-18,y-49,x+18,y-15,
                180,180,true,p);

            // Pedang
            rect(x+16,y-20,5,48,
                Color.LTGRAY);

            rect(x+8,y+20,22,5,
                Color.YELLOW);
        }

        void drawObstacles(float w,float h) {
            text("RINTANGAN PERJALANAN",
                20,h*.40f,16,Color.WHITE);

            String[] obstacles = {
                "BATU BESAR",
                "SUNGAI DERAS",
                "JEMBATAN RUSAK",
                "POHON TUMBANG",
                "JALAN BERDURI"
            };

            text(obstacles[(level-1)%5],
                w*.34f,h*.49f,18,Color.YELLOW);
        }

        void drawEnemy(float w,float h) {

            String[] enemies = {
                "SERIGALA BUAS",
                "BERUANG PEMANGSA",
                "MONSTER HUTAN",
                "KELELAWAR RAKSASA",
                "RAJA MONSTER",
                "PENJAGA KASTIL",
                "NAGA HITAM",
                "NAGA API",
                "RAJA KEGELAPAN",
                "NAGA TERAKHIR"
            };

            enemy = enemies[level-1];

            text("MUSUH: "+enemy,20,h*.22f,20,
                Color.RED);

            circle(w*.5f,h*.39f,48,
                Color.rgb(110,30,35));

            circle(w*.46f,h*.37f,8,
                Color.YELLOW);

            circle(w*.54f,h*.37f,8,
                Color.YELLOW);

            rect(w*.42f,h*.43f,65,9,
                Color.BLACK);

            // Bar nyawa musuh
            rect(w*.2f,h*.13f,w*.6f,13,
                Color.DKGRAY);

            rect(w*.2f,h*.13f,
                w*.6f*enemyHP/100f,13,
                Color.RED);

            text("HP MUSUH: "+enemyHP,
                20,h*.11f,15,Color.WHITE);
        }

        void drawTravelControls(float w,float h) {

            float y=h*.87f;

            button("KIRI",w*.08f,y,90,55);
            button("LURUS",w*.37f,y,100,55);
            button("KANAN",w*.72f,y,90,55);
        }

        void drawCombatControls(float w,float h) {

            float y=h*.87f;

            button("SERANG",w*.10f,y,110,58);
            button("BERTAHAN",w*.60f,y,130,58);
        }

        void button(String s,float x,float y,
                    float width,float height) {

            p.setColor(Color.rgb(40,50,65));
            c.drawRoundRect(x,y,x+width,y+height,
                15,15,p);

            p.setColor(Color.WHITE);
            p.setTextSize(17);
            c.drawText(s,x+12,y+height/2+6,p);
        }

        void drawEnd(String title,String subtitle) {
            rect(0,0,getWidth(),getHeight(),
                Color.rgb(12,10,20));

            text(title,25,getHeight()*.43f,24,
                Color.YELLOW);

            text(subtitle,25,getHeight()*.50f,19,
                Color.WHITE);

            button("MAIN LAGI",
                getWidth()*.35f,getHeight()*.65f,
                130,60);
        }

        void nextLevel() {
            level++;

            if (level>10) {
                victory=true;
                stopWalk();
                return;
            }

            fighting=false;
            enemyHP=100;
            gold+=50;

            message="Musuh berikutnya menunggu!";
        }

        void attack() {
            long now=System.currentTimeMillis();

            if(now-lastAttack<600) return;
            lastAttack=now;

            playSword();

            enemyHP-=25;

            if(enemyHP<=0) {
                enemyHP=0;
                nextLevel();
            }

            invalidate();
        }

        void move(String dir) {

            if(fighting || gameOver || victory)
                return;

            direction=dir;
            playWalk();

            if(dir.equals("LURUS")) {
                scene++;
                if(scene>=2) {
                    scene=0;
                    fighting=true;
                    stopWalk();
                }
            } else {
                hp-=5;
                message="Kamu melewati jalan berbahaya!";
                if(hp<=0) gameOver=true;
            }

            invalidate();
        }

        @Override
        public boolean onTouchEvent(
            android.view.MotionEvent e) {

            if(e.getAction()!=MotionEvent.ACTION_DOWN)
                return true;

            float x=e.getX();
            float y=e.getY();
            float w=getWidth();
            float h=getHeight();

            if(gameOver || victory) {
                if(y>h*.60f) {
                    level=1;
                    hp=100;
                    gold=0;
                    enemyHP=100;
                    scene=0;
                    fighting=false;
                    gameOver=false;
                    victory=false;
                }
                invalidate();
                return true;
            }

            if(fighting) {

                if(y>h*.72f) {

                    if(x<w*.5f) {
                        attack();
                    } else {
                        hp-=5;
                        message="Kamu menangkis serangan!";
                    }

                } else {
                    hp-=8;
                }

                if(hp<=0) gameOver=true;

            } else if(y>h*.75f) {

                if(x<w*.30f) {
                    move("KIRI");
                } else if(x<w*.68f) {
                    move("LURUS");
                } else {
                    move("KANAN");
                }
            }

            invalidate();
            return true;
        }
    }
}
