package com.wadsiajdioas.healthmate.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Arrays;

/** 自绘柱状图：展示近 7 天数据，无第三方图表库。 */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float[] values = new float[7];
    private String[] labels = new String[7];
    private int barColor = Color.parseColor("#2E9E8F");

    public BarChartView(Context context) { super(context); init(); }
    public BarChartView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        barPaint.setColor(barColor);
        textPaint.setColor(Color.parseColor("#6B7A8D"));
        textPaint.setTextSize(24f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        axisPaint.setColor(Color.parseColor("#E8EDF2"));
        axisPaint.setStrokeWidth(2f);
    }

    public void setData(float[] values, String[] labels, int color) {
        this.values = Arrays.copyOf(values, 7);
        this.labels = Arrays.copyOf(labels, 7);
        this.barColor = color;
        barPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float max = 1f;
        for (float v : values) if (v > max) max = v;

        float baseline = h - 44f;
        float chartTop = 24f;
        float usable = baseline - chartTop;

        canvas.drawLine(12f, baseline, w - 12f, baseline, axisPaint);

        float slot = (w - 32f) / 7f;
        float barWidth = Math.min(slot * 0.6f, 48f);
        for (int i = 0; i < 7; i++) {
            float cx = 16f + slot * i + slot / 2f;
            float ratio = values[i] / max;
            float barHeight = Math.max(2f, ratio * usable * 0.86f);
            canvas.drawRect(cx - barWidth / 2f, baseline - barHeight,
                    cx + barWidth / 2f, baseline, barPaint);
            canvas.drawText(labels[i], cx, h - 12f, textPaint);
            if (values[i] > 0) {
                canvas.drawText(formatValue(values[i]), cx, baseline - barHeight - 10f, textPaint);
            }
        }
    }

    private String formatValue(float v) {
        if (v >= 1000) return String.format(java.util.Locale.getDefault(), "%.1fk", v / 1000f);
        return String.format(java.util.Locale.getDefault(), "%.0f", v);
    }
}
