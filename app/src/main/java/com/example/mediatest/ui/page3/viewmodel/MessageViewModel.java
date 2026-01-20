package com.example.mediatest.ui.page3.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.mediatest.ui.model.Message;
import java.util.ArrayList;
import java.util.List;

public class MessageViewModel extends AndroidViewModel {

    public MessageViewModel(Application application) {
        super(application);
    }

    public LiveData<List<Message>> getMessagesByUserId(int userId) {
        MutableLiveData<List<Message>> liveData = new MutableLiveData<>();
        List<Message> messages = new ArrayList<>();
        liveData.setValue(messages);
        return liveData;
    }

    public void insertMessage(Message message) {
    }
}
