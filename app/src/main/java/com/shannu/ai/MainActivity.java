package com.shannu.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.JavascriptInterface;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.speech.tts.TextToSpeech;
import android.speech.RecognizerIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.app.Activity;


import org.json.JSONObject;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private LinearLayout messages;
    private EditText input;
    private TextToSpeech tts;
    private ScrollView scroll;
    private Button send;
    private Button mic;
    private static final int SPEECH_REQUEST = 101;
    private TextView thinkingMessage;
    private WebView avatarView;
    private boolean ttsReady = false;
    private SharedPreferences settings;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
            private static final String SERVER_URL = new String(new char[]{104,116,116,112,115,58,47,47,115,104,97,110,110,117,45,97,105,45,115,101,114,118,101,114,46,111,110,114,101,110,100,101,114,46,99,111,109}) + "/chat";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,
                android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setNavigationBarColor(Color.BLACK);
        settings = getSharedPreferences("shannu_settings", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(4, 4, 4, 4);
        root.setBackgroundColor(Color.rgb(18, 15, 32));

        avatarView = new WebView(this);
        avatarView.setBackgroundColor(Color.rgb(18, 15, 32));
        WebSettings webSettings = avatarView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowContentAccess(true);
        avatarView.setWebChromeClient(new android.webkit.WebChromeClient() {
    @Override
    public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
        android.util.Log.e("SHANNU_WEB", message.message() + " Line: " + message.lineNumber());
        return true;
    }
});
        avatarView.addJavascriptInterface(new AvatarBridge(), "ShannuBridge");
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 6f);
        root.addView(avatarView, avatarParams);
        avatarView.loadUrl("file:///android_asset/avatar.html");

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(0, 20, 0, 12);
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 2f));

        addMessage("Namaste! Main Shannu AI hoon. Aapka swagat hai!", false);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Apna message likhiye...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);
        input.setTextSize(16);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        input.setPadding(10, 4, 10, 4);
        bar.addView(input, new LinearLayout.LayoutParams(0, 46, 1));

        mic = new Button(this);
        mic.setText("🎤");
        bar.addView(mic, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, 46));

        send = new Button(this);
        send.setText("SEND");
        bar.addView(send, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, 46));
        root.addView(bar);

        Button voice = new Button(this);
        voice.setText("TEST HINDI VOICE");
        root.addView(voice, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 42));

        Button settingsButton = new Button(this);
        settingsButton.setText("⚙ SETTINGS");
        root.addView(settingsButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 42));
        settingsButton.setOnClickListener(v -> showSettings());
        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                String language = settings.getString("language", "Hindi");
                int result = language.equals("English")
                        ? tts.setLanguage(Locale.US)
                        : tts.setLanguage(new Locale("hi", "IN"));
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
                if (ttsReady) {
                    tts.setPitch(settings.getFloat("pitch", 1.12f));
                    tts.setSpeechRate(settings.getFloat("speed", 0.82f));
                }
            }
        });

        mic.setOnClickListener(v -> startHindiListening());

        send.setOnClickListener(v -> sendMessage());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
        voice.setOnClickListener(v -> speak("Namaste, main Shannu hoon."));
    }


    private void showSettings() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(12), dp(20), dp(8));

        TextView styleLabel = new TextView(this);
        styleLabel.setText("Assistant Personality");
        styleLabel.setTextColor(Color.WHITE);
        panel.addView(styleLabel);

        Spinner styleSpinner = new Spinner(this);
        String[] styles = {"Sweet Companion", "Helpful Assistant", "Study Coach"};
        styleSpinner.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item, styles));
        String savedStyle = settings.getString("style", styles[0]);
        for (int i = 0; i < styles.length; i++) {
            if (styles[i].equals(savedStyle)) styleSpinner.setSelection(i);
        }
        panel.addView(styleSpinner);

        TextView languageLabel = new TextView(this);
        languageLabel.setText("Voice Language");
        languageLabel.setTextColor(Color.WHITE);
        panel.addView(languageLabel);

        Spinner languageSpinner = new Spinner(this);
        String[] languages = {"Hindi", "English"};
        languageSpinner.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item, languages));
        languageSpinner.setSelection(
                settings.getString("language", "Hindi").equals("English") ? 1 : 0);
        panel.addView(languageSpinner);

        TextView pitchLabel = new TextView(this);
        pitchLabel.setText("Voice Pitch");
        pitchLabel.setTextColor(Color.WHITE);
        panel.addView(pitchLabel);

        SeekBar pitchBar = new SeekBar(this);
        pitchBar.setMax(20);
        pitchBar.setProgress(Math.max(0, Math.min(20,
                Math.round((settings.getFloat("pitch", 1.12f) - 0.7f) * 20))));
        panel.addView(pitchBar);

        TextView speedLabel = new TextView(this);
        speedLabel.setText("Voice Speed");
        speedLabel.setTextColor(Color.WHITE);
        panel.addView(speedLabel);

        SeekBar speedBar = new SeekBar(this);
        speedBar.setMax(20);
        speedBar.setProgress(Math.max(0, Math.min(20,
                Math.round((settings.getFloat("speed", 0.82f) - 0.5f) * 20))));
        panel.addView(speedBar);

        new AlertDialog.Builder(this)
                .setTitle("Shannu AI Settings")
                .setView(panel)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    float pitch = 0.7f + pitchBar.getProgress() * 0.05f;
                    float speed = 0.5f + speedBar.getProgress() * 0.05f;

                    settings.edit()
                            .putString("style", styleSpinner.getSelectedItem().toString())
                            .putString("language", languageSpinner.getSelectedItem().toString())
                            .putFloat("pitch", pitch)
                            .putFloat("speed", speed)
                            .apply();

                    if (tts != null && ttsReady) {
                        String lang = languageSpinner.getSelectedItem().toString();
                        int result = lang.equals("English")
                                ? tts.setLanguage(Locale.US)
                                : tts.setLanguage(new Locale("hi", "IN"));
                        ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                                && result != TextToSpeech.LANG_NOT_SUPPORTED;
                        if (ttsReady) {
                            tts.setPitch(pitch);
                            tts.setSpeechRate(speed);
                        }
                    }
                    Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void startHindiListening() {
        if (android.os.Build.VERSION.SDK_INT >= 23 &&
                checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO}, 102);
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Shannu se Hindi mein boliye");

        try {
            startActivityForResult(intent, SPEECH_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition service available nahi hai",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 102 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startHindiListening();
        } else if (requestCode == 102) {
            Toast.makeText(this, "Microphone permission zaroori hai",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST && resultCode == RESULT_OK && data != null) {
            java.util.ArrayList<String> results =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                input.setSelection(input.getText().length());
                sendMessage();
            }
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class AvatarBridge {
        @JavascriptInterface
        public void avatarReady() { }
    }

    private void speak(String text) {
        if (avatarView != null) {
            avatarView.post(() -> avatarView.evaluateJavascript("window.setTalking(true)", null));
        }
        if (tts != null && ttsReady) {
            if (android.os.Build.VERSION.SDK_INT >= 15) {
                tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                    @Override public void onStart(String utteranceId) { }
                    @Override public void onDone(String utteranceId) { stopAvatarTalking(); }
                    @Override public void onError(String utteranceId) { stopAvatarTalking(); }
                });
            }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shannu_voice");
        } else {
            stopAvatarTalking();
        }
    }

    private void stopAvatarTalking() {
        if (avatarView != null) {
            avatarView.post(() -> avatarView.evaluateJavascript("window.setTalking(false)", null));
        }
    }

    private void sendMessage() {
        String question = input.getText().toString().trim();
        if (question.isEmpty()) return;
        addMessage(question, true);
        input.setText("");
        send.setEnabled(false);
        thinkingMessage = addMessage("Shannu soch rahi hai...", false);

        executor.execute(() -> {
            String reply = askServer(question);
            runOnUiThread(() -> {
                if (thinkingMessage != null) {
                    messages.removeView(thinkingMessage);
                    thinkingMessage = null;
                }
                addMessage(reply, false);
                send.setEnabled(true);
                speak(reply);
            });
        });
    }

    private String askServer(String question) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(SERVER_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(60000);
            connection.setReadTimeout(120000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            JSONObject request = new JSONObject();
            request.put("message", question);
            byte[] data = request.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(data);
            }

            int status = connection.getResponseCode();
            InputStream stream = (status >= 200 && status < 300)
                    ? connection.getInputStream() : connection.getErrorStream();
            if (stream == null) return "Server se jawab nahi mila. HTTP: " + status;

            StringBuilder result = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) result.append(line);
            }

            JSONObject response = new JSONObject(result.toString());
            if (status >= 200 && status < 300) {
                return response.optString("reply", "Shannu ko jawab nahi mila.");
            }
            return response.optString("error", "Server error. HTTP: " + status);

        } catch (Exception e) {
            return "Connection Error: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private TextView addMessage(String text, boolean user) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(16);
        bubble.setTextColor(Color.WHITE);
        bubble.setPadding(16, 12, 16, 12);
        bubble.setBackgroundColor(user ? Color.rgb(85, 55, 145) : Color.rgb(47, 39, 70));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 7, 0, 7);
        bubble.setLayoutParams(lp);
        messages.addView(bubble);
        if (scroll != null) scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
        return bubble;
    }

    @Override
    protected void onDestroy() {
        if (avatarView != null) {
            avatarView.destroy();
            avatarView = null;
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        executor.shutdownNow();
        super.onDestroy();
    }
}
