package com.example.mediatest.ui.page1.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mediatest.R;
import java.util.List;

public class TabAdapter extends RecyclerView.Adapter<TabAdapter.TabViewHolder> {

    private List<String> tabList;
    private Context context;
    private OnTabClickListener onTabClickListener;
    private int selectedPosition = 0;

    public interface OnTabClickListener {

        void onTabClick(int position);
    }

    public TabAdapter(List<String> tabList, Context context) {
        this.tabList = tabList;
        this.context = context;
    }

    public void setOnTabClickListener(OnTabClickListener listener) {
        this.onTabClickListener = listener;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tab, parent, false);
        return new TabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TabViewHolder holder, @SuppressLint("RecyclerView") int position) {
        String tabText = tabList.get(position);
        holder.tabTextView.setText(tabText);
        if (selectedPosition == position) {
            holder.tabTextView.setTextColor(context.getResources().getColor(R.color.selected_color));
        } else {
            holder.tabTextView.setTextColor(context.getResources().getColor(R.color.unselected_color));
        }
        holder.tabTextView.setOnClickListener(v -> {
            selectedPosition = position;
            notifyDataSetChanged();
            if (onTabClickListener != null) {
                onTabClickListener.onTabClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tabList.size();
    }

    public static class TabViewHolder extends RecyclerView.ViewHolder {

        TextView tabTextView;

        public TabViewHolder(@NonNull View itemView) {
            super(itemView);
            tabTextView = itemView.findViewById(R.id.tabTextView);
        }
    }
}
