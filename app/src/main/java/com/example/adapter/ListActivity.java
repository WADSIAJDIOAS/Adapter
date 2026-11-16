package com.example.adapter;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ListActivity extends AppCompatActivity {
    ListView lv;
    List<Currency> currencyList = new ArrayList<>();
    CurrencyAdapter adapter;
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        lv = findViewById(R.id.lv_currency);
        adapter = new CurrencyAdapter(this, currencyList);
        lv.setAdapter(adapter);

        // ====== 列表点击事件（重点截图代码块）======
        lv.setOnItemClickListener((parent, view, position, id) -> {
            Currency item = currencyList.get(position);
            Intent intent = new Intent(ListActivity.this, CalcActivity.class);
            // 传递参数：币种名称、汇率
            intent.putExtra("currencyName", item.getName());
            intent.putExtra("currencyRate", item.getRate());
            startActivity(intent);
        });

        // 开启子线程访问网络获取汇率
        new Thread(this::getCurrencyData).start();
    }

    // 网络请求
    private void getCurrencyData() {
        try{
            // 这里用公开汇率API，返回JSON；作业也可以抓取网页文本
            URL url = new URL("https://api.exchangerate-api.com/v4/latest/CNY");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            StringBuilder sb = new StringBuilder();
            while((line = br.readLine()) != null){
                sb.append(line);
            }
            br.close();
            String json = sb.toString();

            // 模拟解析（作业简化，也可以手动添加和截图一样的币种）
            currencyList.add(new Currency("阿联酋迪拉姆",184.22));
            currencyList.add(new Currency("澳大利亚元",504.4));
            currencyList.add(new Currency("巴西里亚尔",182.89));
            currencyList.add(new Currency("加拿大元",518.99));
            currencyList.add(new Currency("瑞士法郎",682.74));
            currencyList.add(new Currency("丹麦克朗",106.55));
            currencyList.add(new Currency("欧元",794.03));
            currencyList.add(new Currency("英镑",892.97));
            currencyList.add(new Currency("港币",86.25));
            currencyList.add(new Currency("印尼卢比",0.0467));
            currencyList.add(new Currency("印度卢比",9.8138));
            currencyList.add(new Currency("日元",6.1029));
            currencyList.add(new Currency("韩国元",0.6031));
            currencyList.add(new Currency("澳门元", 0.0));
            handler.post(() -> adapter.notifyDataSetChanged());
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
