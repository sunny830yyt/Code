package com.example.zhihucloneapp.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.PageResult;
import com.example.zhihucloneapp.model.Question;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.model.User;
import com.example.zhihucloneapp.ui.question.QuestionAdapter;
import com.example.zhihucloneapp.ui.question.QuestionDetailActivity;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;

public class UserDetailActivity extends AppCompatActivity {
    private static final int PAGE_SIZE = 10;

    private long userId;
    private User user;

    private Toolbar toolbar;
    private ShapeableImageView ivAvatar;
    private TextView tvNickname;
    private TextView tvUsername;
    private TextView tvProfile;
    private TextView tvFollowersCount;
    private TextView tvFollowingCount;
    private TextView tvGender;
    private TextView tvBirthdate;
    private TextView tvLocation;
    private TextView tvEducationLevel;
    private TextView tvSchool;
    private TextView tvMajor;
    private TextView tvIndustry;
    private TextView tvCompany;
    private TextView tvPosition;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private QuestionAdapter questionAdapter;
    private List<Question> questionList = new ArrayList<>();
    private int currentPage = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        // 获取用户ID
        userId = getIntent().getLongExtra("user_id", -1);
        if (userId == -1) {
            ZhihuCloneApplication.showToast("用户不存在");
            finish();
            return;
        }

        // 初始化视图
        initViews();

