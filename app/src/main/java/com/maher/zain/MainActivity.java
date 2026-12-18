package com.maher.zain;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout main;
    TextView title, question, scoreText, progress, feedback;
    Button[] answers = new Button[4];
    Button nextButton;

    int index = 0;
    int score = 0;
    boolean answered = false;

    String[][] questions = {
        {"Lagu 'Insha Allah' dipopulerkan oleh siapa?",
         "Maher Zain", "Sami Yusuf", "Mishary Rashid", "Harris J", "0"},

        {"Apa judul lagu Maher Zain yang berarti 'Terima Kasih'?",
         "For the Rest of My Life", "Thank You Allah", "Number One For Me", "Mawlaya", "1"},

        {"Lagu 'Baraka Allahu Lakuma' bertema tentang apa?",
         "Persahabatan", "Pernikahan", "Perjalanan", "Pendidikan", "1"},

        {"Apa judul lagu Maher Zain yang menceritakan kasih sayang seorang ibu?",
         "Number One For Me", "The Chosen One", "Open Your Eyes", "Medina", "0"},

        {"Lagu 'Ya Nabi Salam Alayka' ditujukan sebagai ungkapan cinta kepada siapa?",
         "Orang tua", "Sahabat", "Nabi Muhammad SAW", "Guru", "2"},

        {"Apa judul lagu Maher Zain yang mengajak pendengar untuk bersyukur kepada Allah?",
         "Thank You Allah", "Freedom", "One Big Family", "Hold My Hand", "0"},

        {"Lagu 'The Chosen One' menceritakan tentang siapa?",
         "Nabi Musa AS", "Nabi Muhammad SAW", "Nabi Isa AS", "Nabi Ibrahim AS", "1"},

        {"Apa judul lagu Maher Zain yang bertema kebebasan?",
         "Mawlaya", "Awaken", "Freedom", "Guide Me All The Way", "2"},

        {"Lagu 'For the Rest of My Life' bertema tentang apa?",
         "Cinta dan komitmen", "Persahabatan", "Perjalanan", "Olahraga", "0"},

        {"Apa judul lagu Maher Zain yang menyebut kota suci Madinah?",
         "Medina", "Insya Allah", "Rahmatun Lil'Alameen", "Palestine", "0"},

        {"Apa judul lagu Maher Zain yang bertema keluarga dan kebersamaan?",
         "One Big Family", "Always Be There", "Mawlaya", "So Soon", "0"},

        {"Lagu 'Assalamu Alayka' menggunakan ungkapan salam yang berarti apa?",
         "Selamat pagi", "Semoga keselamatan tercurah kepadamu", "Terima kasih", "Selamat tinggal", "1"},

        {"Apa judul lagu Maher Zain yang berisi permohonan petunjuk?",
         "Guide Me All The Way", "Number One For Me", "Freedom", "Awaken", "0"},

        {"Apa judul lagu Maher Zain yang bertema tentang Palestina?",
         "Palestine", "Medina", "Baraka Allahu Lakuma", "One Big Family", "0"},

        {"Siapakah penyanyi lagu 'Rahmatun Lil'Alameen'?",
         "Sami Yusuf", "Maher Zain", "Harris J", "Mesut Kurtis", "1"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(15);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackground(bg(Color.rgb(25, 130, 100), 25));
        return b;
    }

    void base() {
        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setGravity(Gravity.CENTER);
        main.setPadding(22, 25, 22, 25);
        main.setBackgroundColor(Color.rgb(12, 27, 43));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(main);
        setContentView(scroll);
    }

    void showHome() {
        base();

        TextView logo = text("♪", 75, Color.rgb(50, 220, 170));
        main.addView(logo);

        title = text("KUIS MAHER ZAIN", 27, Color.WHITE);
        main.addView(title);

        TextView subtitle = text(
            "Uji pengetahuanmu tentang lagu-lagu islami Maher Zain!",
            16, Color.LTGRAY);
        subtitle.setPadding(10, 20, 10, 30);
        main.addView(subtitle);

        TextView info = text(
            "15 PERTANYAAN\n4 PILIHAN JAWABAN\nSKOR OTOMATIS",
            17, Color.rgb(100, 220, 180));
        info.setPadding(10, 20, 10, 35);
        main.addView(info);

        Button start = button("MULAI KUIS");
        main.addView(start, new LinearLayout.LayoutParams(
            -1, 60));

        start.setOnClickListener(v -> {
            index = 0;
            score = 0;
            showQuiz();
        });
    }

    void showQuiz() {
        base();
        answered = false;

        title = text("♪ KUIS MAHER ZAIN", 23, Color.WHITE);
        main.addView(title);

        progress = text("", 15, Color.rgb(50, 220, 170));
        progress.setPadding(5, 20, 5, 10);
        main.addView(progress);

        scoreText = text("Skor: " + score, 16, Color.YELLOW);
        main.addView(scoreText);

        question = text("", 20, Color.WHITE);
        question.setPadding(12, 35, 12, 35);
        question.setBackground(bg(Color.rgb(28, 48, 66), 20));
        main.addView(question);

        feedback = text("", 16, Color.YELLOW);
        feedback.setPadding(5, 15, 5, 15);
        main.addView(feedback);

        for (int i = 0; i < 4; i++) {
            final int choice = i;

            answers[i] = button("");
            LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, 58);
            lp.setMargins(0, 7, 0, 7);
            main.addView(answers[i], lp);

            answers[i].setOnClickListener(v ->
                checkAnswer(choice));
        }

        nextButton = button("SOAL BERIKUTNYA");
        LinearLayout.LayoutParams np =
            new LinearLayout.LayoutParams(-1, 58);
        np.setMargins(0, 20, 0, 0);
        main.addView(nextButton, np);

        nextButton.setVisibility(View.GONE);
        nextButton.setOnClickListener(v -> {
            index++;
            if (index < questions.length) {
                showQuiz();
            } else {
                showResult();
            }
        });

        loadQuestion();
    }

    void loadQuestion() {
        String[] q = questions[index];

        progress.setText("PERTANYAAN " +
            (index + 1) + " / " + questions.length);

        question.setText(q[0]);

        for (int i = 0; i < 4; i++) {
            answers[i].setText(
                (char)('A' + i) + ". " + q[i + 1]);

            answers[i].setEnabled(true);
            answers[i].setBackground(
                bg(Color.rgb(25, 130, 100), 20));
        }

        feedback.setText("");
        scoreText.setText("Skor: " + score);
        nextButton.setVisibility(View.GONE);
    }

    void checkAnswer(int choice) {
        if (answered) return;

        answered = true;

        int correct = Integer.parseInt(
            questions[index][5]);

        if (choice == correct) {
            score += 10;
            feedback.setText("✓ BENAR! Hebat sekali!");
            feedback.setTextColor(
                Color.rgb(70, 255, 150));
        } else {
            feedback.setText(
                "✗ SALAH! Jawaban benar: " +
                questions[index][correct + 1]);
            feedback.setTextColor(Color.YELLOW);
        }

        for (int i = 0; i < 4; i++) {
            answers[i].setEnabled(false);

            if (i == correct) {
                answers[i].setBackground(
                    bg(Color.rgb(30, 160, 80), 20));
            } else if (i == choice) {
                answers[i].setBackground(
                    bg(Color.rgb(190, 55, 55), 20));
            }
        }

        scoreText.setText("Skor: " + score);
        nextButton.setVisibility(View.VISIBLE);

        if (index == questions.length - 1) {
            nextButton.setText("LIHAT HASIL");
        }
    }

    void showResult() {
        base();

        title = text("HASIL KUIS", 30, Color.WHITE);
        main.addView(title);

        TextView trophy = text("🏆", 75, Color.YELLOW);
        main.addView(trophy);

        TextView result = text(
            score + " / " + (questions.length * 10),
            38, Color.YELLOW);
        result.setPadding(10, 25, 10, 25);
        main.addView(result);

        int correct = score / 10;

        TextView message;

        if (score >= 130) {
            message = text("LUAR BIASA! Kamu penggemar sejati Maher Zain!", 18, Color.WHITE);
        } else if (score >= 90) {
            message = text("HEBAT! Pengetahuanmu sangat bagus!", 18, Color.WHITE);
        } else if (score >= 50) {
            message = text("BAGUS! Terus pelajari lagu-lagunya!", 18, Color.WHITE);
        } else {
            message = text("TETAP SEMANGAT! Coba lagi ya!", 18, Color.WHITE);
        }

        main.addView(message);

        TextView detail = text(
            "Jawaban benar: " + correct +
            "\nJawaban salah: " +
            (questions.length - correct),
            17, Color.LTGRAY);

        detail.setPadding(10, 25, 10, 25);
        main.addView(detail);

        Button replay = button("MAIN LAGI");
        main.addView(replay,
            new LinearLayout.LayoutParams(-1, 60));

        replay.setOnClickListener(v -> {
            index = 0;
            score = 0;
            showQuiz();
        });

        Button home = button("MENU UTAMA");
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, 60);
        lp.setMargins(0, 15, 0, 0);
        main.addView(home, lp);

        home.setOnClickListener(v -> showHome());
    }
}
