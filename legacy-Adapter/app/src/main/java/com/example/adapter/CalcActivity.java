package com.example.adapter;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CalcActivity extends AppCompatActivity {
    private String currencyName;
    private double rate;
    private TextView tvTitle, tvResult;
    private EditText etRmb;
    private Button btnCalc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calc);
        tvTitle = findViewById(R.id.tv_title);
        etRmb = findViewById(R.id.et_rmb);
        btnCalc = findViewById(R.id.btn_calc);
        tvResult = findViewById(R.id.tv_result);

        // ===== 获取上个页面传过来的参数（截图这块）=====
        if(getIntent() != null){
            currencyName = getIntent().getStringExtra("currencyName");
            rate = getIntent().getDoubleExtra("currencyRate", 0);
        }
        tvTitle.setText(currencyName);

        // ===== 汇率计算代码（截图这块）=====
        btnCalc.setOnClickListener(v -> {
            String inputStr = etRmb.getText().toString();
            if(inputStr.isEmpty()) return;
            double rmb = Double.parseDouble(inputStr);
            // 汇率公式：外币 = 人民币 / 汇率（根据你给的汇率定义自行调整）
            double out = rmb / rate;
            tvResult.setText("换算结果：" + out);
        });
    }
}
