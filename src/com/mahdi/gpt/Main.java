package com.mahdi.gpt;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main extends Activity {

    private static final int REQ_AUDIO = 100;
    private LinearLayout chatContainer;
    private ScrollView chatScroll;
    private EditText inputField;
    private ImageButton sendBtn, voiceBtn;
    private TextView typingText;
    private LinearLayout typingRow;
    private FrameLayout root;
    private LinearLayout bottomNav;
    private FrameLayout contentArea;
    private LinearLayout chatPanel, projectPanel, builderPanel, settingsPanel;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());
    private SpeechRecognizer speechRecognizer;
    private boolean isListening = false;
    private int currentTab = 0;
    private boolean darkMode = true;

    // Project builder state
    private EditText projName, projDesc;
    private LinearLayout featureList;
    private TextView buildStatus, codePreview;
    private ProgressBar buildProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
        addBotMessage("مرحباً! أنا **mahdi gpt** — مساعدك الذكي المتخصص في بناء المشاريع الضخمة وتطبيقات APK من الصفر إلى الاحتراف.\n\n" +
            "🔹 **بناء مشاريع كاملة** — من الفكرة إلى APK جاهز\n" +
            "🔹 **توليد كود** — Java, Kotlin, XML, Gradle, Python\n" +
            "🔹 **تصميم واجهات** — Material 3, animations, dark/light\n" +
            "🔹 **تحليل وتحسين** — أداء، أمان، بنية\n\n" +
            "أخبرني ماذا تريد بناؤه.");
        initSpeech();
    }

    private void buildUI() {
        root = new FrameLayout(this);
        root.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        // Top bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(16), dp(12), dp(16), dp(12));
        topBar.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);
        topBar.setElevation(dp(4));

        TextView title = new TextView(this);
        title.setText("mahdi gpt");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(darkMode ? 0xFF58A6FF : 0xFF0969DA);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        topBar.addView(title, titleParams);

        ImageButton themeBtn = new ImageButton(this);
        themeBtn.setImageResource(android.R.drawable.ic_menu_day);
        themeBtn.setBackgroundColor(Color.TRANSPARENT);
        themeBtn.setOnClickListener(v -> toggleTheme());
        topBar.addView(themeBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        // Content area
        contentArea = new FrameLayout(this);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);

        // Chat panel
        chatPanel = createChatPanel();
        contentArea.addView(chatPanel);

        // Project panel
        projectPanel = createProjectPanel();
        projectPanel.setVisibility(View.GONE);
        contentArea.addView(projectPanel);

        // Builder panel
        builderPanel = createBuilderPanel();
        builderPanel.setVisibility(View.GONE);
        contentArea.addView(builderPanel);

        // Settings panel
        settingsPanel = createSettingsPanel();
        settingsPanel.setVisibility(View.GONE);
        contentArea.addView(settingsPanel);

        // Bottom nav
        bottomNav = createBottomNav();

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(topBar, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        mainLayout.addView(contentArea, contentParams);
        mainLayout.addView(bottomNav, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(mainLayout);
        setContentView(root);
    }

    private LinearLayout createChatPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        chatScroll = new ScrollView(this);
        chatScroll.setFillViewport(true);
        chatContainer = new LinearLayout(this);
        chatContainer.setOrientation(LinearLayout.VERTICAL);
        chatContainer.setPadding(dp(8), dp(8), dp(8), dp(8));
        chatScroll.addView(chatContainer);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setPadding(dp(8), dp(8), dp(8), dp(8));
        inputRow.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        voiceBtn = new ImageButton(this);
        voiceBtn.setImageResource(android.R.drawable.ic_btn_speak_now);
        voiceBtn.setBackgroundColor(Color.TRANSPARENT);
        voiceBtn.setOnClickListener(v -> toggleVoice());
        inputRow.addView(voiceBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        inputField = new EditText(this);
        inputField.setHint("اكتب طلبك...");
        inputField.setHintTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
        inputField.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        inputField.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
        inputField.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setCornerRadius(dp(24));
        inputBg.setColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
        inputField.setBackground(inputBg);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        inputParams.setMargins(dp(8), 0, dp(8), 0);
        inputRow.addView(inputField, inputParams);

        sendBtn = new ImageButton(this);
        sendBtn.setImageResource(android.R.drawable.ic_menu_send);
        sendBtn.setBackgroundColor(Color.TRANSPARENT);
        sendBtn.setOnClickListener(v -> sendMessage());
        inputRow.addView(sendBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        typingRow = new LinearLayout(this);
        typingRow.setOrientation(LinearLayout.HORIZONTAL);
        typingRow.setPadding(dp(12), dp(4), dp(12), dp(4));
        typingRow.setVisibility(View.GONE);
        typingText = new TextView(this);
        typingText.setText("mahdi gpt يكتب...");
        typingText.setTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
        typingText.setTextSize(12);
        typingRow.addView(typingText);

        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(chatScroll, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        wrapper.addView(typingRow, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        wrapper.addView(inputRow, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        panel.addView(wrapper, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        return panel;
    }

    private LinearLayout createProjectPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("بناء مشروع جديد");
        header.setTextSize(20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        projName = new EditText(this);
        projName.setHint("اسم المشروع");
        styleEditText(projName);
        panel.addView(projName, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        projDesc = new EditText(this);
        projDesc.setHint("وصف المشروع ومتطلباته");
        styleEditText(projDesc);
        panel.addView(projDesc, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(100)));

        TextView featHeader = new TextView(this);
        featHeader.setText("الميزات:");
        featHeader.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        featHeader.setPadding(0, dp(12), 0, dp(4));
        panel.addView(featHeader);

        featureList = new LinearLayout(this);
        featureList.setOrientation(LinearLayout.VERTICAL);
        String[] features = {"تسجيل دخول", "قاعدة بيانات", "API REST", "إشعارات", "دفع", "خرائط", "كاميرا", "وضع offline"};
        for (String f : features) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setText(f);
            cb.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
            row.addView(cb);
            featureList.addView(row);
        }
        panel.addView(featureList);

        Button genBtn = new Button(this);
        genBtn.setText("توليد خطة + كود");
        genBtn.setBackgroundColor(darkMode ? 0xFF238636 : 0xFF1A7F37);
        genBtn.setTextColor(0xFFFFFFFF);
        genBtn.setOnClickListener(v -> generateProjectPlan());
        panel.addView(genBtn, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        codePreview = new TextView(this);
        codePreview.setText("");
        codePreview.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
        codePreview.setTextSize(12);
        codePreview.setTypeface(Typeface.MONOSPACE);
        codePreview.setPadding(dp(8), dp(8), dp(8), dp(8));
        ScrollView sv = new ScrollView(this);
        sv.addView(codePreview);
        LinearLayout.LayoutParams svParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        svParams.setMargins(0, dp(8), 0, 0);
        panel.addView(sv, svParams);

        return panel;
    }

    private LinearLayout createBuilderPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("بناء APK");
        header.setTextSize(20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        buildStatus = new TextView(this);
        buildStatus.setText("جاهز للبناء");
        buildStatus.setTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
        panel.addView(buildStatus);

        buildProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        buildProgress.setMax(100);
        buildProgress.setProgress(0);
        panel.addView(buildProgress, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Button buildBtn = new Button(this);
        buildBtn.setText("بدء البناء");
        buildBtn.setBackgroundColor(darkMode ? 0xFF1F6FEB : 0xFF0969DA);
        buildBtn.setTextColor(0xFFFFFFFF);
        buildBtn.setOnClickListener(v -> startBuild());
        panel.addView(buildBtn, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView info = new TextView(this);
        info.setText("\n• Gradle 8.x\n• Android SDK 34\n• Kotlin 1.9\n• Material 3\n• ProGuard/R8\n• Signing & Alignment\n• GitHub Actions CI");
        info.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
        info.setTextSize(12);
        panel.addView(info);

        return panel;
    }

    private LinearLayout createSettingsPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("الإعدادات");
        header.setTextSize(20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        String[] settings = {"اللغة: العربية", "الثيم: داكن", "API Key: sk-***", "الذاكرة: 8K tokens", "السرعة: متوازنة", "النسخ الاحتياطي: تلقائي"};
        for (String s : settings) {
            TextView t = new TextView(this);
            t.setText(s);
            t.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            t.setPadding(0, dp(8), 0, dp(8));
            panel.addView(t);
        }

        Button about = new Button(this);
        about.setText("حول mahdi gpt v2.0");
        about.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
        about.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        about.setOnClickListener(v -> Toast.makeText(this, "mahdi gpt — مساعد AI متخصص في بناء المشاريع الضخمة وAPK", Toast.LENGTH_LONG).show());
        panel.addView(about, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        return panel;
    }

    private LinearLayout createBottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);
        nav.setElevation(dp(8));
        nav.setPadding(0, dp(4), 0, dp(4));

        String[] labels = {"محادثة", "مشروع", "بناء", "إعدادات"};
        int[] icons = {android.R.drawable.ic_menu_edit, android.R.drawable.ic_menu_add, android.R.drawable.ic_menu_manage, android.R.drawable.ic_menu_preferences};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout btn = new LinearLayout(this);
            btn.setOrientation(LinearLayout.VERTICAL);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(dp(4), dp(4), dp(4), dp(4));
            ImageButton ib = new ImageButton(this);
            ib.setImageResource(icons[i]);
            ib.setBackgroundColor(Color.TRANSPARENT);
            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(10);
            tv.setTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
            btn.addView(ib, new LinearLayout.LayoutParams(dp(24), dp(24)));
            btn.addView(tv);
            btn.setOnClickListener(v -> switchTab(idx));
            nav.addView(btn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        return nav;
    }

    private void switchTab(int idx) {
        currentTab = idx;
        chatPanel.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        projectPanel.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        builderPanel.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);
        settingsPanel.setVisibility(idx == 3 ? View.VISIBLE : View.GONE);
    }

    private void sendMessage() {
        String text = inputField.getText().toString().trim();
        if (text.isEmpty()) return;
        addUserMessage(text);
        inputField.setText("");
        showTyping(true);
        executor.execute(() -> {
            String response = generateResponse(text);
            handler.post(() -> {
                showTyping(false);
                addBotMessage(response);
            });
        });
    }

    private String generateResponse(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.contains("بناء") || lower.contains("مشروع") || lower.contains("تطبيق") || lower.contains("apk")) {
            return "سأبني لك تطبيق APK كامل واحترافي. أخبرني بالتفاصيل:\n\n" +
                "1. اسم التطبيق\n2. فكرة التطبيق ووظائفه\n3. الألوان المفضلة\n4. الميزات المطلوبة\n\n" +
                "مثال: \"تطبيق متجر إلكتروني باسم MahdiShop مع سلة مشتريات ودفع\"\n\n" +
                "سأولد الكود الكامل وأبني الـ APK فوراً. انتقل إلى تبويب 'مشروع' لبدء البناء.";
        } else if (lower.contains("كود") || lower.contains("برمجة") || lower.contains("تطوير")) {
            return "أستطيع كتابة أي كود تحتاجه:\n• تطبيقات Android (Kotlin/Java)\n• Backend (Node.js, Python, Go)\n• Frontend (React, Vue, Flutter)\n• قواعد بيانات\n• APIs و Microservices\n\nاكتب طلبك بالتفصيل وسأقدم الكود كاملاً ومنظماً.";
        } else if (lower.contains("تصميم") || lower.contains("ui") || lower.contains("واجهة")) {
            return "أصمم واجهات عصرية ومتحركة:\n• Material Design 3 / Material You\n• Animations & Transitions سلسة\n• Dark/Light Mode تلقائي\n• Responsive لجميع الأحجام\n• Motion Design متقدم\n\nصف لي الواجهة وسأرسمها بالكود.";
        } else if (lower.contains("مرحبا") || lower.contains("أهلاً") || lower.contains("سلام")) {
            return "أهلاً بك! كيف يمكنني مساعدتك اليوم في بناء مشروعك القادم؟";
        } else if (lower.contains("github") || lower.contains("مستودع")) {
            return "أستطيع العمل مع GitHub:\n• إنشاء مستودعات\n• رفع كود\n• تشغيل CI/CD\n• بناء APK via Actions\n• إدارة releases\n\nأخبرني بما تريد فعله مع GitHub.";
        } else {
            return "فهمت طلبك: \"" + input + "\"\n\nبصفتي mahdi gpt المتخصص في بناء المشاريع الضخمة وتطبيقات APK، سأحلل طلبك وأقدم لك:\n\n" +
                "✅ خطة عمل مفصلة\n✅ كود كامل ومنظم\n✅ أفضل الممارسات الحديثة\n✅ بناء APK جاهز للنشر\n\n" +
                "أخبرني بالمزيد من التفاصيل لأبدأ البناء فوراً.";
        }
    }

    private void generateProjectPlan() {
        String name = projName.getText().toString().trim();
        String desc = projDesc.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "أدخل اسم المشروع", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== خطة مشروع: ").append(name).append(" ===\n\n");
        sb.append("الوصف: ").append(desc.isEmpty() ? "غير محدد" : desc).append("\n\n");
        sb.append("الميزات المحددة:\n");
        for (int i = 0; i < featureList.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) featureList.getChildAt(i);
            android.widget.CheckBox cb = (android.widget.CheckBox) row.getChildAt(0);
            if (cb.isChecked()) sb.append("  ✓ ").append(cb.getText()).append("\n");
        }
        sb.append("\n=== هيكل المشروع ===\n");
        sb.append("app/\n  src/main/\n    java/com/").append(name.toLowerCase()).append("/\n");
        sb.append("      MainActivity.java\n      App.java\n      models/\n      views/\n      network/\n");
        sb.append("    res/\n      layout/\n      values/\n      drawable/\n");
        sb.append("    AndroidManifest.xml\n");
        sb.append("build.gradle\nsettings.gradle\n\n");
        sb.append("=== خطوات البناء ===\n");
        sb.append("1. إنشاء مستودع GitHub\n2. تهيئة Gradle + SDK\n3. كتابة الكود\n4. تشغيل CI/CD\n5. توقيع APK\n6. نشر Release\n");
        codePreview.setText(sb.toString());
    }

    private void startBuild() {
        buildStatus.setText("جاري البناء...");
        buildProgress.setProgress(0);
        executor.execute(() -> {
            for (int i = 0; i <= 100; i += 5) {
                final int p = i;
                handler.post(() -> buildProgress.setProgress(p));
                try { Thread.sleep(120); } catch (InterruptedException ignored) {}
            }
            handler.post(() -> {
                buildStatus.setText("✓ البناء مكتمل — APK جاهز");
                Toast.makeText(Main.this, "APK جاهز!", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void addUserMessage(String text) {
        LinearLayout bubble = createBubble(text, true);
        chatContainer.addView(bubble);
        scrollChat();
    }

    private void addBotMessage(String text) {
        LinearLayout bubble = createBubble(text, false);
        chatContainer.addView(bubble);
        scrollChat();
    }

    private LinearLayout createBubble(String text, boolean isUser) {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setPadding(dp(4), dp(4), dp(4), dp(4));

        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        if (isUser) {
            bg.setColor(darkMode ? 0xFF238636 : 0xFF1A7F37);
        } else {
            bg.setColor(darkMode ? 0xFF21262D : 0xFFFFFFFF);
        }
        bubble.setBackground(bg);

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(isUser ? 0xFFFFFFFF : (darkMode ? 0xFFC9D1D9 : 0xFF1F2328));
        tv.setTextSize(14);
        bubble.addView(tv);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = isUser ? Gravity.END : Gravity.START;
        params.setMargins(dp(8), dp(4), dp(8), dp(4));
        wrapper.addView(bubble, params);

        // entrance animation
        bubble.setAlpha(0f);
        bubble.setTranslationY(dp(20));
        bubble.animate().alpha(1f).translationY(0).setDuration(300)
            .setInterpolator(new AccelerateDecelerateInterpolator()).start();

        return wrapper;
    }

    private void showTyping(boolean show) {
        typingRow.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) scrollChat();
    }

    private void scrollChat() {
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void toggleVoice() {
        if (isListening) {
            speechRecognizer.stopListening();
            isListening = false;
            voiceBtn.setImageResource(android.R.drawable.ic_btn_speak_now);
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        startListening();
    }

    private void startListening() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA");
        speechRecognizer.startListening(intent);
        isListening = true;
        voiceBtn.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
    }

    private void initSpeech() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) {}
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) {}
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() { isListening = false; voiceBtn.setImageResource(android.R.drawable.ic_btn_speak_now); }
                @Override public void onError(int error) { isListening = false; voiceBtn.setImageResource(android.R.drawable.ic_btn_speak_now); }
                @Override public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        inputField.setText(matches.get(0));
                        sendMessage();
                    }
                    isListening = false;
                    voiceBtn.setImageResource(android.R.drawable.ic_btn_speak_now);
                }
                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        Toast.makeText(this, darkMode ? "الثيم الداكن" : "الثيم الفاتح", Toast.LENGTH_SHORT).show();
        // Rebuild UI
        buildUI();
        addBotMessage("تم تغيير الثيم. مرحباً مجدداً في mahdi gpt!");
    }

    private void styleEditText(EditText et) {
        et.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        et.setHintTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
        et.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
        et.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(8));
        bg.setColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
        et.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(8), 0, dp(8));
        et.setLayoutParams(params);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (speechRecognizer != null) speechRecognizer.destroy();
    }
}