        // 设置toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("用户详情");
        }

        // 设置问题列表
        setupRecyclerView();

        // 设置下拉刷新
        swipeRefreshLayout.setOnRefreshListener(() -> {
            currentPage = 1;
            loadUserInfo(true);
            loadQuestions(true);
        });

        // 加载用户信息和问题列表
        loadUserInfo(false);
        loadQuestions(false);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivAvatar = findViewById(R.id.iv_avatar);
        tvNickname = findViewById(R.id.tv_nickname);
        tvUsername = findViewById(R.id.tv_username);
        tvProfile = findViewById(R.id.tv_profile);
        tvFollowersCount = findViewById(R.id.tv_followers_count);
        tvFollowingCount = findViewById(R.id.tv_following_count);
        tvGender = findViewById(R.id.tv_gender);
        tvBirthdate = findViewById(R.id.tv_birthdate);
        tvLocation = findViewById(R.id.tv_location);
        tvEducationLevel = findViewById(R.id.tv_education_level);
        tvSchool = findViewById(R.id.tv_school);
        tvMajor = findViewById(R.id.tv_major);
        tvIndustry = findViewById(R.id.tv_industry);
        tvCompany = findViewById(R.id.tv_company);
        tvPosition = findViewById(R.id.tv_position);
        recyclerView = findViewById(R.id.recycler_view);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);

        // 添加头像点击事件
        ivAvatar.setOnClickListener(v -> {
            if (user != null && user.getPhoto() != null && !user.getPhoto().isEmpty()) {
                Intent intent = new Intent(this, com.example.zhihucloneapp.ui.image.ImageViewerActivity.class);
                intent.putExtra("image_url", user.getPhoto());
                startActivity(intent);
            } else {
                ZhihuCloneApplication.showToast("头像不存在");
            }
        });
    }

    private void setupRecyclerView() {
        questionAdapter = new QuestionAdapter(this, questionList);
        questionAdapter.setOnQuestionClickListener(question -> {
            Intent intent = new Intent(this, QuestionDetailActivity.class);
            intent.putExtra("question_id", question.getId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(questionAdapter);

        // 添加滚动监听，实现上拉加载更多
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(androidx.recyclerview.widget.RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0
                            && totalItemCount >= PAGE_SIZE) {
                        loadMoreQuestions();
                    }
                }
            }
        });
    }

    private void loadUserInfo(boolean isRefresh) {
        if (!isRefresh) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getApiService().getUserDetail(userId).enqueue(new Callback<Response<User>>() {
            @Override
            public void onResponse(Call<Response<User>> call, retrofit2.Response<Response<User>> response) {
                if (!isRefresh) {
                    progressBar.setVisibility(View.GONE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    Response<User> apiResponse = response.body();
                    if (apiResponse.getCode() == 200 && apiResponse.getData() != null) {
                        user = apiResponse.getData();
                        updateUserInfo();
                    } else {
                        ZhihuCloneApplication.showToast(apiResponse.getMessage());
                    }
                } else {
                    ZhihuCloneApplication.showToast("获取用户信息失败");
                }
            }

            @Override
            public void onFailure(Call<Response<User>> call, Throwable t) {
                if (!isRefresh) {
                    progressBar.setVisibility(View.GONE);
                }
                ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
            }
        });
    }

    private void loadQuestions(boolean isRefresh) {
        try {
            isLoading = true;

            if (!isRefresh) {
                progressBar.setVisibility(View.VISIBLE);
            }

            ApiClient.getApiService().getUserQuestions(userId, currentPage, PAGE_SIZE)
                    .enqueue(new Callback<Response<PageResult<Question>>>() {
                        @Override
                        public void onResponse(Call<Response<PageResult<Question>>> call,
                                retrofit2.Response<Response<PageResult<Question>>> response) {
                            try {
                                progressBar.setVisibility(View.GONE);
                                swipeRefreshLayout.setRefreshing(false);
                                isLoading = false;

                                if (response.isSuccessful() && response.body() != null) {
                                    Response<PageResult<Question>> apiResponse = response.body();
                                    if (apiResponse.getCode() == 200 && apiResponse.getData() != null) {
                                        PageResult<Question> pageResult = apiResponse.getData();
                                        if (pageResult.getList() != null) {
                                            if (isRefresh) {
                                                questionList.clear();
                                            }
                                            questionList.addAll(pageResult.getList());
                                            questionAdapter.notifyDataSetChanged();
                                            // 判断是否还有更多数据
                                            isLastPage = pageResult.getPageNum() >= pageResult.getPages();
                                            // 更新空视图
                                            updateEmptyView();
                                        }
                                    } else {
                                        ZhihuCloneApplication.showToast(apiResponse.getMessage());
                                    }
                                } else {
                                    ZhihuCloneApplication.showToast("获取问题列表失败");
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                ZhihuCloneApplication.showToast("处理问题列表数据失败");
                            }
                        }

                        @Override
                        public void onFailure(Call<Response<PageResult<Question>>> call, Throwable t) {
                            try {
                                progressBar.setVisibility(View.GONE);
                                swipeRefreshLayout.setRefreshing(false);
                                isLoading = false;
                                ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
            ZhihuCloneApplication.showToast("加载问题列表失败");
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);
            isLoading = false;
        }
    }

    private void loadMoreQuestions() {
        isLoading = true;
        currentPage++;

        // 显示底部加载进度
        questionAdapter.setLoadingMore(true);
        questionAdapter.notifyItemChanged(questionAdapter.getItemCount() - 1);

        loadQuestions(false);
    }

    private void updateUserInfo() {
        if (user != null) {
            // 基本信息
            tvNickname.setText(user.getNickname());
            tvUsername.setText(user.getUsername());
            tvProfile.setText(user.getProfile());
            tvFollowersCount.setText(String.valueOf(user.getFollowersCount() != null ? user.getFollowersCount() : 0));
            tvFollowingCount.setText(String.valueOf(user.getFollowingCount() != null ? user.getFollowingCount() : 0));

            // 性别
            if (user.getGender() != null) {
                tvGender.setText(user.getGender() == 1 ? "男" : user.getGender() == 2 ? "女" : "未知");
            } else {
                tvGender.setText("未设置");
            }

            // 生日
            if (user.getBirthdate() != null && !user.getBirthdate().isEmpty()) {
                try {
                    tvBirthdate.setText(dateFormat.format(inputFormat.parse(user.getBirthdate())));
                } catch (ParseException e) {
                    tvBirthdate.setText(user.getBirthdate());
                }
            } else {
                tvBirthdate.setText("未设置");
            }

            // 所在地
            StringBuilder location = new StringBuilder();
            if (user.getProvince() != null && !user.getProvince().isEmpty()) {
                location.append(user.getProvince());
            }
            if (user.getCity() != null && !user.getCity().isEmpty()) {
                if (location.length() > 0) {
                    location.append(" ");
                }
                location.append(user.getCity());
            }
            tvLocation.setText(location.length() > 0 ? location.toString() : "未设置");

            // 教育信息
            tvEducationLevel.setText(user.getEducationLevel() != null && !user.getEducationLevel().isEmpty()
                    ? user.getEducationLevel()
                    : "未设置");
            tvSchool.setText(user.getSchoolName() != null && !user.getSchoolName().isEmpty()
                    ? user.getSchoolName()
                    : "未设置");
            tvMajor.setText(user.getMajor() != null && !user.getMajor().isEmpty()
                    ? user.getMajor()
                    : "未设置");

            // 职业信息
            tvIndustry.setText(user.getIndustry() != null && !user.getIndustry().isEmpty()
                    ? user.getIndustry()
                    : "未设置");
            tvCompany.setText(user.getCompany() != null && !user.getCompany().isEmpty()
                    ? user.getCompany()
                    : "未设置");
            tvPosition.setText(user.getPosition() != null && !user.getPosition().isEmpty()
                    ? user.getPosition()
                    : "未设置");

            // 加载头像
            if (user.getPhoto() != null && !user.getPhoto().isEmpty()) {
                Glide.with(this)
                        .load(user.getPhoto())
                        .placeholder(R.drawable.default_avatar)
                        .error(R.drawable.default_avatar)
                        .circleCrop()
                        .into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.drawable.default_avatar);
            }
        }
    }

    private void updateEmptyView() {
        if (questionList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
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