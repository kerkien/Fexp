package com.example.foodexpress;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class CustomFoodAdapter extends ArrayAdapter {
    int custom_layout_id;
    List<Food> food_list ;
    public CustomFoodAdapter(Context context, int resource,
                         List<Food> objects)
    {
        super(context, resource, objects);
        food_list = objects;
        custom_layout_id = resource;
    }

    @Override public int getCount()
    {
        return food_list.size();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            LayoutInflater inflater = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            v = inflater.inflate(custom_layout_id, null);
        }

        ImageView favicon = v.findViewById(R.id.favicon);
        ImageView prodimg = v.findViewById(R.id.prodimg);
        TextView prodname = v.findViewById(R.id.prodname);

        Food food = food_list.get(position);

        favicon.setImageResource(R.drawable.baseline_favorite_border_24);
        prodimg.setImageResource(food.getImageResId()); // ✅ Use dynamic image
        prodname.setText(food.getName());

        return v;
    }

}
