
package com.shannu.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText input;
    private TextToSpeech tts;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(20, 16, 38));
        getWindow().setNavigationBarColor(Color.BLACK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 26, 22, 16);
        root.setBackgroundColor(Color.rgb(18, 15, 32));

        TextView title = new TextView(this);
        title.setText("✦ SHANNU AI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 8);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Hindi AI Assistant");
        subtitle.setTextColor(Color.rgb(190, 175, 235));
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(0, 24, 0, 12);
        scroll.addView(messages);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        addMessage("Namaste! Main Shannu AI hoon. Aapka swagat hai!", false);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Apna message likhiye...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);

        bar.addView(input,
            new LinearLayout.LayoutParams(0, 54, 1));

        Button send = new Button(this);
        send.setText("Send");
        bar.addView(send,
            new LinearLayout.LayoutParams(-2, 54));

        root.addView(bar);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("hi", "IN"));
            }
        });

        send.setOnClickListener(v -> {
            String q = input.getText().toString().trim();

            if (q.isEmpty()) return;

            addMessage(q, true);
            input.setText("");

            String reply =
                "Aapka message mil gaya! Main Shannu AI ka demo version hoon. Online AI abhi connect nahi hai.";

            addMessage(reply, false);

            if (tts != null) {
                tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "reply");
            }
        });

        Button voice = new Button(this);
        voice.setText("Test Hindi Voice");
        root.addView(voice);

        voice.setOnClickListener(v -> {
            if (tts != null) {
                tts.speak("Namaste, main Shannu hoon.",
                    TextToSpeech.QUEUE_FLUSH, null, "test");
            }
        });

        setContentView(root);
    }

    private void addMessage(String text, boolean user) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(16);
        bubble.setTextColor(Color.WHITE);
        bubble.setPadding(16, 12, 16, 12);

        bubble.setBackgroundColor(user
            ? Color.rgb(85, 55, 145)
            : Color.rgb(47, 39, 70));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);

        lp.setMargins(0, 7, 0, 7);
        bubble.setLayoutParams(lp);
        messages.addView(bubble);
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
