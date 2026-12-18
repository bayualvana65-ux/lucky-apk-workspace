package com.belajar;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView title, question, scoreText, progress;
    Button[] options = new Button[4];
    Button nextButton;

    int index = 0;
    int score = 0;
    boolean answered = false;

    String[][] quiz = {
        {"Siapakah nabi terakhir?",
         "Nabi Musa", "Nabi Isa", "Nabi Muhammad SAW", "Nabi Ibrahim", "C"},

        {"Berapa jumlah rukun Islam?",
         "3", "4", "5", "6", "C"},

        {"Apa kitab suci umat Islam?",
         "Injil", "Al-Qur'an", "Taurat", "Zabur", "B"},

        {"Siapakah malaikat yang menyampaikan wahyu?",
         "Mikail", "Israfil", "Izrail", "Jibril", "D"},

        {"Berapa jumlah rukun iman?",
         "4", "5", "6", "7", "C"},

        {"Apa nama bulan diwajibkannya puasa?",
         "Syawal", "Ramadan", "Muharam", "Rajab", "B"},

        {"Ke arah manakah umat Islam menghadap ketika salat?",
         "Madinah", "Yerusalem", "Ka'bah", "Mesir", "C"},

        {"Berapa kali salat wajib dalam sehari semalam?",
         "3 kali", "4 kali", "5 kali", "6 kali", "C"},

        {"Apa nama salat sebelum matahari terbit?",
         "Zuhur", "Asar", "Subuh", "Isya", "C"},

        {"Siapakah nabi yang membuat kapal besar?",
         "Nabi Nuh", "Nabi Yusuf", "Nabi Yunus", "Nabi Harun", "A"},

        {"Apa nama malam yang lebih baik dari seribu bulan?",
         "Malam Jumat", "Lailatul Qadar", "Malam Nisfu Syaban", "Malam Idulfitri", "B"},

        {"Surah pertama dalam Al-Qur'an adalah?",
         "Al-Baqarah", "An-Nas", "Al-Fatihah", "Al-Ikhlas", "C"},

        {"Berapa jumlah surah dalam Al-Qur'an?",
         "110", "112", "113", "114", "D"},

        {"Siapakah nabi yang ditelan ikan besar?",
         "Nabi Yunus", "Nabi Ayub", "Nabi Idris", "Nabi Sulaiman", "A"},

        {"Apa nama ibadah mengelilingi Ka'bah?",
         "Sa'i", "Tawaf", "Wukuf", "Tahallul", "B"},

        {"Siapakah istri pertama Nabi Muhammad SAW?",
         "Aisyah", "Hafshah", "Khadijah", "Zainab", "C"},

        {"Apa nama hari raya setelah Ramadan?",
         "Iduladha", "Idulfitri", "Tahun Baru Islam", "Maulid Nabi", "B"},

        {"Apa arti dari Bismillahirrahmanirrahim?",
         "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang",
         "Segala puji bagi Allah",
         "Allah Maha Besar",
         "Tiada Tuhan selain Allah", "A"},

        {"Siapakah nabi yang mendapat mukjizat membelah laut?",
         "Nabi Isa", "Nabi Musa", "Nabi Ibrahim", "Nabi Adam", "B"},

        {"Apa nama ibadah mengeluarkan sebagian harta untuk yang berhak?",
         "Puasa", "Salat", "Zakat", "Haji", "C"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    GradientDrawable background(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        return bg;
    }

    TextView makeText(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(16, 16, 16, 16);
        return t;
    }

    Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(background(Color.rgb(22, 120, 79), 24));
        return b;
    }

    void setup(String heading) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 22);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(239, 248, 241));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView header = makeText(
            heading, 25, Color.rgb(15, 85, 58)
        );
        header.setTypeface(null, Typeface.BOLD);

        content.addView(header);

        scroll.addView(content);
        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);

        title = header;
    }

    void showHome() {
        setup("🕌 KUIS ISLAMI");

        TextView welcome = makeText(
            "Assalamu'alaikum!\n\n" +
            "Selamat datang di permainan Kuis Tanya Jawab Islami.\n\n" +
            "Uji pengetahuanmu tentang Islam melalui 20 pertanyaan menarik.\n\n" +
            "Jawablah setiap pertanyaan dengan benar dan raih nilai terbaik!",
            17, Color.DKGRAY
        );

        root.addView(welcome);

        Button start = makeButton("MULAI PERMAINAN");
        root.addView(start, match());

        start.setOnClickListener(v -> {
            index = 0;
            score = 0;
            showQuiz();
        });
    }

    LinearLayout.LayoutParams match() {
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 12, 0, 12);
        return lp;
    }

    void showQuiz() {
        answered = false;
        setup("🕌 KUIS ISLAMI");

        progress = makeText(
            "Pertanyaan " + (index + 1) +
            " dari " + quiz.length,
            16, Color.rgb(22, 120, 79)
        );

        root.addView(progress);

        scoreText = makeText(
            "Skor: " + score, 17, Color.rgb(15, 85, 58)
        );

        root.addView(scoreText);

        question = makeText(
            quiz[index][0], 21, Color.BLACK
        );
        question.setTypeface(null, Typeface.BOLD);
        question.setBackground(background(Color.WHITE, 22));

        root.addView(question, match());

        String[] labels = {"A", "B", "C", "D"};

        for (int i = 0; i < 4; i++) {
            final int choice = i;

            options[i] = makeButton(
                labels[i] + ". " + quiz[index][i + 1]
            );

            root.addView(options[i], match());

            options[i].setOnClickListener(v ->
                checkAnswer(choice)
            );
        }

        nextButton = makeButton("PERTANYAAN SELANJUTNYA");
        nextButton.setVisibility(View.GONE);

        root.addView(nextButton, match());

        nextButton.setOnClickListener(v -> {
            index++;

            if (index < quiz.length) {
                showQuiz();
            } else {
                showResult();
            }
        });
    }

    void checkAnswer(int choice) {
        if (answered) return;

        answered = true;

        String[] labels = {"A", "B", "C", "D"};
        String correct = quiz[index][5];

        if (labels[choice].equals(correct)) {
            score += 5;

            Toast.makeText(this,
                "Alhamdulillah! Jawaban benar.",
                Toast.LENGTH_SHORT).show();

            options[choice].setBackground(
                background(Color.rgb(35, 160, 85), 24)
            );

        } else {
            Toast.makeText(this,
                "Belum tepat. Tetap semangat belajar!",
                Toast.LENGTH_SHORT).show();

            options[choice].setBackground(
                background(Color.rgb(190, 55, 55), 24)
            );

            int correctIndex =
                correct.equals("A") ? 0 :
                correct.equals("B") ? 1 :
                correct.equals("C") ? 2 : 3;

            options[correctIndex].setBackground(
                background(Color.rgb(35, 160, 85), 24)
            );
        }

        scoreText.setText("Skor: " + score);

        for (Button b : options) {
            b.setEnabled(false);
        }

        nextButton.setVisibility(View.VISIBLE);

        if (index == quiz.length - 1) {
            nextButton.setText("LIHAT HASIL");
        }
    }

    void showResult() {
        setup("🏆 HASIL PERMAINAN");

        int maxScore = quiz.length * 5;

        TextView result = makeText(
            "Alhamdulillah!\n\n" +
            "Permainan telah selesai.\n\n" +
            "Skor kamu:\n" +
            score + " / " + maxScore +
            "\n\n" +
            "Jawaban benar: " + (score / 5) +
            " dari " + quiz.length +
            "\n\n" +
            getMessage(),
            21, Color.rgb(15, 85, 58)
        );

        result.setTypeface(null, Typeface.BOLD);
        root.addView(result);

        Button again = makeButton("MAIN LAGI");
        root.addView(again, match());

        again.setOnClickListener(v -> {
            index = 0;
            score = 0;
            showQuiz();
        });

        Button exit = makeButton("KELUAR");
        root.addView(exit, match());

        exit.setOnClickListener(v -> finish());
    }

    String getMessage() {
        if (score == 100)
            return "Masya Allah! Luar biasa!\nPengetahuanmu sangat baik.";

        if (score >= 75)
            return "Masya Allah! Hasil yang bagus!\nTerus tingkatkan ilmu.";

        if (score >= 50)
            return "Bagus! Teruslah belajar dan memperdalam ilmu agama.";

        return "Tetap semangat!\nJangan berhenti belajar tentang Islam.";
    }
}
