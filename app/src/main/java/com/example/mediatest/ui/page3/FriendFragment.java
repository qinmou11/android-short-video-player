package com.example.mediatest.ui.page3;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mediatest.R;
import com.example.mediatest.ui.model.ChatMessage;
import com.example.mediatest.ui.model.Friend;
import com.example.mediatest.ui.page3.adapter.ChatAdapter;
import com.example.mediatest.ui.page3.adapter.FriendAdapter;
import com.example.mediatest.utils.ThreadPoolManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FriendFragment extends Fragment {

    private Random random;
    private List<String> avatarUrls;
    private List<String> friendNames;
    private List<String> chatMessages;
    private RecyclerView recyclerViewFriends;
    private RecyclerView recyclerViewChats;
    private List<Friend> friendList;
    private List<ChatMessage> chatList;

    public static FriendFragment newInstance() {
        FriendFragment fragment = new FriendFragment();
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fg_friend, container, false);
        random = new Random();
        friendNames = new ArrayList<>();
        friendNames.add("Alice");
        friendNames.add("Bob");
        friendNames.add("Charlie");
        friendNames.add("David");
        friendNames.add("Eve");
        friendNames.add("Frank");
        friendNames.add("Grace");
        friendNames.add("Henry");
        friendNames.add("Ivy");
        friendNames.add("Jack");
        friendNames.add("Kate");
        friendNames.add("Leo");
        friendNames.add("Mia");
        friendNames.add("Noah");
        friendNames.add("Olivia");
        friendNames.add("Peter");
        friendNames.add("Quinn");
        friendNames.add("Ryan");
        friendNames.add("Sophia");
        friendNames.add("Thomas");
        chatMessages = new ArrayList<>();
        chatMessages.add("Hey, how are you?");
        chatMessages.add("Let's meet tomorrow!");
        chatMessages.add("Did you see the game last night?");
        chatMessages.add("I'm going to the store, do you need anything?");
        chatMessages.add("Happy birthday!");
        chatMessages.add("What's your plan for the weekend?");
        chatMessages.add("I just watched a great movie!");
        chatMessages.add("Can you help me with this?");
        chatMessages.add("I'll be there in 10 minutes.");
        chatMessages.add("Thanks for your help!");
        chatMessages.add("How was your day?");
        chatMessages.add("Have you heard the news?");
        chatMessages.add("What's up?");
        chatMessages.add("I miss you!");
        chatMessages.add("Let's go out this weekend.");
        chatMessages.add("Do you have any plans?");
        chatMessages.add("I need your advice.");
        chatMessages.add("Great job!");
        chatMessages.add("I'm so excited!");
        chatMessages.add("That's amazing!");
        recyclerViewFriends = view.findViewById(R.id.recycler_view_friends);
        recyclerViewFriends.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewChats = view.findViewById(R.id.recycler_view_chats);
        recyclerViewChats.setLayoutManager(new LinearLayoutManager(getContext()));
        ThreadPoolManager.getInstance().executeIO(() -> {
            avatarUrls = loadAvatarUrlsFromJson();
            friendList = getDummyFriends();
            chatList = getDummyChats();
            ThreadPoolManager.getInstance().runOnMainThread(() -> {
                FriendAdapter friendAdapter = new FriendAdapter(friendList, friend -> {
                    Toast.makeText(getContext(), "点击了好友: " + friend.getName(), Toast.LENGTH_SHORT).show();
                });
                recyclerViewFriends.setAdapter(friendAdapter);
                ChatAdapter chatAdapter = new ChatAdapter(chatList, chatMessage -> {
                    Toast.makeText(getContext(), "点击了聊天: " + chatMessage.getName(), Toast.LENGTH_SHORT).show();
                });
                recyclerViewChats.setAdapter(chatAdapter);
            });
        });
        return view;
    }

    private List<String> loadAvatarUrlsFromJson() {
        List<String> avatarUrls = new ArrayList<>();
        try {
            InputStream is = requireContext().getAssets().open("photos_data.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length() && i < 20; i++) {
                JSONObject photo = jsonArray.getJSONObject(i);
                JSONObject src = photo.getJSONObject("src");
                String tinyUrl = src.getString("tiny");
                avatarUrls.add(tinyUrl);
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return avatarUrls;
    }

    private List<Friend> getDummyFriends() {
        List<Friend> friends = new ArrayList<>();
        for (int i = 0; i < friendNames.size() && i < 20; i++) {
            if (!friendNames.isEmpty() && !avatarUrls.isEmpty()) {
                String name = friendNames.get(i);
                String avatarUrl = avatarUrls.get(i % avatarUrls.size());
                friends.add(new Friend(name, avatarUrl));
            }
        }
        return friends;
    }

    private List<ChatMessage> getDummyChats() {
        List<ChatMessage> messages = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            if (!friendNames.isEmpty() && !chatMessages.isEmpty() && !avatarUrls.isEmpty()) {
                String sender = friendNames.get(random.nextInt(friendNames.size()));
                String message = chatMessages.get(random.nextInt(chatMessages.size()));
                int hour = random.nextInt(24);
                int minute = random.nextInt(60);
                String time = String.format("%02d:%02d", hour, minute);
                String avatarUrl = avatarUrls.get(random.nextInt(avatarUrls.size()));
                messages.add(new ChatMessage(sender, message, time, avatarUrl));
            }
        }
        return messages;
    }
}
