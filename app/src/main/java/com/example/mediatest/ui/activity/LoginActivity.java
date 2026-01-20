package com.example.mediatest.ui.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mediatest.R;
import com.example.mediatest.ui.model.LoginRequest;
import com.example.mediatest.ui.model.LoginResponse;
import java.util.Random;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etInputPhoneNum;
    private EditText etInputPassword;
    private CheckBox agreementCheckbox;
    private String password;
    private String loginType;
    private String phoneNum;
    private int code;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        etInputPhoneNum = findViewById(R.id.et_input_phoneNum);
        etInputPassword = findViewById(R.id.et_input_password);
        agreementCheckbox = findViewById(R.id.agreement_checkbox);
        String agreement = "我已阅读并同意《用户服务协议》和《隐私政策》";
        SpannableString spannableString = new SpannableString(agreement);
        agreementCheckbox.setText(spannableString);
        agreementCheckbox.setMovementMethod(LinkMovementMethod.getInstance());
        Button loginButton = findViewById(R.id.login_button);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (agreementCheckbox.isChecked()) {
                    SharedPreferences.Editor editor = getSharedPreferences("MyPrefs", MODE_PRIVATE).edit();
                    editor.putBoolean("isLoggedIn", true);
                    editor.apply();
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "登录/注册前请先阅读并同意协议", Toast.LENGTH_SHORT).show();
                }
            }
        });
        ImageView topImage = findViewById(R.id.top_image);
        topImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });
        TextView sendCodeTextView = findViewById(R.id.tv_action_yzCode);
        sendCodeTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String verificationCode = generateVerificationCode();
                Toast.makeText(LoginActivity.this, verificationCode, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void login() {
        LoginRequest loginRequest = new LoginRequest(password, loginType, phoneNum);
        String token = "mock_token_" + System.currentTimeMillis();
        Long userId = 1L;
        saveUserData(token, userId);
        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
        finish();
        overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom);
    }

    private void saveUserData(String token, Long userId) {
        SharedPreferences.Editor editor = getSharedPreferences("MyPrefs", MODE_PRIVATE).edit();
        editor.apply();
    }

    private String generateVerificationCode() {
        Random random = new Random();
        code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
