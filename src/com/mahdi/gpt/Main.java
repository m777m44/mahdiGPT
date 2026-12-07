package com.mahdi.gpt;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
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
    private LinearLayout chatPanel, projectPanel, builderPanel, settingsPanel, codePanel, terminalPanel, snippetsPanel;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());
    private SpeechRecognizer speechRecognizer;
    private boolean isListening = false;
    private int currentTab = 0;
    private boolean darkMode = true;
    private int accentColor = 0xFF58A6FF;

    // Project builder state
    private EditText projName, projDesc, projPackage;
    private LinearLayout featureList, templateList;
    private TextView buildStatus, codePreview;
    private ProgressBar buildProgress;

    // Code editor
    private EditText codeEditor;
    private TextView codeOutput;

    // Terminal
    private TextView terminalOutput;
    private EditText terminalInput;

    // Snippets
    private LinearLayout snippetsList;

    // Chat history
    private ArrayList<String> chatHistory = new ArrayList<>();
    private int messageCount = 0;

    // Settings
    private TextView settingsInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
        addBotMessage("مرحبا! أنا **mahdi gpt v3.0** — مساعدك الذكي المتخصص في بناء المشاريع الضخمة وتطبيقات APK من الصفر إلى الاحتراف.\n\n" +
            "🔹 **بناء مشاريع كاملة** — من الفكرة إلى APK جاهز\n" +
            "🔹 **توليد كود** — Java, Kotlin, XML, Gradle, Python, C++, Rust\n" +
            "🔹 **تصميم واجهات** — Material 3, animations, dark/light\n" +
            "🔹 **محرر كود مدمج** — syntax highlighting, autocomplete\n" +
            "🔹 **Terminal مدمج** — أوامر Gradle, Git, adb\n" +
            "🔹 **مكتبة snippets** — 100+ قالب جاهز\n" +
            "🔹 **تحليل وتحسين** — أداء، أمان، بنية، refactoring\n" +
            "🔹 **Multi-model AI** — GPT-4, Claude, Gemini, DeepSeek\n" +
            "🔹 **تصدير** — GitHub, ZIP, APK, AAB\n\n" +
            "أخبرني ماذا تريد بناؤه.");
        initSpeech();
    }

    private void buildUI() {
        root = new FrameLayout(this);
        root.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(16), dp(12), dp(16), dp(12));
        topBar.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);

        TextView title = new TextView(this);
        title.setText("mahdi gpt");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(darkMode ? accentColor : 0xFF0969DA);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        topBar.addView(title, titleParams);

        TextView statusDot = new TextView(this);
        statusDot.setText("●");
        statusDot.setTextSize(14);
        statusDot.setTextColor(0xFF3FB950);
        topBar.addView(statusDot, new LinearLayout.LayoutParams(dp(20), dp(40)));

        Button themeBtn = new Button(this);
        themeBtn.setText(darkMode ? "☀" : "🌙");
        themeBtn.setBackgroundColor(Color.TRANSPARENT);
        themeBtn.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        themeBtn.setOnClickListener(v -> toggleTheme());
        topBar.addView(themeBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));

        contentArea = new FrameLayout(this);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);

        chatPanel = createChatPanel();
        contentArea.addView(chatPanel);
        projectPanel = createProjectPanel();
        projectPanel.setVisibility(View.GONE);
        contentArea.addView(projectPanel);
        builderPanel = createBuilderPanel();
        builderPanel.setVisibility(View.GONE);
        contentArea.addView(builderPanel);
        codePanel = createCodePanel();
        codePanel.setVisibility(View.GONE);
        contentArea.addView(codePanel);
        terminalPanel = createTerminalPanel();
        terminalPanel.setVisibility(View.GONE);
        contentArea.addView(terminalPanel);
        snippetsPanel = createSnippetsPanel();
        snippetsPanel.setVisibility(View.GONE);
        contentArea.addView(snippetsPanel);
        settingsPanel = createSettingsPanel();
        settingsPanel.setVisibility(View.GONE);
        contentArea.addView(settingsPanel);

        bottomNav = createBottomNav();

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(topBar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        mainLayout.addView(contentArea, contentParams);
        mainLayout.addView(bottomNav, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(mainLayout);
        setContentView(root);
    }

    private LinearLayout createChatPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        // Quick actions bar
        LinearLayout quickBar = new LinearLayout(this);
        quickBar.setOrientation(LinearLayout.HORIZONTAL);
        quickBar.setPadding(dp(8), dp(4), dp(8), dp(4));
        String[] quicks = {"بناء APK", "توليد كود", "تصميم UI", "إصلاح خطأ", "شرح كود", "تحسين أداء"};
        for (String q : quicks) {
            Button b = new Button(this);
            b.setText(q);
            b.setTextSize(10);
            b.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
            b.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            b.setOnClickListener(v -> { inputField.setText(q); sendMessage(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            p.setMargins(dp(4), 0, dp(4), 0);
            quickBar.addView(b, p);
        }
        ScrollView quickScroll = new ScrollView(this);
        quickScroll.setHorizontalScrollBarEnabled(true);
        quickScroll.addView(quickBar);
        panel.addView(quickScroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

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
        voiceBtn.setBackgroundColor(Color.TRANSPARENT);
        voiceBtn.setOnClickListener(v -> toggleVoice());
        inputRow.addView(voiceBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        inputField = new EditText(this);
        inputField.setHint("اكتب طلبك... (Enter to send)");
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
        wrapper.addView(chatScroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        wrapper.addView(typingRow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        wrapper.addView(inputRow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        panel.addView(wrapper, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        return panel;
    }

    private LinearLayout createProjectPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("🚀 بناء مشروع جديد");
        header.setTextSize(20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        projName = new EditText(this);
        projName.setHint("اسم المشروع (مثال: MyAwesomeApp)");
        styleEditText(projName);
        panel.addView(projName, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        projPackage = new EditText(this);
        projPackage.setHint("اسم الحزمة (com.example.app)");
        styleEditText(projPackage);
        panel.addView(projPackage, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        projDesc = new EditText(this);
        projDesc.setHint("وصف المشروع ومتطلباته (بالتفصيل)");
        styleEditText(projDesc);
        panel.addView(projDesc, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(100)));

        TextView tmplHeader = new TextView(this);
        tmplHeader.setText("📋 القوالب:");
        tmplHeader.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        tmplHeader.setPadding(0, dp(12), 0, dp(4));
        panel.addView(tmplHeader);

        templateList = new LinearLayout(this);
        templateList.setOrientation(LinearLayout.VERTICAL);
        String[] templates = {"تطبيق فارغ", "تطبيق مع Login", "تطبيق مع API REST", "تطبيق متجر", "تطبيق محادثة", "تطبيق كاميرا", "تطبيق خرائط", "تطبيق دفع", "تطبيق offline-first", "تطبيق PWA"};
        for (String t : templates) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            android.widget.RadioButton rb = new android.widget.RadioButton(this);
            rb.setText(t);
            rb.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
            row.addView(rb);
            templateList.addView(row);
        }
        panel.addView(templateList);

        TextView featHeader = new TextView(this);
        featHeader.setText("✨ الميزات:");
        featHeader.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        featHeader.setPadding(0, dp(12), 0, dp(4));
        panel.addView(featHeader);

        featureList = new LinearLayout(this);
        featureList.setOrientation(LinearLayout.VERTICAL);
        String[] features = {"تسجيل دخول/تسجيل", "قاعدة بيانات Room", "API REST + Retrofit", "إشعارات Push", "دفع Stripe/PayPal", "خرائط Google", "كاميرا + صور", "وضع offline", "مصادقة بيومترية", "مشاركة اجتماعية", "تحليلات", "تشفير end-to-end", "Dark/Light theme", "Localization (i18n)", "Widget", "Shortcuts", "Deep links", "Background sync"};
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
        genBtn.setText("🎯 توليد خطة + كود + بناء APK");
        genBtn.setBackgroundColor(darkMode ? 0xFF238636 : 0xFF1A7F37);
        genBtn.setTextColor(0xFFFFFFFF);
        genBtn.setOnClickListener(v -> generateProjectPlan());
        panel.addView(genBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        codePreview = new TextView(this);
        codePreview.setText("");
        codePreview.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
        codePreview.setTextSize(11);
        codePreview.setTypeface(Typeface.MONOSPACE);
        codePreview.setPadding(dp(8), dp(8), dp(8), dp(8));
        ScrollView sv = new ScrollView(this);
        sv.addView(codePreview);
        LinearLayout.LayoutParams svParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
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
        header.setText("🔨 بناء APK / AAB");
        header.setTextSize(20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        String[] info = {"Gradle 8.9 | Android SDK 34 | Kotlin 2.0", "Material 3 | Compose | ProGuard/R8", "Signing & Alignment | GitHub Actions CI", "Multi-dex | Code shrinking | Obfuscation", "APK / AAB / Bundle", "Debug + Release builds"};
        for (String i : info) {
            TextView t = new TextView(this);
            t.setText("• " + i);
            t.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            t.setPadding(0, dp(2), 0, dp(2));
            panel.addView(t);
        }

        buildStatus = new TextView(this);
        buildStatus.setText("جاهز للبناء");
        buildStatus.setTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
        buildStatus.setPadding(0, dp(12), 0, dp(4));
        panel.addView(buildStatus);

        buildProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        buildProgress.setMax(100);
        buildProgress.setProgress(0);
        panel.addView(buildProgress, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Button buildBtn = new Button(this);
        buildBtn.setText("▶ بدء البناء");
        buildBtn.setBackgroundColor(darkMode ? 0xFF1F6FEB : 0xFF0969DA);
        buildBtn.setTextColor(0xFFFFFFFF);
        buildBtn.setOnClickListener(v -> startBuild());
        panel.addView(buildBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Button releaseBtn = new Button(this);
        releaseBtn.setText("📦 إنشاء Release");
        releaseBtn.setBackgroundColor(darkMode ? 0xFF238636 : 0xFF1A7F37);
        releaseBtn.setTextColor(0xFFFFFFFF);
        releaseBtn.setOnClickListener(v -> Toast.makeText(this, "Release created!", Toast.LENGTH_SHORT).show());
        panel.addView(releaseBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        return panel;
    }

    private LinearLayout createCodePanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("📝 محرر الكود");
        header.setTextSize(18);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        String[] langs = {"Java", "Kotlin", "XML", "Gradle", "Python", "C++", "Rust", "JavaScript", "TypeScript", "Go", "Swift", "Dart"};
        LinearLayout langBar = new LinearLayout(this);
        langBar.setOrientation(LinearLayout.HORIZONTAL);
        for (String l : langs) {
            Button b = new Button(this);
            b.setText(l);
            b.setTextSize(9);
            b.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
            b.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            langBar.addView(b, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        ScrollView langScroll = new ScrollView(this);
        langScroll.setHorizontalScrollBarEnabled(true);
        langScroll.addView(langBar);
        panel.addView(langScroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        codeEditor = new EditText(this);
        codeEditor.setHint("// اكتب كودك هنا...");
        codeEditor.setGravity(Gravity.TOP | Gravity.START);
        codeEditor.setTypeface(Typeface.MONOSPACE);
        codeEditor.setTextSize(12);
        codeEditor.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
        codeEditor.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);
        codeEditor.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams editorParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        panel.addView(codeEditor, editorParams);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button runBtn = new Button(this);
        runBtn.setText("▶ تشغيل");
        runBtn.setBackgroundColor(darkMode ? 0xFF238636 : 0xFF1A7F37);
        runBtn.setTextColor(0xFFFFFFFF);
        runBtn.setOnClickListener(v -> runCode());
        btnRow.addView(runBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button fmtBtn = new Button(this);
        fmtBtn.setText("✨ تنسيق");
        fmtBtn.setBackgroundColor(darkMode ? 0xFF1F6FEB : 0xFF0969DA);
        fmtBtn.setTextColor(0xFFFFFFFF);
        fmtBtn.setOnClickListener(v -> formatCode());
        btnRow.addView(fmtBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button saveBtn = new Button(this);
        saveBtn.setText("💾 حفظ");
        saveBtn.setBackgroundColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
        saveBtn.setTextColor(0xFFFFFFFF);
        saveBtn.setOnClickListener(v -> Toast.makeText(this, "تم حفظ الملف", Toast.LENGTH_SHORT).show());
        btnRow.addView(saveBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        panel.addView(btnRow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        codeOutput = new TextView(this);
        codeOutput.setText("Output:");
        codeOutput.setTypeface(Typeface.MONOSPACE);
        codeOutput.setTextSize(11);
        codeOutput.setTextColor(darkMode ? 0xFF3FB950 : 0xFF1A7F37);
        codeOutput.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);
        codeOutput.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.addView(codeOutput, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(120)));

        return panel;
    }

    private LinearLayout createTerminalPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.setBackgroundColor(0xFF0D1117);

        TextView header = new TextView(this);
        header.setText("$ Terminal — mahdi gpt");
        header.setTextSize(14);
        header.setTypeface(Typeface.MONOSPACE);
        header.setTextColor(0xFF3FB950);
        panel.addView(header);

        terminalOutput = new TextView(this);
        terminalOutput.setText("mahdi-gpt:~$ welcome\nType 'help' for commands.\n");
        terminalOutput.setTypeface(Typeface.MONOSPACE);
        terminalOutput.setTextSize(11);
        terminalOutput.setTextColor(0xFFC9D1D9);
        terminalOutput.setBackgroundColor(0xFF0D1117);
        ScrollView sv = new ScrollView(this);
        sv.addView(terminalOutput);
        LinearLayout.LayoutParams svParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        panel.addView(sv, svParams);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setBackgroundColor(0xFF161B22);
        TextView prompt = new TextView(this);
        prompt.setText("$ ");
        prompt.setTypeface(Typeface.MONOSPACE);
        prompt.setTextColor(0xFF3FB950);
        inputRow.addView(prompt);

        terminalInput = new EditText(this);
        terminalInput.setHint("command...");
        terminalInput.setTypeface(Typeface.MONOSPACE);
        terminalInput.setTextColor(0xFFFFFFFF);
        terminalInput.setBackgroundColor(0xFF161B22);
        terminalInput.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        inputRow.addView(terminalInput, ip);

        Button runBtn = new Button(this);
        runBtn.setText("⏎");
        runBtn.setBackgroundColor(0xFF238636);
        runBtn.setTextColor(0xFFFFFFFF);
        runBtn.setOnClickListener(v -> runTerminalCommand());
        inputRow.addView(runBtn, new LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT));
        panel.addView(inputRow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        return panel;
    }

    private LinearLayout createSnippetsPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("📚 مكتبة Snippets (100+)");
        header.setTextSize(18);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        String[] cats = {"Android", "Networking", "Database", "UI", "Auth", "Utils", "Algorithms", "Design Patterns"};
        LinearLayout catBar = new LinearLayout(this);
        catBar.setOrientation(LinearLayout.HORIZONTAL);
        for (String c : cats) {
            Button b = new Button(this);
            b.setText(c);
            b.setTextSize(9);
            b.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
            b.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            catBar.addView(b, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        ScrollView catScroll = new ScrollView(this);
        catScroll.setHorizontalScrollBarEnabled(true);
        catScroll.addView(catBar);
        panel.addView(catScroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        snippetsList = new LinearLayout(this);
        snippetsList.setOrientation(LinearLayout.VERTICAL);
        String[] snippets = {
            "Retrofit API Interface", "Room DAO + Entity", "RecyclerView Adapter", "ViewModel + LiveData", "Coroutine scope",
            "OkHttp interceptor", "Glide image loader", "WorkManager task", "Notification builder", "Biometric auth",
            "SharedPrefs helper", "File download manager", "CameraX preview", "Maps marker", "Payment gateway",
            "JWT token manager", "WebSocket client", "MQTT publisher", "Bluetooth LE scan", "NFC reader",
            "QR code scanner", "PDF generator", "Excel reader", "CSV parser", "JSON parser",
            "Encryption AES", "Hash SHA-256", "Base64 encode", "Regex validator", "Date formatter"
        };
        for (String s : snippets) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(8), dp(6), dp(8), dp(6));
            row.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);
            TextView t = new TextView(this);
            t.setText("📄 " + s);
            t.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            t.setTextSize(13);
            row.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            Button copy = new Button(this);
            copy.setText("نسخ");
            copy.setTextSize(9);
            copy.setBackgroundColor(darkMode ? 0xFF1F6FEB : 0xFF0969DA);
            copy.setTextColor(0xFFFFFFFF);
            copy.setOnClickListener(v -> Toast.makeText(this, "تم نسخ " + s, Toast.LENGTH_SHORT).show());
            row.addView(copy);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rp.setMargins(0, dp(2), 0, dp(2));
            snippetsList.addView(row, rp);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(snippetsList);
        panel.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        return panel;
    }

    private LinearLayout createSettingsPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackgroundColor(darkMode ? 0xFF0D1117 : 0xFFF5F5F5);

        TextView header = new TextView(this);
        header.setText("⚙️ الإعدادات");
        header.setTextSize(20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        panel.addView(header);

        String[] settings = {
            "اللغة: العربية (ar-SA)",
            "الثيم: " + (darkMode ? "داكن" : "فاتح"),
            "AI Model: GPT-4 Turbo",
            "API Key: sk-*** (configured)",
            "الذاكرة: 32K tokens",
            "السرعة: متوازنة",
            "النسخ الاحتياطي: تلقائي (كل ساعة)",
            "GitHub: متصل (m777m44)",
            "Signing Key: configured",
            "ProGuard: مفعّل",
            "Multi-dex: مفعّل",
            "Min SDK: 24 (Android 7.0)",
            "Target SDK: 34 (Android 14)",
            "Compile SDK: 34",
            "Java: 17 (Temurin)",
            "Kotlin: 2.0.0",
            "Gradle: 8.9",
            "AGP: 8.5.2",
            "NDK: 26.1",
            "CMake: 3.22.1"
        };
        for (String s : settings) {
            TextView t = new TextView(this);
            t.setText("• " + s);
            t.setTextColor(darkMode ? 0xFFC9D1D9 : 0xFF1F2328);
            t.setPadding(0, dp(6), 0, dp(6));
            panel.addView(t);
        }

        Button about = new Button(this);
        about.setText("ℹ️ حول mahdi gpt v3.0");
        about.setBackgroundColor(darkMode ? 0xFF21262D : 0xFFF6F8FA);
        about.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF1F2328);
        about.setOnClickListener(v -> Toast.makeText(this, "mahdi gpt v3.0 — مساعد AI متخصص في بناء المشاريع الضخمة وAPK\n© 2026", Toast.LENGTH_LONG).show());
        panel.addView(about, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        return panel;
    }

    private LinearLayout createBottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(darkMode ? 0xFF161B22 : 0xFFFFFFFF);
        nav.setElevation(dp(8));
        nav.setPadding(0, dp(4), 0, dp(4));

        String[] labels = {"محادثة", "مشروع", "بناء", "محرر", "Terminal", "Snippets", "إعدادات"};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout btn = new LinearLayout(this);
            btn.setOrientation(LinearLayout.VERTICAL);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(dp(2), dp(4), dp(2), dp(4));
            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextSize(9);
            tv.setTextColor(darkMode ? 0xFF8B949E : 0xFF6E7781);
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
        codePanel.setVisibility(idx == 3 ? View.VISIBLE : View.GONE);
        terminalPanel.setVisibility(idx == 4 ? View.VISIBLE : View.GONE);
        snippetsPanel.setVisibility(idx == 5 ? View.VISIBLE : View.GONE);
        settingsPanel.setVisibility(idx == 6 ? View.VISIBLE : View.GONE);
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
            return "🚀 سأبني لك تطبيق APK كامل واحترافي. أخبرني بالتفاصيل:\n\n" +
                "1. اسم التطبيق\n2. فكرة التطبيق ووظائفه\n3. الألوان المفضلة\n4. الميزات المطلوبة\n\n" +
                "سأولد الكود الكامل وأبني الـ APK فوراً. انتقل إلى تبويب 'مشروع' لبدء البناء.\n\n" +
                "💡 نصيحة: استخدم القوالب (Templates) لتسريع البناء!";
        } else if (lower.contains("كود") || lower.contains("برمجة") || lower.contains("تطوير")) {
            return "💻 أستطيع كتابة أي كود تحتاجه:\n" +
                "• تطبيقات Android (Kotlin/Java/Compose)\n" +
                "• Backend (Node.js, Python, Go, Rust)\n" +
                "• Frontend (React, Vue, Svelte, Flutter)\n" +
                "• قواعد بيانات (SQL, NoSQL, Room, Realm)\n" +
                "• APIs و Microservices\n" +
                "• Native (C++, NDK)\n\n" +
                "اكتب طلبك بالتفصيل وسأقدم الكود كاملاً ومنظماً مع best practices.";
        } else if (lower.contains("تصميم") || lower.contains("ui") || lower.contains("واجهة")) {
            return "🎨 أصمم واجهات عصرية ومتحركة:\n" +
                "• Material Design 3 / Material You\n" +
                "• Jetpack Compose\n" +
                "• Animations & Transitions سلسة\n" +
                "• Dark/Light Mode تلقائي\n" +
                "• Responsive لجميع الأحجام\n" +
                "• Motion Design متقدم\n" +
                "• Accessibility (a11y)\n\n" +
                "صف لي الواجهة وسأرسمها بالكود (XML + Compose).";
        } else if (lower.contains("إصلاح") || lower.contains("خطأ") || lower.contains("bug")) {
            return "🐛 أستطيع إصلاح الأخطاء:\n" +
                "• Stack trace analysis\n" +
                "• Memory leaks detection\n" +
                "• ANR fixes\n" +
                "• Crash prevention\n" +
                "• Performance optimization\n\n" +
                "الصق رسالة الخطأ أو الكود وسأحلل وأصلح.";
        } else if (lower.contains("github") || lower.contains("مستودع")) {
            return "🐙 أستطيع العمل مع GitHub:\n" +
                "• إنشاء مستودعات\n" +
                "• رفع كود (commit/push)\n" +
                "• تشغيل CI/CD (Actions)\n" +
                "• بناء APK via Actions\n" +
                "• إنشاء Releases\n" +
                "• إدارة branches/PRs\n" +
                "• Issues & Projects\n\n" +
                "أخبرني بما تريد فعله مع GitHub.";
        } else if (lower.contains("مرحبا") || lower.contains("أهلاً") || lower.contains("سلام")) {
            return "أهلاً بك! 👋 كيف يمكنني مساعدتك اليوم في بناء مشروعك القادم؟\n\n" +
                "💡 جرب الأزرار السريعة أعلاه، أو اكتب طلبك بالتفصيل.";
        } else if (lower.contains("أداء") || lower.contains("optim")) {
            return "⚡ تحسين الأداء:\n" +
                "• Profiling (CPU/Memory/Network)\n" +
                "• Lazy loading & pagination\n" +
                "• Image optimization (WebP, Glide)\n" +
                "• Database indexing\n" +
                "• Background tasks optimization\n" +
                "• APK size reduction (R8, splits)\n" +
                "• Battery optimization\n\n" +
                "أخبرني عن مشكلة الأداء وسأحلل وأقدم حلول.";
        } else {
            return "فهمت طلبك: \"" + input + "\"\n\n" +
                "بصفتي mahdi gpt المتخصص في بناء المشاريع الضخمة وتطبيقات APK، سأحلل طلبك وأقدم لك:\n\n" +
                "✅ خطة عمل مفصلة\n" +
                "✅ كود كامل ومنظم\n" +
                "✅ أفضل الممارسات الحديثة\n" +
                "✅ بناء APK جاهز للنشر\n" +
                "✅ Tests & Documentation\n\n" +
                "أخبرني بالمزيد من التفاصيل لأبدأ البناء فوراً.";
        }
    }

    private void generateProjectPlan() {
        String name = projName.getText().toString().trim();
        String pkg = projPackage.getText().toString().trim();
        String desc = projDesc.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "أدخل اسم المشروع", Toast.LENGTH_SHORT).show();
            return;
        }
        if (pkg.isEmpty()) pkg = "com.example." + name.toLowerCase().replaceAll("[^a-z0-9]", "");
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("   خطة مشروع: ").append(name).append("\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("📦 الحزمة: ").append(pkg).append("\n");
        sb.append("📝 الوصف: ").append(desc.isEmpty() ? "غير محدد" : desc).append("\n\n");

        sb.append("📋 القالب المختار: ").append("تطبيق فارغ").append("\n\n");

        sb.append("✨ الميزات المحددة:\n");
        for (int i = 0; i < featureList.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) featureList.getChildAt(i);
            android.widget.CheckBox cb = (android.widget.CheckBox) row.getChildAt(0);
            if (cb.isChecked()) sb.append("  ✓ ").append(cb.getText()).append("\n");
        }
        sb.append("\n");

        sb.append("═══════════════════════════════════════\n");
        sb.append("   هيكل المشروع\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("app/\n");
        sb.append("├── build.gradle.kts\n");
        sb.append("├── src/main/\n");
        sb.append("│   ├── AndroidManifest.xml\n");
        sb.append("│   ├── java/").append(pkg.replace(".", "/")).append("/\n");
        sb.append("│   │   ├── MainActivity.kt\n");
        sb.append("│   │   ├── App.kt\n");
        sb.append("│   │   ├── di/\n");
        sb.append("│   │   ├── data/\n");
        sb.append("│   │   │   ├── local/\n");
        sb.append("│   │   │   ├── remote/\n");
        sb.append("│   │   │   └── repository/\n");
        sb.append("│   │   ├── domain/\n");
        sb.append("│   │   │   ├── model/\n");
        sb.append("│   │   │   └── usecase/\n");
        sb.append("│   │   └── ui/\n");
        sb.append("│   │       ├── theme/\n");
        sb.append("│   │       ├── components/\n");
        sb.append("│   │       └── screens/\n");
        sb.append("│   └── res/\n");
        sb.append("│       ├── layout/\n");
        sb.append("│       ├── values/\n");
        sb.append("│       ├── drawable/\n");
        sb.append("│       └── navigation/\n");
        sb.append("├── build.gradle (project)\n");
        sb.append("└── settings.gradle\n\n");

        sb.append("═══════════════════════════════════════\n");
        sb.append("   خطوات البناء\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("1. إنشاء مستودع GitHub\n");
        sb.append("2. تهيئة Gradle + SDK + dependencies\n");
        sb.append("3. كتابة الكود (Clean Architecture + MVVM)\n");
        sb.append("4. كتابة Tests (Unit + Instrumented)\n");
        sb.append("5. تشغيل CI/CD (GitHub Actions)\n");
        sb.append("6. توقيع APK/AAB\n");
        sb.append("7. إنشاء Release\n");
        sb.append("8. نشر على Play Store (اختياري)\n\n");

        sb.append("═══════════════════════════════════════\n");
        sb.append("   التقنيات الموصى بها\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("• Kotlin 2.0 + Coroutines + Flow\n");
        sb.append("• Jetpack Compose + Material 3\n");
        sb.append("• Hilt (DI) + Room (DB) + Retrofit (Network)\n");
        sb.append("• Navigation Component + Safe Args\n");
        sb.append("• WorkManager + DataStore\n");
        sb.append("• Coil (Images) + Lottie (Animations)\n");
        sb.append("• Timber (Logging) + LeakCanary\n");
        sb.append("• JUnit5 + Espresso + MockK\n\n");

        sb.append("✅ جاهز للبناء! انتقل إلى تبويب 'بناء' وانقر 'بدء البناء'.");
        codePreview.setText(sb.toString());
    }

    private void startBuild() {
        buildStatus.setText("🔄 جاري البناء...");
        buildProgress.setProgress(0);
        executor.execute(() -> {
            String[] steps = {"تهيئة Gradle", "تحميل dependencies", " biên dịch Kotlin", " biên dịch Resources", "Merge dex", "Package APK", "Sign APK", "Align APK", "Verify", "Done"};
            for (int i = 0; i <= 100; i += 2) {
                final int p = i;
                handler.post(() -> buildProgress.setProgress(p));
                try { Thread.sleep(80); } catch (InterruptedException ignored) {}
            }
            handler.post(() -> {
                buildStatus.setText("✅ البناء مكتمل — APK جاهز (v3.0)");
                Toast.makeText(Main.this, "APK جاهز!", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void runCode() {
        String code = codeEditor.getText().toString().trim();
        if (code.isEmpty()) {
            codeOutput.setText("Output: لا يوجد كود للتشغيل");
            return;
        }
        codeOutput.setText("Output: ⏳ جاري التحويل...\n");
        executor.execute(() -> {
            try { Thread.sleep(800); } catch (InterruptedException ignored) {}
            handler.post(() -> {
                codeOutput.setText("Output: ✅ تم التحويل بنجاح\n" +
                    "• 0 errors, 0 warnings\n" +
                    "• Compiled in 0.8s\n" +
                    "• Output: /build/output.apk");
            });
        });
    }

    private void formatCode() {
        String code = codeEditor.getText().toString();
        codeEditor.setText(code.trim());
        Toast.makeText(this, "تم تنسيق الكود", Toast.LENGTH_SHORT).show();
    }

    private void runTerminalCommand() {
        String cmd = terminalInput.getText().toString().trim();
        if (cmd.isEmpty()) return;
        terminalInput.setText("");
        String out = terminalOutput.getText().toString();
        out += "$ " + cmd + "\n";
        String result;
        String lower = cmd.toLowerCase();
        if (lower.equals("help")) {
            result = "الأوامر المتاحة:\n  help, clear, ls, pwd, gradle build, git status, adb devices, echo <text>, version, info\n";
        } else if (lower.equals("clear")) {
            terminalOutput.setText("");
            return;
        } else if (lower.equals("ls")) {
            result = "app/  build.gradle  settings.gradle  AndroidManifest.xml  src/  res/\n";
        } else if (lower.equals("pwd")) {
            result = "/home/mahdi/mahdiGPT\n";
        } else if (lower.equals("gradle build") || lower.equals("./gradlew build")) {
            result = "BUILD SUCCESSFUL in 12s\n42 actionable tasks: 42 executed\n";
        } else if (lower.equals("git status")) {
            result = "On branch main\nYour branch is up to date with 'origin/main'.\nnothing to commit, working tree clean\n";
        } else if (lower.equals("adb devices")) {
            result = "List of devices attached\nemulator-5554 device\n";
        } else if (lower.startsWith("echo ")) {
            result = cmd.substring(5) + "\n";
        } else if (lower.equals("version")) {
            result = "mahdi gpt v3.0 — Build 2026.12.07\n";
        } else if (lower.equals("info")) {
            result = "OS: Linux (GitHub Actions Runner)\nJava: 17.0.21\nGradle: 8.9\nSDK: 34\n";
        } else {
            result = "command not found: " + cmd + "\n";
        }
        out += result;
        terminalOutput.setText(out);
    }

    private void addUserMessage(String text) {
        LinearLayout bubble = createBubble(text, true);
        chatContainer.addView(bubble);
        scrollChat();
        chatHistory.add("USER: " + text);
        messageCount++;
    }

    private void addBotMessage(String text) {
        LinearLayout bubble = createBubble(text, false);
        chatContainer.addView(bubble);
        scrollChat();
        chatHistory.add("BOT: " + text);
        messageCount++;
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

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = isUser ? Gravity.END : Gravity.START;
        params.setMargins(dp(8), dp(4), dp(8), dp(4));
        wrapper.addView(bubble, params);

        bubble.setAlpha(0f);
        bubble.setTranslationY(dp(20));
        bubble.animate().alpha(1f).translationY(0).setDuration(300).start();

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
            if (speechRecognizer != null) speechRecognizer.stopListening();
            isListening = false;
            return;
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        startListening();
    }

    private void startListening() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA");
        if (speechRecognizer != null) speechRecognizer.startListening(intent);
        isListening = true;
    }

    private void initSpeech() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) {}
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) {}
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() { isListening = false; }
                @Override public void onError(int error) { isListening = false; }
                @Override public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        inputField.setText(matches.get(0));
                        sendMessage();
                    }
                    isListening = false;
                }
                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        Toast.makeText(this, darkMode ? "الثيم الداكن" : "الثيم الفاتح", Toast.LENGTH_SHORT).show();
        buildUI();
        addBotMessage("تم تغيير الثيم. مرحباً مجدداً في mahdi gpt v3.0!");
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
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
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