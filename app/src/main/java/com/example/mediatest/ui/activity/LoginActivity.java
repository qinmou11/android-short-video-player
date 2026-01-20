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
    /**
     * 登录方法，使用用户名和密码进行登录。
     * 由于之前设计了两种，一种是验证码，一种是密码
     * 验证码想用腾讯云的短信服务，密码则用后端适应，当时没有设计好字段，所以说可能看起来比较乱
     */
    private void login() {
        // 模拟登录过程
        LoginRequest loginRequest = new LoginRequest(password, loginType, phoneNum);
        
        // 模拟登录成功
        String token = "mock_token_" + System.currentTimeMillis();
        Long userId = 1L;
        
        // 保存用户数据
        saveUserData(token, userId);
        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
        finish();
        overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom);
    }
    /**
     * 将用户数据（token 和 userId）保存到 SharedPreferences
     *
     * @param token 用户的登录 token
     * @param userId 用户的 ID
     */
    private void saveUserData(String token, Long userId) {
        SharedPreferences.Editor editor = getSharedPreferences("MyPrefs", MODE_PRIVATE).edit();
        editor.apply();
    }
    /**
     * 生成一个 6 位的验证码
     *
     * @return 生成的验证码
     */
    private String generateVerificationCode() {
        Random random = new Random();
        code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
    @Override
    protected void onPause() {
        Log.d("VV1","1");
        super.onPause();
    }
    @Override
    protected void onStop() {
        Log.d("VV2","2");
        super.onStop();
    }
    @Override
    protected void onDestroy() {
        Log.d("VV3","3");
        super.onDestroy();
    }
}
