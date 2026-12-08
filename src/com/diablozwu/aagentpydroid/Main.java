package com.diablozwu.aagentpydroid;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.ScrollingMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Typeface;
import android.graphics.Color;

public class Main extends Activity {
    private static final int DARK_BG = Color.parseColor("#1E1E1E");
    private static final int PANEL_BG = Color.parseColor("#252526");
    private static final int ACCENT = Color.parseColor("#0066CC");
    private static final int SUCCESS = Color.parseColor("#00C851");
    private static final int DANGER = Color.parseColor("#D14343");
    private static final int TEXT_GREEN = Color.parseColor("#00FF00");
    private static final int TEXT_GRAY = Color.parseColor("#CCCCCC");
    private static final int TEXT_WHITE = Color.parseColor("#FFFFFF");
    private static final int BLACK = Color.parseColor("#000000");

    private EditText codeEditor;
    private TextView lineNumbers;
    private TextView outputView;
    private TextView statusBar;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(DARK_BG);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            // شريط العنوان العلوي
            LinearLayout topBar = new LinearLayout(this);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setBackgroundColor(PANEL_BG);
            topBar.setPadding(dp(12), dp(8), dp(12), dp(8));
            topBar.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

            TextView title = new TextView(this);
            title.setText("AAgent Pydroid Pro");
            title.setTextSize(18);
            title.setTextColor(TEXT_WHITE);
            title.setTypeface(null, Typeface.BOLD);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            title.setLayoutParams(titleParams);

            Button menuBtn = new Button(this);
            menuBtn.setText("≡");
            menuBtn.setTextColor(TEXT_WHITE);
            menuBtn.setBackgroundColor(0x00000000);
            menuBtn.setPadding(dp(8), 0, dp(8), 0);
            menuBtn.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            topBar.addView(title);
            topBar.addView(menuBtn);
            root.addView(topBar);

            // منطقة المحرر مع ترقيم الأسطر
            LinearLayout editorContainer = new LinearLayout(this);
            editorContainer.setOrientation(LinearLayout.HORIZONTAL);
            editorContainer.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0));
            ((LinearLayout.LayoutParams) editorContainer.getLayoutParams()).weight = 1;

            lineNumbers = new TextView(this);
            lineNumbers.setText("1\n2\n3\n4\n5\n6\n7\n8\n9\n10");
            lineNumbers.setTextSize(14);
            lineNumbers.setTextColor(TEXT_GRAY);
            lineNumbers.setBackgroundColor(PANEL_BG);
            lineNumbers.setPadding(dp(8), dp(8), dp(8), dp(8));
            lineNumbers.setGravity(Gravity.TOP | Gravity.RIGHT);
            lineNumbers.setLayoutParams(new LinearLayout.LayoutParams(dp(40), ViewGroup.LayoutParams.MATCH_PARENT));

            ScrollView editorScroll = new ScrollView(this);
            editorScroll.setFillViewport(true);

            codeEditor = new EditText(this);
            codeEditor.setTextSize(14);
            codeEditor.setTextColor(TEXT_GREEN);
            codeEditor.setBackgroundColor(DARK_BG);
            codeEditor.setPadding(dp(12), dp(8), dp(12), dp(8));
            codeEditor.setTypeface(Typeface.MONOSPACE);
            codeEditor.setGravity(Gravity.TOP | Gravity.LEFT);
            codeEditor.setMinLines(12);
            codeEditor.setHint("// اكتب كود بايثون هنا...\nprint('مرحبا من AAgent')\n");
            codeEditor.setHintTextColor(0xFF666666);
            codeEditor.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            editorScroll.addView(codeEditor);

            editorContainer.addView(lineNumbers);
            editorContainer.addView(editorScroll);
            root.addView(editorContainer);

            // شريط الأزرار
            LinearLayout buttonBar = new LinearLayout(this);
            buttonBar.setOrientation(LinearLayout.HORIZONTAL);
            buttonBar.setBackgroundColor(PANEL_BG);
            buttonBar.setPadding(dp(8), dp(6), dp(8), dp(6));
            buttonBar.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

            Button runBtn = styledButton("تشغيل", SUCCESS);
            Button stopBtn = styledButton("إيقاف", DANGER);
            Button clearBtn = styledButton("مسح", 0xFF888888);
            Button saveBtn = styledButton("حفظ", ACCENT);

            runBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { runCode(); }
            });
            stopBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { appendOutput("[!] تم إرسال أمر الإيقاف."); }
            });
            clearBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { outputView.setText(""); }
            });
            saveBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { appendOutput("[+] تم حفظ الملف (محلي)."); }
            });

            buttonBar.addView(runBtn);
            buttonBar.addView(stopBtn);
            buttonBar.addView(clearBtn);
            buttonBar.addView(saveBtn);
            root.addView(buttonBar);

            // منطقة الإخراج
            ScrollView outputScroll = new ScrollView(this);
            outputScroll.setFillViewport(true);

            outputView = new TextView(this);
            outputView.setMovementMethod(new ScrollingMovementMethod());
            outputView.setTextSize(13);
            outputView.setTextColor(TEXT_GREEN);
            outputView.setBackgroundColor(BLACK);
            outputView.setPadding(dp(10), dp(8), dp(10), dp(8));
            outputView.setTypeface(Typeface.MONOSPACE);
            outputView.setText("AAgent Pydroid Pro بدأ العمل.\nالنظام جاهز.\nأكتب كود بايثون في المحرر وانقر تشغيل.\nأمثلة أوامر سريعة:\n  help\n  info\n  run shell ls\n");
            outputView.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0));
            ((LinearLayout.LayoutParams) outputView.getLayoutParams()).weight = 1;

            outputScroll.addView(outputView);
            root.addView(outputScroll);

            // شريط الحالة السفلي
            statusBar = new TextView(this);
            statusBar.setTextSize(12);
            statusBar.setTextColor(TEXT_GRAY);
            statusBar.setBackgroundColor(PANEL_BG);
            statusBar.setPadding(dp(10), dp(4), dp(10), dp(4));
            statusBar.setText("Android " + android.os.Build.VERSION.RELEASE + " | " +
                    android.os.Build.MODEL + " | حزمة: com.diablozwu.aagentpydroid | AAgent v1.3");
            statusBar.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(30)));
            root.addView(statusBar);

            setContentView(root);
        } catch (Exception e) {
            TextView errorView = new TextView(this);
            errorView.setText("خطأ في بدء التطبيق:\n" + e.toString());
            errorView.setTextColor(Color.RED);
            errorView.setTextSize(16);
            errorView.setGravity(Gravity.CENTER);
            setContentView(errorView);
        }
    }

    private Button styledButton(String text, int color) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(TEXT_WHITE);
        b.setBackgroundColor(color);
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return b;
    }

    private int dp(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                getResources().getDisplayMetrics());
    }

    private void runCode() {
        String code = codeEditor.getText().toString().trim();
        if (code.isEmpty()) {
            appendOutput("[!] المحرر فارغ.");
            return;
        }
        appendOutput(">>> تنفيذ الكود:");
        appendOutput(code);
        appendOutput("[n] تم استلام الكود من قبل AAgent وجاهز للتنفيذ على مفسر بايثون المدمج.");
        appendOutput("---");
    }

    private void appendOutput(final String text) {
        mainHandler.post(new Runnable() {
            public void run() {
                outputView.append(text + "\n");
                outputView.scrollTo(0, outputView.getBottom());
            }
        });
    }
}