package com.shannu.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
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
    private android.speech.SpeechRecognizer speechRecognizer;
    private LinearLayout chatBar;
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

        android.widget.FrameLayout root = new android.widget.FrameLayout(this);
        root.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setPadding(8, 8, 8, 8);
        overlay.setElevation(20f);




        avatarView = new WebView(this);
        avatarView.setBackgroundColor(Color.TRANSPARENT);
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
        root.addView(avatarView, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        avatarView.loadUrl("file:///android_asset/avatar.html");

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(0, 20, 0, 12);
        scroll.addView(messages);

        addMessage("Namaste! Main Shannu AI hoon. Aapka swagat hai!", false);

        chatBar = new LinearLayout(this);
        chatBar.setOrientation(LinearLayout.HORIZONTAL);
        chatBar.setGravity(Gravity.CENTER_VERTICAL);
        chatBar.setPadding(dp(8), dp(8), dp(8), dp(8));

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Apna message likhiye...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);
        input.setTextSize(16);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        input.setPadding(10, 4, 10, 4);
        chatBar.addView(input, new LinearLayout.LayoutParams(0, dp(48), 1));

        send = new Button(this);
        send.setText("SEND");
        send.setMinWidth(0);
        send.setPadding(10, 0, 10, 0);
        chatBar.addView(send, new LinearLayout.LayoutParams(dp(76), dp(48)));

        mic = new Button(this);
        mic.setText("🎙");
        mic.setTextSize(25);
        mic.setTextColor(Color.WHITE);
        mic.setAllCaps(false);
        mic.setMinWidth(0);
        mic.setBackground(new android.graphics.drawable.GradientDrawable());
        ((android.graphics.drawable.GradientDrawable) mic.getBackground())
                .setShape(android.graphics.drawable.GradientDrawable.OVAL);
        ((android.graphics.drawable.GradientDrawable) mic.getBackground())
                .setColor(Color.rgb(125, 65, 190));
        mic.setElevation(dp(6));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView appTitle = new TextView(this);
        appTitle.setText("✦ SHANNU AI");
        appTitle.setTextColor(Color.WHITE);
        appTitle.setTextSize(18);
        header.addView(appTitle, new LinearLayout.LayoutParams(
                0, 44, 1));

        Button settingsButton = new Button(this);
        settingsButton.setText("⚙");
        settingsButton.setTextSize(20);
        settingsButton.setMinWidth(0);
        settingsButton.setPadding(8, 0, 8, 0);
        settingsButton.setClickable(true);
        settingsButton.setFocusable(true);
        header.addView(settingsButton, new LinearLayout.LayoutParams(
                56, 50));
        settingsButton.setOnClickListener(v -> showSettings());
        settingsButton.setEnabled(true);
        settingsButton.setClickable(true);

        overlay.addView(header, 0);
        View spacer = new View(this);
        overlay.addView(spacer, 1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout mainControls = new LinearLayout(this);
        mainControls.setGravity(Gravity.CENTER);
        mainControls.setOrientation(LinearLayout.HORIZONTAL);
        mainControls.setPadding(0, dp(8), 0, dp(8));

        mainControls.addView(mic, new LinearLayout.LayoutParams(dp(64), dp(64)));

        Button chatButton = new Button(this);
        chatButton.setText("CHAT");
        chatButton.setTextSize(16);
        chatButton.setTextColor(Color.WHITE);
        chatButton.setAllCaps(false);
        chatButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.rgb(105, 55, 160)));
        LinearLayout.LayoutParams chatParams =
                new LinearLayout.LayoutParams(dp(130), dp(52));
        chatParams.setMargins(dp(18), 0, 0, 0);
        mainControls.addView(chatButton, chatParams);
        chatButton.setOnClickListener(v -> showChatScreen());

        overlay.addView(mainControls);
        root.addView(overlay, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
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

        mic.setOnClickListener(v -> {
            showChatScreen();
            startHindiListening();
        });
        mic.setEnabled(true);
        mic.setClickable(true);

        send.setOnClickListener(v -> sendMessage());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

    }


    private void showChatScreen() {
        android.app.Dialog dialog = new android.app.Dialog(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(12), dp(10), dp(12), dp(10));
        page.setBackgroundColor(Color.rgb(18, 15, 32));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView heading = new TextView(this);
        heading.setText("✦ SHANNU AI CHAT");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(19);
        header.addView(heading, new LinearLayout.LayoutParams(0, dp(52), 1));

        Button close = new Button(this);
        close.setText("CLOSE");
        header.addView(close);
        close.setOnClickListener(v -> dialog.dismiss());
        page.addView(header);

        if (scroll.getParent() instanceof ViewGroup) {
            ((ViewGroup) scroll.getParent()).removeView(scroll);
        }
        if (chatBar.getParent() instanceof ViewGroup) {
            ((ViewGroup) chatBar.getParent()).removeView(chatBar);
        }

        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        page.addView(chatBar);
        dialog.setContentView(page);
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);
        }
    }

    private void showSettings() {
        android.app.Dialog dialog = new android.app.Dialog(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(12), dp(18), dp(12));
        page.setBackgroundColor(Color.rgb(18, 15, 32));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView heading = new TextView(this);
        heading.setText("⚙ SHANNU AI SETTINGS");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(20);
        header.addView(heading, new LinearLayout.LayoutParams(0, dp(54), 1));

        Button close = new Button(this);
        close.setText("CLOSE");
        header.addView(close);
        close.setOnClickListener(v -> dialog.dismiss());
        page.addView(header);

        ScrollView settingsScroll = new ScrollView(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(12), dp(12), dp(20));
        settingsScroll.addView(panel);
        page.addView(settingsScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        TextView styleLabel = new TextView(this);
        styleLabel.setText("Assistant Personality");
        styleLabel.setTextColor(Color.WHITE);
        styleLabel.setTextSize(16);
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
        languageLabel.setTextSize(16);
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
        pitchLabel.setTextSize(16);
        panel.addView(pitchLabel);

        SeekBar pitchBar = new SeekBar(this);
        pitchBar.setMax(20);
        pitchBar.setProgress(Math.max(0, Math.min(20,
                Math.round((settings.getFloat("pitch", 1.12f) - 0.7f) * 20))));
        panel.addView(pitchBar);

        TextView speedLabel = new TextView(this);
        speedLabel.setText("Voice Speed");
        speedLabel.setTextColor(Color.WHITE);
        speedLabel.setTextSize(16);
        panel.addView(speedLabel);

        SeekBar speedBar = new SeekBar(this);
        speedBar.setMax(20);
        speedBar.setProgress(Math.max(0, Math.min(20,
                Math.round((settings.getFloat("speed", 0.82f) - 0.5f) * 20))));
        panel.addView(speedBar);

        Button testVoice = new Button(this);
        testVoice.setText("TEST VOICE");
        panel.addView(testVoice);
        testVoice.setOnClickListener(v -> speak("Namaste, main Shannu hoon."));

        Button save = new Button(this);
        save.setText("SAVE SETTINGS");
        panel.addView(save);

        save.setOnClickListener(v -> {
            float pitch = 0.7f + pitchBar.getProgress() * 0.05f;
            float speed = 0.5f + speedBar.getProgress() * 0.05f;
            String language = languageSpinner.getSelectedItem().toString();

            settings.edit()
                    .putString("style", styleSpinner.getSelectedItem().toString())
                    .putString("language", language)
                    .putFloat("pitch", pitch)
                    .putFloat("speed", speed)
                    .apply();

            if (tts != null) {
                int result = language.equals("English")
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
            dialog.dismiss();
        });

        dialog.setContentView(page);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);
        }
    }

    private void startHindiListening() {
        if (android.os.Build.VERSION.SDK_INT >= 23 &&
                checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO}, 102);
            return;
        }

        if (!android.speech.SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition service available nahi hai",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {
            if (speechRecognizer == null) {
                speechRecognizer =
                        android.speech.SpeechRecognizer.createSpeechRecognizer(this);
            }

            speechRecognizer.setRecognitionListener(
                    new android.speech.RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    runOnUiThread(() -> {
                        if (mic != null) mic.setText("●");
                        Toast.makeText(MainActivity.this,
                                "Shannu sun rahi hai...", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override public void onBeginningOfSpeech() { }
                @Override public void onRmsChanged(float rmsdB) { }
                @Override public void onBufferReceived(byte[] buffer) { }

                @Override
                public void onEndOfSpeech() {
                    runOnUiThread(() -> {
                        if (mic != null) mic.setText("🎙");
                    });
                }

                @Override
                public void onError(int error) {
                    runOnUiThread(() -> {
                        if (mic != null) mic.setText("🎙");
                        if (error != android.speech.SpeechRecognizer.ERROR_NO_MATCH
                                && error != android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                            Toast.makeText(MainActivity.this,
                                    "Awaaz samajh nahi aayi. Dobara try karein.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onResults(Bundle results) {
                    java.util.ArrayList<String> matches =
                            results.getStringArrayList(
                                    android.speech.SpeechRecognizer.RESULTS_RECOGNITION);

                    runOnUiThread(() -> {
                        if (mic != null) mic.setText("🎙");
                        if (matches != null && !matches.isEmpty()
                                && input != null && send != null) {
                            input.setText(matches.get(0));
                            input.setSelection(input.getText().length());
                            sendMessage();
                        }
                    });
                }

                @Override public void onPartialResults(Bundle partialResults) { }
                @Override public void onEvent(int eventType, Bundle params) { }
            });

            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);

            speechRecognizer.startListening(intent);

        } catch (Exception e) {
            if (mic != null) mic.setText("🎙");
            Toast.makeText(this, "Mic start nahi ho paya: " + e.getMessage(),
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
        if (speechRecognizer != null) {
            speechRecognizer.cancel();
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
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
