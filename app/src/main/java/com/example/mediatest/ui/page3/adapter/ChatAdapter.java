package com.example.mediatest.ui.page3.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.mediatest.R;
import com.example.mediatest.ui.model.ChatMessage;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<ChatMessage> chatList;
    private OnChatClickListener onChatClickListener;

    public interface OnChatClickListener {

        void onChatClick(ChatMessage chatMessage);
    }

    public ChatAdapter(List<ChatMessage> chatList, OnChatClickListener onChatClickListener) {
        this.chatList = chatList;
        this.onChatClickListener = onChatClickListener;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = chatList.get(position);
        holder.name.setText(message.getName());
        holder.lastMessage.setText(message.getLastMessage());
        holder.date.setText(message.getDate());
        Glide.with(holder.avatar.getContext())
                .load(message.getAvatarUrl())
                .into(holder.avatar);
        holder.itemView.setOnClickListener(v -> {
            if (onChatClickListener != null) {
                onChatClickListener.onChatClick(message);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            showPopupMenu(v, position);
            return true;
        });
    }

    private void showPopupMenu(View view, int position) {
        pinChat(position);
    }

    private void pinChat(int position) {
        ChatMessage chatMessage = chatList.get(position);
        chatList.remove(position);
        chatList.add(0, chatMessage);
        notifyItemMoved(position, 0);
    }

    private void deleteChat(int position) {
        chatList.remove(position);
        notifyItemRemoved(position);
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {

        ImageView avatar;
        TextView name;
        TextView lastMessage;
        TextView date;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.chat_avatar);
            name = itemView.findViewById(R.id.chat_name);
            lastMessage = itemView.findViewById(R.id.chat_last_message);
            date = itemView.findViewById(R.id.chat_time);
        }
    }
}
