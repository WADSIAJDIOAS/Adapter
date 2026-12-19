package com.example.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class CurrencyAdapter extends ArrayAdapter<Currency> {
    private Context ctx;
    private List<Currency> list;

    public CurrencyAdapter(Context context, List<Currency> objects) {
        super(context, 0, objects);
        ctx = context;
        list = objects;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(ctx).inflate(R.layout.list_item, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tv_name);
            holder.tvRate = convertView.findViewById(R.id.tv_rate);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        Currency c = list.get(position);
        holder.tvName.setText(c.getName());
        holder.tvRate.setText(String.valueOf(c.getRate()));
        return convertView;
    }

    static class ViewHolder{
        TextView tvName, tvRate;
    }
}

