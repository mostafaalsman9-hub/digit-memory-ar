package com.mostafa.digitmemory;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final Handler h = new Handler();
    final Random rnd = new Random();
    TextView shown, info;
    EditText input;
    Button action;
    int level = 1;
    String target = "";
    boolean showing = false;
    boolean waitingAnswer = false;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Digit Memory", "ذاكرة الأرقام"));
        sp = getSharedPreferences("dm", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        TextView title = new TextView(this);
        title.setText(t("Digit Memory", "ذاكرة الأرقام"));
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        info = new TextView(this);
        info.setGravity(Gravity.CENTER);
        info.setTextSize(16);
        info.setPadding(0, dp(12), 0, dp(12));
        root.addView(info);
        shown = new TextView(this);
        shown.setTextSize(44);
        shown.setGravity(Gravity.CENTER);
        shown.setMinHeight(dp(120));
        root.addView(shown);
        input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setGravity(Gravity.CENTER);
        input.setHint(t("Type the number", "اكتب الرقم"));
        input.setEnabled(false);
        root.addView(input);
        action = new Button(this);
        action.setText(t("Start", "ابدأ"));
        action.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { onAction(); }
        });
        root.addView(action);
        setContentView(root);
        updateInfo();
    }

    void updateInfo() {
        info.setText(t("Level ", "المرحلة ") + level + "   |   " + t("Best: ", "أعلى مرحلة: ") + sp.getInt("best", 0));
    }

    void onAction() {
        if (showing) return;
        if (waitingAnswer) {
            String a = input.getText().toString().trim();
            waitingAnswer = false;
            input.setEnabled(false);
            if (a.equals(target)) {
                int best = sp.getInt("best", 0);
                if (level > best) sp.edit().putInt("best", level).apply();
                shown.setText(t("Correct!", "صح!"));
                level++;
                action.setText(t("Next level", "المرحلة الجاية"));
            } else {
                shown.setText(t("Wrong. It was ", "غلط. كان ") + target);
                level = 1;
                action.setText(t("Start over", "ابدأ من جديد"));
            }
            updateInfo();
            return;
        }
        startRound();
    }

    void startRound() {
        StringBuilder sb = new StringBuilder();
        int len = level + 2;
        for (int i = 0; i < len; i++) sb.append(rnd.nextInt(10));
        target = sb.toString();
        shown.setText(target);
        showing = true;
        input.setText("");
        input.setEnabled(false);
        action.setEnabled(false);
        h.postDelayed(new Runnable() {
            public void run() {
                shown.setText("?");
                showing = false;
                waitingAnswer = true;
                input.setEnabled(true);
                input.requestFocus();
                action.setEnabled(true);
                action.setText(t("Check", "تأكيد"));
            }
        }, 1000 + 400L * level);
    }
}
