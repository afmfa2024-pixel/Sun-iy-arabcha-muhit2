package com.example.arabmuhit;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_SPEECH = 202;
    private TextView hudBox, logBox;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hudBox = findViewById(R.id.hudBox);
        logBox = findViewById(R.id.logBox);
        Button btnSpeakUz = findViewById(R.id.btnSpeakUz);
        Button btnSura1 = findViewById(R.id.btnSura1);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 10);
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(new Locale("ar"));
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });

        btnSpeakUz.setOnClickListener(v -> startUzSpeech());
        btnSura1.setOnClickListener(v -> {
            String ar = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ";
            hudBox.setText("HUD: " + ar);
            logBox.setText("Sura 1 — O'zbekcha: Mehribon va rahmli Alloh nomi bilan.");
            speakArabic(ar);
        });
    }

    private void startUzSpeech() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ");
        startActivityForResult(intent, REQ_SPEECH);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) {
                String uz = matches.get(0);
                String arReply = mapQuickPhrase(uz);
                hudBox.setText("HUD (AR): " + arReply);
                logBox.setText("Siz (UZ): " + uz + "\nArabcha: " + arReply);
                speakArabic(arReply);
            }
        }
    }

    private String mapQuickPhrase(String uz) {
        String s = uz.toLowerCase(Locale.ROOT);
        if (s.contains("salom")) return "السَّلَامُ عَلَيْكُمْ";
        if (s.contains("rahmat")) return "شُكْرًا لَك";
        if (s.contains("qayer")) return "أَيْنَ";
        return "مَرْحَبًا بِك";
    }

    private void speakArabic(String text) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ar_speech");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
