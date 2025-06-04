package com.example.zhihucloneapp.ui.profile;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.model.User;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;

public class EditProfileActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private TextInputEditText etNickname;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etProfile;
    private TextInputEditText etCountry;
    private TextInputEditText etProvince;
    private TextInputEditText etCity;
    private TextInputEditText etEducationLevel;
    private TextInputEditText etSchoolName;
    private TextInputEditText etMajor;
    private TextInputEditText etIndustry;
    private TextInputEditText etPosition;
    private TextInputEditText etCompany;
    private Button btnSave;
    private ProgressBar progressBar;

    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // 获取用户信息
        currentUser = (User) getIntent().getSerializableExtra("user");
        if (currentUser == null) {
            ZhihuCloneApplication.showToast("用户信息无效");
            finish();
            return;
        }

        initViews();
        setupToolbar();
        loadUserInfo();
        setupClickListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etNickname = findViewById(R.id.et_nickname);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etProfile = findViewById(R.id.et_profile);
        etCountry = findViewById(R.id.et_country);
        etProvince = findViewById(R.id.et_province);
        etCity = findViewById(R.id.et_city);
        etEducationLevel = findViewById(R.id.et_education_level);
        etSchoolName = findViewById(R.id.et_school_name);
        etMajor = findViewById(R.id.et_major);
        etIndustry = findViewById(R.id.et_industry);
        etPosition = findViewById(R.id.et_position);
        etCompany = findViewById(R.id.et_company);
        btnSave = findViewById(R.id.btn_save);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("编辑个人资料");
        }
    }

    private void loadUserInfo() {
        if (currentUser != null) {
            etNickname.setText(currentUser.getNickname());
            etEmail.setText(currentUser.getEmail());
            etPhone.setText(currentUser.getPhone());
            etProfile.setText(currentUser.getProfile());
            etCountry.setText(currentUser.getCountry());
            etProvince.setText(currentUser.getProvince());
            etCity.setText(currentUser.getCity());
            etEducationLevel.setText(currentUser.getEducationLevel());
            etSchoolName.setText(currentUser.getSchoolName());
            etMajor.setText(currentUser.getMajor());
            etIndustry.setText(currentUser.getIndustry());
            etPosition.setText(currentUser.getPosition());
            etCompany.setText(currentUser.getCompany());
        }
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        // 获取输入的信息
        currentUser.setNickname(etNickname.getText().toString().trim());
        currentUser.setEmail(etEmail.getText().toString().trim());
        currentUser.setPhone(etPhone.getText().toString().trim());
        currentUser.setProfile(etProfile.getText().toString().trim());
        currentUser.setCountry(etCountry.getText().toString().trim());
        currentUser.setProvince(etProvince.getText().toString().trim());
        currentUser.setCity(etCity.getText().toString().trim());
        currentUser.setEducationLevel(etEducationLevel.getText().toString().trim());
        currentUser.setSchoolName(etSchoolName.getText().toString().trim());
        currentUser.setMajor(etMajor.getText().toString().trim());
        currentUser.setIndustry(etIndustry.getText().toString().trim());
        currentUser.setPosition(etPosition.getText().toString().trim());
        currentUser.setCompany(etCompany.getText().toString().trim());

        // 显示进度条
        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        // 调用API更新用户信息
        ApiClient.getApiService().updateUserProfile(currentUser)
                .enqueue(new Callback<Response<User>>() {
                    @Override
                    public void onResponse(Call<Response<User>> call,
                            retrofit2.Response<Response<User>> response) {
                        progressBar.setVisibility(View.GONE);
                        btnSave.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {
                            Response<User> apiResponse = response.body();
                            if (apiResponse.isSuccess()) {
                                ZhihuCloneApplication.showToast("保存成功");
                                setResult(RESULT_OK);
                                finish();
                            } else {
                                ZhihuCloneApplication.showToast("保存失败: " + apiResponse.getMessage());
                            }
                        } else {
                            ZhihuCloneApplication.showToast("保存失败，请稍后重试");
                        }
                    }

                    @Override
                    public void onFailure(Call<Response<User>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        btnSave.setEnabled(true);
                        ZhihuCloneApplication.showToast("网络错误: " + t.getMessage());
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}