package com.example.zhihucloneapp.ui.question;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.Answer;
import com.example.zhihucloneapp.model.PageResult;
import com.example.zhihucloneapp.model.Question;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.model.QuestionAnswersResponse;
import com.example.zhihucloneapp.ui.answer.AnswerAdapter;
import com.example.zhihucloneapp.ui.answer.AnswerDetailActivity;
import com.example.zhihucloneapp.ui.answer.CreateAnswerActivity;
import com.example.zhihucloneapp.ui.user.UserDetailActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;

public class QuestionDetailActivity extends AppCompatActivity {
    private static final int PAGE_SIZE = 10;

    private long questionId;
    private Question question;

    private Toolbar toolbar;
    private TextView tvTitle;
    private TextView tvContent;
    private TextView tvAuthor;
    private TextView tvTime;
    private Button btnAnswer;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;

    private AnswerAdapter answerAdapter;
    private List<Answer> answerList = new ArrayList<>();
    private int currentPage = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_detail);

        // 获取问题ID
        questionId = getIntent().getLongExtra("questionId", -1);
        if (questionId == -1) {
            ZhihuCloneApplication.showToast("问题不存在");
            finish();
            return;
        }

        // 初始化视图
        initViews();

        // 设置toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("问题详情");
        }

        // 设置答案列表
        setupRecyclerView();

        // 设置下拉刷新
        swipeRefreshLayout.setOnRefreshListener(() -> {
            currentPage = 1;
            loadAnswers(true);
        });

        // 设置写回答按钮
        btnAnswer.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateAnswerActivity.class);
            intent.putExtra("question_id", questionId);
            intent.putExtra("question_title", question != null ? question.getTitle() : "");
            startActivity(intent);
        });

        // 加载问题详情和回答列表
        loadAnswers(false);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTitle = findViewById(R.id.tv_title);
        tvContent = findViewById(R.id.tv_content);
        tvAuthor = findViewById(R.id.tv_author);
        tvTime = findViewById(R.id.tv_time);
        btnAnswer = findViewById(R.id.btn_answer);
        recyclerView = findViewById(R.id.recycler_view);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        answerAdapter = new AnswerAdapter(this);
        // 设置回答点击监听器
        answerAdapter.setOnAnswerClickListener(answer -> {
            try {
                if (answer != null) {
                    Intent intent = new Intent(this, AnswerDetailActivity.class);
                    intent.putExtra("answer_id", answer.getId());
                    intent.putExtra("question_id", questionId);
                    startActivity(intent);
                } else {
                    ZhihuCloneApplication.showToast("回答数据无效");
                }
            } catch (Exception e) {
                e.printStackTrace();
                ZhihuCloneApplication.showToast("打开回答详情失败");
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(answerAdapter);

        // 添加滚动监听，实现上拉加载更多
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0
                            && totalItemCount >= PAGE_SIZE) {
                        loadMoreAnswers();
                    }
                }
            }
        });
    }

    private void loadAnswers(boolean isRefresh) {
        try {
            isLoading = true;

            if (!isRefresh) {
                progressBar.setVisibility(View.VISIBLE);
            }

            ApiClient.getApiService().getQuestionAnswers(questionId, currentPage, PAGE_SIZE)
                    .enqueue(new Callback<Response<QuestionAnswersResponse>>() {
                        @Override
                        public void onResponse(Call<Response<QuestionAnswersResponse>> call,
                                retrofit2.Response<Response<QuestionAnswersResponse>> response) {
                            try {
                                progressBar.setVisibility(View.GONE);
                                swipeRefreshLayout.setRefreshing(false);
                                isLoading = false;

                                if (response.isSuccessful() && response.body() != null) {
                                    Response<QuestionAnswersResponse> apiResponse = response.body();
                                    if (apiResponse.getCode() == 200 && apiResponse.getData() != null) {
                                        // 1. 更新问题信息
                                        Question question = apiResponse.getData().getQuestion();
                                        if (question != null) {
                                            QuestionDetailActivity.this.question = question;
                                            updateQuestionUI();
                                        }
                                        // 2. 更新回答列表
                                        PageResult<Answer> pageResult = apiResponse.getData().getList();
                                        if (pageResult != null && pageResult.getList() != null) {
                                            if (isRefresh) {
                                                // 刷新时，设置全新数据
                                                answerAdapter.setData(pageResult.getList());
                                            } else {
                                                // 加载更多时，追加数据
                                                answerAdapter.addAnswers(pageResult.getList());
                                            }

                                            android.util.Log.d("AnswerDebug",
                                                    "answerList size after update: " + answerList.size());
                                            // 判断是否还有更多数据
                                            isLastPage = pageResult.getPageNum() >= pageResult.getPages();
                                        }
                                    } else {
                                        ZhihuCloneApplication.showToast(apiResponse.getMessage());
                                    }
                                } else {
                                    ZhihuCloneApplication.showToast("获取回答列表失败");
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                ZhihuCloneApplication.showToast("处理回答列表数据失败");
                            }
                        }

                        @Override
                        public void onFailure(Call<Response<QuestionAnswersResponse>> call, Throwable t) {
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
            ZhihuCloneApplication.showToast("加载回答列表失败");
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);
            isLoading = false;
        }
    }

    private void loadMoreAnswers() {
        isLoading = true;
        currentPage++;

        // 显示底部加载进度
        answerAdapter.setLoadingMore(true);
        answerAdapter.notifyItemChanged(answerAdapter.getItemCount() - 1);

        loadAnswers(false);
    }

    private void updateQuestionUI() {
        if (question != null) {
            tvTitle.setText(question.getTitle());
            tvContent.setText(question.getContent());

            if (question.getNickname() != null) {
                tvAuthor.setText(question.getNickname());
                tvAuthor.setOnClickListener(v -> {
                    Intent intent = new Intent(this, UserDetailActivity.class);
                    intent.putExtra("user_id", question.getUserId());
                    startActivity(intent);
                });
            } else {
                tvAuthor.setText("匿名用户");
                tvAuthor.setOnClickListener(null);
            }

            if (question.getCreateTime() != null) {
                try {
                    String timeStr = question.getCreateTime().replace("T", " ");
                    java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    java.util.Date date = inputFormat.parse(timeStr);
                    java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
                    tvTime.setText(outputFormat.format(date));
                } catch (Exception e) {
                    tvTime.setText("");
                }
            } else {
                tvTime.setText("");
            }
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

    @Override
    protected void onResume() {
        super.onResume();
        // 返回页面时刷新回答列表
        currentPage = 1;
        isLastPage = false;
        loadAnswers(true);
    }
}