package com.wadsiajdioas.healthmate;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** 健康知识小问答：5 道题，答完显示得分。 */
public class QuizActivity extends AppCompatActivity {

    private static final String[][] QUESTIONS = {
            {"成人每天建议睡眠时间约为？", "5 小时", "7–9 小时", "12 小时", "1"},
            {"BMI 的正常范围一般是？", "18.5–23.9", "24–27.9", "28 以上", "0"},
            {"下列哪个习惯有利于健康？", "久坐不动", "每天适量饮水", "经常熬夜", "1"},
            {"成人每天建议饮水约？", "500 ml", "1500–2000 ml", "5000 ml", "1"},
            {"每周建议中等强度运动至少？", "0 分钟", "30 分钟", "150 分钟", "2"}
    };

    private int index = 0;
    private int score = 0;

    private TextView tvProgress, tvQuestion;
    private RadioGroup rgOptions;
    private Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("健康知识问答");

        tvProgress = findViewById(R.id.tvQuizProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        rgOptions = findViewById(R.id.rgOptions);
        btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(v -> onNext());
        showQuestion();
    }

    private void showQuestion() {
        String[] q = QUESTIONS[index];
        tvProgress.setText("第 " + (index + 1) + " / " + QUESTIONS.length + " 题");
        tvQuestion.setText(q[0]);
        ((RadioButton) findViewById(R.id.opt0)).setText(q[1]);
        ((RadioButton) findViewById(R.id.opt1)).setText(q[2]);
        ((RadioButton) findViewById(R.id.opt2)).setText(q[3]);
        rgOptions.clearCheck();
        btnNext.setText(index == QUESTIONS.length - 1 ? "查看结果" : "下一题");
    }

    private void onNext() {
        int checked = rgOptions.getCheckedRadioButtonId();
        if (checked == -1) {
            Toast.makeText(this, "请先选择一个答案", Toast.LENGTH_SHORT).show();
            return;
        }
        int selected = checked == R.id.opt0 ? 0 : checked == R.id.opt1 ? 1 : 2;
        int correct = Integer.parseInt(QUESTIONS[index][4]);
        if (selected == correct) score++;

        index++;
        if (index < QUESTIONS.length) {
            showQuestion();
        } else {
            showResult();
        }
    }

    private void showResult() {
        String comment = score == QUESTIONS.length ? "太棒了，健康知识满分！"
                : score >= 3 ? "不错，继续保持健康好习惯！" : "再多了解一些健康知识吧！";
        new MaterialAlertDialogBuilder(this)
                .setTitle("答题完成")
                .setMessage("得分：" + score + " / " + QUESTIONS.length + "\n" + comment)
                .setCancelable(false)
                .setPositiveButton("再答一次", (d, w) -> { index = 0; score = 0; showQuestion(); })
                .setNegativeButton("关闭", (d, w) -> finish())
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
