package com.overdevx.pdfviewer;

import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBirthdate;
    private AppCompatButton btnFind, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textZodiacResult;
    private String resultText = "";

    private Calendar selectedDate = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBirthdate = findViewById(R.id.editTextBirthdate);
        btnFind = findViewById(R.id.btnFindZodiac);
        btnCopy = findViewById(R.id.btnCopyZodiacMark);
        btnShare = findViewById(R.id.btnShareZodiacMark);
        btnReset = findViewById(R.id.btnResetZodiacMark);
        resultCard = findViewById(R.id.resultCardZodiacMark);
        textZodiacResult = findViewById(R.id.textZodiacResult);

        resultCard.setVisibility(View.VISIBLE);
        textZodiacResult.setText("Your star sign & traits will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        editTextBirthdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int y = selectedDate.get(Calendar.YEAR);
                int m = selectedDate.get(Calendar.MONTH);
                int d = selectedDate.get(Calendar.DAY_OF_MONTH);
                DatePickerDialog dialog = new DatePickerDialog(MainActivity.this, (dpView, year, month, day) -> {
                    selectedDate.set(year, month, day);
                    editTextBirthdate.setText(sdf.format(selectedDate.getTime()));
                }, y, m, d);
                dialog.show();
            }
        });

        btnFind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showZodiac();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void showZodiac() {
        String bdate = editTextBirthdate.getText().toString().trim();

        if (bdate.isEmpty()) {
            Toast.makeText(this, "Please select your birthdate.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date dob = sdf.parse(bdate);
            Calendar cal = Calendar.getInstance();
            cal.setTime(dob);

            int month = cal.get(Calendar.MONTH) + 1; // Calendar.MONTH is 0-based
            int day = cal.get(Calendar.DAY_OF_MONTH);

            String sign = getZodiacSign(month, day);
            String traits = zodiacTraits(sign);

            resultText = "Sign: " + sign + "\nTraits: " + traits;
            textZodiacResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            // Do not clear input
        } catch (Exception e) {
            Toast.makeText(this, "Enter date as YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
        }
    }

    private String getZodiacSign(int month, int day) {
        // Zodiac date ranges (Western: Aries–Pisces)
        if ((month == 1 && day >= 20) || (month == 2 && day <= 18))
            return "Aquarius";
        else if ((month == 2 && day >= 19) || (month == 3 && day <= 20))
            return "Pisces";
        else if ((month == 3 && day >= 21) || (month == 4 && day <= 19))
            return "Aries";
        else if ((month == 4 && day >= 20) || (month == 5 && day <= 20))
            return "Taurus";
        else if ((month == 5 && day >= 21) || (month == 6 && day <= 20))
            return "Gemini";
        else if ((month == 6 && day >= 21) || (month == 7 && day <= 22))
            return "Cancer";
        else if ((month == 7 && day >= 23) || (month == 8 && day <= 22))
            return "Leo";
        else if ((month == 8 && day >= 23) || (month == 9 && day <= 22))
            return "Virgo";
        else if ((month == 9 && day >= 23) || (month == 10 && day <= 22))
            return "Libra";
        else if ((month == 10 && day >= 23) || (month == 11 && day <= 21))
            return "Scorpio";
        else if ((month == 11 && day >= 22) || (month == 12 && day <= 21))
            return "Sagittarius";
        else
            return "Capricorn";
    }

    private String zodiacTraits(String sign) {
        switch (sign) {
            case "Aries": return "Energetic, courageous, adventurous";
            case "Taurus": return "Reliable, patient, determined";
            case "Gemini": return "Adaptable, outgoing, smart";
            case "Cancer": return "Caring, intuitive, loyal";
            case "Leo": return "Confident, creative, generous";
            case "Virgo": return "Practical, analytical, kind";
            case "Libra": return "Diplomatic, fair-minded, social";
            case "Scorpio": return "Passionate, resourceful, brave";
            case "Sagittarius": return "Optimistic, honest, curious";
            case "Capricorn": return "Disciplined, responsible, ambitious";
            case "Aquarius": return "Independent, original, visionary";
            case "Pisces": return "Compassionate, artistic, wise";
            default: return "Unique & special!";
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ZodiacMark Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBirthdate.setText("");
        resultText = "";
        textZodiacResult.setText("Your star sign & traits will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}