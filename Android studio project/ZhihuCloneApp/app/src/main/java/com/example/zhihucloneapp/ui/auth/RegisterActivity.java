package com.example.zhihucloneapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.LoginRequest;
import com.example.zhihucloneapp.model.LoginResponse;
import com.example.zhihucloneapp.model.RegisterRequest;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.model.User;
import com.example.zhihucloneapp.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;

public class RegisterActivity extends AppCompatActivity {
    private EditText etUsername;
    private EditText etNickname;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvLoginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // 初始化视图
        initViews();

        // 设置登录链接点击事件
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        // 设置注册按钮点击事件
        btnRegister.setOnClickListener(v -> {
            if (validateInput()) {
                registerUser();
            }
        });
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etNickname = findViewById(R.id.et_nickname);
        etPhone = findViewById(R.id.et_phone);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        progressBar = findViewById(R.id.progress_bar);
        tvLoginLink = findViewById(R.id.tv_login);
    }

    private boolean validateInput() {
        String username = etUsername.getText().toString().trim();
        String nickname = etNickname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // 验证用户名
        if (username.isEmpty()) {
            etUsername.setError("用户名不能为空");
            etUsername.requestFocus();
            return false;
        }

        // 验证昵称
        if (nickname.isEmpty()) {
            etNickname.setError("昵称不能为空");
            etNickname.requestFocus();
            return false;
        }

        // 验证手机号
        if (phone.isEmpty()) {
            etPhone.setError("手机号不能为空");
            etPhone.requestFocus();
            return false;
        }

        if (!phone.matches("^1[3-9]\\d{9}$")) {
            etPhone.setError("手机号格式不正确");
            etPhone.requestFocus();
            return false;
        }

        // 验证邮箱
        if (email.isEmpty()) {
            etEmail.setError("邮箱不能为空");
            etEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("请输入有效的邮箱地址");
            etEmail.requestFocus();
            return false;
        }

        // 验证密码
        if (password.isEmpty()) {
            etPassword.setError("密码不能为空");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("密码长度不能小于6位");
            etPassword.requestFocus();
            return false;
        }

        // 验证确认密码
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("两次密码输入不一致");
            etConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void registerUser() {
        // 显示进度条
        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        String username = etUsername.getText().toString().trim();
        String nickname = etNickname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // 创建注册请求对象
        RegisterRequest request = new RegisterRequest(username, password, confirmPassword, email, nickname, phone);

        // 调用API进行注册
        ApiClient.getApiService().register(request).enqueue(new Callback<Response<User>>() {
            @Override
            public void onResponse(Call<Response<User>> call, retrofit2.Response<Response<User>> response) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Response<User> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        // 注册成功，自动登录
                        ZhihuCloneApplication.showToast("注册成功，正在自动登录...");
                        autoLogin(username, password);
                    } else {
                        // 注册失败，显示错误信息
                        ZhihuCloneApplication.showToast("注册失败: " + apiResponse.getMessage());
                    }
                } else {
                    // HTTP请求失败
                    ZhihuCloneApplication.showToast("注册失败，请稍后重试");
                }
            }

            @Override
            public void onFailure(Call<Response<User>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
            }
        });
    }

    // 自动登录方法
    private void autoLogin(String username, String password) {
        LoginRequest loginRequest = new LoginRequest(username, password);
        ApiClient.getApiService().login(loginRequest).enqueue(new Callback<Response<LoginResponse>>() {
            @Override
            public void onResponse(Call<Response<LoginResponse>> call,
                    retrofit2.Response<Response<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String token = response.body().getData().getToken();
                    long userId = response.body().getData().getUserId();
                    TokenManager.saveToken(token, userId);
                    ZhihuCloneApplication.showToast("登录成功");
                    startActivity(
                            new Intent(RegisterActivity.this, com.example.zhihucloneapp.ui.main.MainActivity.class));
                    finish();
                } else {
                    ZhihuCloneApplication.showToast("自动登录失败，请手动登录");
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                }
            }

            @Override
            public void onFailure(Call<Response<LoginResponse>> call, Throwable t) {
                ZhihuCloneApplication.showToast("自动登录失败，请手动登录");
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            }
        });
    }
}