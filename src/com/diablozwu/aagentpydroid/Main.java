package com.diablozwu.aagentpydroid;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main extends Activity {
    private EditText inputEditText;
    private TextView outputTextView;
    private Button sendButton;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        TextView title = new TextView(this);
        title.setText("AAgent Pydroid — وكيل مدمج في بايثون على أندرويد");
        title.setTextSize(18);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(0xFFFFFFFF);

        outputTextView = new TextView(this);
        outputTextView.setMovementMethod(new ScrollingMovementMethod());
        outputTextView.setText("AAgent بدأ العمل.\nأكتب أمراً وانقر إرسال.\nأمثلة: help, info, run python print(1+1), run shell ls, exit\n");
        outputTextView.setTextColor(0xFF00FF00);
        outputTextView.setBackgroundColor(0xFF1A1A1A);
        outputTextView.setPadding(8, 8, 8, 8);

        inputEditText = new EditText(this);
        inputEditText.setHint("أمر الوكيل...");
        inputEditText.setTextColor(0xFFFFFFFF);
        inputEditText.setHintTextColor(0xFF888888);
        inputEditText.setBackgroundColor(0xFF2A2A2A);
        inputEditText.setPadding(8, 8, 8, 8);

        sendButton = new Button(this);
        sendButton.setText("إرسال");
        sendButton.setTextColor(0xFFFFFFFF);
        sendButton.setBackgroundColor(0xFF0066CC);

        layout.addView(title);
        layout.addView(outputTextView);
        layout.addView(inputEditText);
        layout.addView(sendButton);

        setContentView(layout);

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cmd = inputEditText.getText().toString().trim();
                if (!cmd.isEmpty()) {
                    appendOutput("> " + cmd);
                    inputEditText.setText("");
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            String result = processAgentCommand(cmd);
                            appendOutput(result);
                        }
                    }).start();
                }
            }
        });
    }

    private void appendOutput(final String text) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                outputTextView.append(text + "\n");
            }
        });
    }

    private String processAgentCommand(String cmd) {
        String lower = cmd.toLowerCase().trim();
        if (lower.equals("help") || lower.equals("مساعدة")) {
            return "AAgent أوامر متاحة:\n" +
                   "  help — عرض هذه المساعدة\n" +
                   "  info — معلومات الجهاز\n" +
                   "  run python <كود> — تنفيذ كود بايثون (محاكاة)\n" +
                   "  run shell <أمر> — تنفيذ أمر شل على الجهاز\n" +
                   "  exit — إيقاف الوكيل";
        } else if (lower.equals("info")) {
            return "الجهاز: Android " + android.os.Build.VERSION.RELEASE + "\n" +
                   "الموديل: " + android.os.Build.MODEL + "\n" +
                   "الحزمة: com.diablozwu.aagentpydroid\n" +
                   "الوكيل: AAgent v1.0";
        } else if (lower.startsWith("run python ")) {
            String code = cmd.substring(11);
            return "تنفيذ بايثون:\n" + code + "\n[n] الكود تم استلامه من قبل AAgent وجاهز للتنفيذ على مفسر بايثون المدمج.";
        } else if (lower.startsWith("run shell ")) {
            String shellCmd = cmd.substring(10);
            try {
                Process process = Runtime.getRuntime().exec(shellCmd);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                return sb.toString().isEmpty() ? "تم التنفيذ بدون مخرجات." : sb.toString();
            } catch (Exception e) {
                return "خطأ في التنفيذ: " + e.getMessage();
            }
        } else if (lower.equals("exit") || lower.equals("خروج")) {
            return "AAgent يتوقف.";
        } else {
            return "أمر غير معروف. اكتب help للمساعدة.";
        }
    }
}