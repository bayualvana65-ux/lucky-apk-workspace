package com.jadi.tukang;

import android.graphics.Color;
            import android.os.Bundle;
            import android.view.Gravity;
            import android.widget.Button;
            import android.widget.LinearLayout;
            import android.widget.TextView;
            import android.widget.Toast;
            import androidx.appcompat.app.AppCompatActivity;

            public class MainActivity extends AppCompatActivity {
                @Override
                protected void onCreate(Bundle savedInstanceState) {
                    super.onCreate(savedInstanceState);

                    LinearLayout root = new LinearLayout(this);
                    root.setOrientation(LinearLayout.VERTICAL);
                    root.setGravity(Gravity.CENTER);
                    root.setPadding(48, 48, 48, 48);
                    root.setBackgroundColor(Color.parseColor("#0D1117"));

                    TextView title = new TextView(this);
                    title.setText(getString(R.string.app_name));
                    title.setTextSize(24f);
                    title.setTextColor(Color.WHITE);
                    title.setPadding(0, 0, 0, 32);
                    root.addView(title);

                    Button btnAction = new Button(this);
btnAction.setText("Klik Saya");
btnAction.setOnClickListener(v ->
    Toast.makeText(this, "Halo dari Lucky APK Builder!", Toast.LENGTH_SHORT).show()
);
root.addView(btnAction);

                    setContentView(root);
                }
            }uang = 500000
reputasi = 50
hari = 1
motor_pelanggan = [
{
"nama": "Honda Beat",

"nama": "Honda Beat",

"kerusakan": "Oli mesin habis",

"biaya": 50000
},
{
"nama": "Yamaha NMAX",

"kerusakan": "Aki soak",

"biaya": 150000
},
{
"nama": "Honda Vario",

"kerusakan": "Rem belakang blong",

"biaya": 100000
},
{
"nama": "Yamaha Mio",

"kerusakan": "Busi rusak",

"biaya": 75000
},
{
"nama": "Suzuki Satria",

"kerusakan": "Rantai kendur",

"biaya": 60000
},
{
"nama": "Kawasaki Ninja",