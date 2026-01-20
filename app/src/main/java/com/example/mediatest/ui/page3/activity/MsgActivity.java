package com.example.mediatest.ui.page3.activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mediatest.R;
import com.example.mediatest.ui.model.Message;
import com.example.mediatest.ui.page3.adapter.MsgAdapter;
import com.example.mediatest.ui.page3.viewmodel.MessageViewModel;
import java.util.ArrayList;
import java.util.List;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class MsgActivity extends AppCompatActivity {

    private static final String TAG = "MsgActivity";
    private List<Message> msgList = new ArrayList<>();
    private EditText inputText;
    private Button send;
    private RecyclerView msgRecyclerView;
    private MsgAdapter adapter;
    private WebSocket webSocket;
    private OkHttpClient client;
    private MessageViewModel messageViewModel;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        inputText = findViewById(R.id.input_text);
        send = findViewById(R.id.send);
        msgRecyclerView = findViewById(R.id.msg_recycler_view);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        msgRecyclerView.setLayoutManager(layoutManager);
        adapter = new MsgAdapter(msgList);
        msgRecyclerView.setAdapter(adapter);
        createWs();
        messageViewModel = new ViewModelProvider(this).get(MessageViewModel.class);
        messageViewModel.getMessagesByUserId(6).observe(this, new Observer<List<Message>>() {
            @Override
            public void onChanged(List<Message> messages) {
                msgList.clear();
                for (Message message : messages) {
                    msgList.add(message);
                }
                adapter.notifyDataSetChanged();
                msgRecyclerView.scrollToPosition(msgList.size() - 1);
            }
        });
        send.setOnClickListener(v -> {
            String content = inputText.getText().toString();
            if (!"".equals(content)) {
                Message message = new Message();
                message.setContent(content);
                message.setMessageType("text");
                message.setStatus("sent");
                messageViewModel.insertMessage(message);
                msgList.add(message);
            }
        });
    }

    private void createWs() {
        client = new OkHttpClient();
        Request request = new Request.Builder()
                .build();
        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                super.onClosing(webSocket, code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
            }
        });
        client.dispatcher().executorService().shutdown();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocket != null) {
            webSocket.close(1000, "Closing connection");
        }
    }
}
