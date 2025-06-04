package com.example.zhihucloneapp.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.api.ApiService;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.model.User;
import com.example.zhihucloneapp.util.FileUtil;
import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;

/**
 * 用户个人资料页面
 */
public class ProfileActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private ShapeableImageView ivAvatar;
    private TextView tvUsername;
    private TextView tvNickname;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvProfile;
    private TextView tvLocation;
    private TextView tvEducation;
    private TextView tvOccupation;
    private TextView tvFollowInfo;
    private Button btnEditProfile;
    private Button btnLogout;
    private Button btnChangeAvatar;
    private ProgressBar progressBar;

    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initImagePicker();
        initViews();
        setupToolbar();
        loadUserInfo();
        setupClickListeners();
    }

    private void initImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            uploadAvatar(selectedImageUri);
                        }
                    }
                });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivAvatar = findViewById(R.id.iv_avatar);
        tvUsername = findViewById(R.id.tv_username);
        tvNickname = findViewById(R.id.tv_nickname);
        tvEmail = findViewById(R.id.tv_email);
        tvPhone = findViewById(R.id.tv_phone);
        tvProfile = findViewById(R.id.tv_profile);
        tvLocation = findViewById(R.id.tv_location);
        tvEducation = findViewById(R.id.tv_education);
        tvOccupation = findViewById(R.id.tv_occupation);
        tvFollowInfo = findViewById(R.id.tv_follow_info);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnLogout = findViewById(R.id.btn_logout);
        btnChangeAvatar = findViewById(R.id.btn_change_avatar);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("个人资料");
        }
    }

    private void loadUserInfo() {
        progressBar.setVisibility(View.VISIBLE);
        ApiClient.getApiService().getUserInfo().enqueue(new Callback<Response<User>>() {
            @Override
            public void onResponse(Call<Response<User>> call, retrofit2.Response<Response<User>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    currentUser = response.body().getData();
                    updateUI();
                } else {
                    Toast.makeText(ProfileActivity.this, "获取用户信息失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Response<User>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, "网络错误：" + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (currentUser != null) {
            // 加载头像
            if (currentUser.getPhoto() != null && !currentUser.getPhoto().isEmpty()) {
                Glide.with(this)
                        .load(currentUser.getPhoto())
                        .placeholder(R.drawable.default_avatar)
                        .error(R.drawable.default_avatar)
                        .into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.drawable.default_avatar);
            }

            tvUsername.setText(currentUser.getUsername());
            tvNickname.setText(currentUser.getNickname());
            tvEmail.setText(currentUser.getEmail());
            tvPhone.setText(currentUser.getPhone());
            tvProfile.setText(currentUser.getProfile());

            // 组合所在地信息
            StringBuilder location = new StringBuilder();
            if (currentUser.getCountry() != null && !currentUser.getCountry().isEmpty()) {
                location.append(currentUser.getCountry());
            }
            if (currentUser.getProvince() != null && !currentUser.getProvince().isEmpty()) {
                if (location.length() > 0)
                    location.append(" ");
                location.append(currentUser.getProvince());
            }
            if (currentUser.getCity() != null && !currentUser.getCity().isEmpty()) {
                if (location.length() > 0)
                    location.append(" ");
                location.append(currentUser.getCity());
            }
            tvLocation.setText(location.length() > 0 ? location.toString() : "未设置");

            // 组合教育经历信息
            StringBuilder education = new StringBuilder();
            if (currentUser.getEducationLevel() != null && !currentUser.getEducationLevel().isEmpty()) {
                education.append(currentUser.getEducationLevel());
            }
            if (currentUser.getSchoolName() != null && !currentUser.getSchoolName().isEmpty()) {
                if (education.length() > 0)
                    education.append(" ");
                education.append(currentUser.getSchoolName());
            }
            if (currentUser.getMajor() != null && !currentUser.getMajor().isEmpty()) {
                if (education.length() > 0)
                    education.append(" ");
                education.append(currentUser.getMajor());
            }
            tvEducation.setText(education.length() > 0 ? education.toString() : "未设置");

            // 组合职业信息
            StringBuilder occupation = new StringBuilder();
            if (currentUser.getIndustry() != null && !currentUser.getIndustry().isEmpty()) {
                occupation.append(currentUser.getIndustry());
            }
            if (currentUser.getPosition() != null && !currentUser.getPosition().isEmpty()) {
                if (occupation.length() > 0)
                    occupation.append(" ");
                occupation.append(currentUser.getPosition());
            }
            if (currentUser.getCompany() != null && !currentUser.getCompany().isEmpty()) {
                if (occupation.length() > 0)
                    occupation.append(" ");
                occupation.append(currentUser.getCompany());
            }
            tvOccupation.setText(occupation.length() > 0 ? occupation.toString() : "未设置");

            // 设置关注信息
            tvFollowInfo.setText(String.format("关注 %d | 粉丝 %d",
                    currentUser.getFollowingCount(),
                    currentUser.getFollowersCount()));
        }
    }

    private void setupClickListeners() {
        btnEditProfile.setOnClickListener(v -> {
            if (currentUser != null) {
                Intent intent = new Intent(this, EditProfileActivity.class);
                intent.putExtra("user", currentUser);
                startActivityForResult(intent, 1);
            }
        });

        btnLogout.setOnClickListener(v -> {
            // 清除用户信息并返回登录页面
            ZhihuCloneApplication.getInstance().clearUserInfo();
            finish();
        });

        btnChangeAvatar.setOnClickListener(v -> openImagePicker());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void uploadAvatar(Uri imageUri) {
        try {
            File imageFile = FileUtil.getFileFromUri(this, imageUri);
            if (imageFile == null) {
                Toast.makeText(this, "无法获取图片文件", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!FileUtil.isImageFile(imageFile)) {
                Toast.makeText(this, "请选择图片文件", Toast.LENGTH_SHORT).show();
                return;
            }

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", imageFile.getName(), requestFile);

            progressBar.setVisibility(View.VISIBLE);
            ApiClient.getApiService().uploadAvatar(filePart).enqueue(new Callback<Response<String>>() {
                @Override
                public void onResponse(Call<Response<String>> call, retrofit2.Response<Response<String>> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                        String avatarUrl = response.body().getData();
                        loadUserInfo(); // 重新加载用户信息以更新头像
                        Toast.makeText(ProfileActivity.this, "头像上传成功", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ProfileActivity.this, "头像上传失败", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Response<String>> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(ProfileActivity.this, "网络错误：" + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "处理图片失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            loadUserInfo(); // 重新加载用户信息
        }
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