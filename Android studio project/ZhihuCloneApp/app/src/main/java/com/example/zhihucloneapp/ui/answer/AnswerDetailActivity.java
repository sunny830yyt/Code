package com.example.zhihucloneapp.ui.answer;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.Answer;
import com.example.zhihucloneapp.model.Response;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;

/**
 * 回答详情页面，显示完整的回答内容
 */
public class AnswerDetailActivity extends AppCompatActivity {
    private long answerId;

    private Toolbar toolbar;
    private TextView tvQuestionTitle;
    private TextView tvContent;
    private TextView tvAuthor;
    private TextView tvTime;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_answer_detail);

        // 获取回答ID
        answerId = getIntent().getLongExtra("answer_id", -1);
        if (answerId == -1) {
            ZhihuCloneApplication.showToast("回答不存在");
            finish();
            return;
        }

        // 初始化视图
        initViews();

        // 设置toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("回答详情");
        }

        // 加载回答详情
        loadAnswerDetail();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvQuestionTitle = findViewById(R.id.tv_question_title);
        tvContent = findViewById(R.id.tv_content);
        tvAuthor = findViewById(R.id.tv_author);
        tvTime = findViewById(R.id.tv_time);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void loadAnswerDetail() {
        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService().getAnswerDetail(answerId).enqueue(new Callback<Response<Answer>>() {
            @Override
            public void onResponse(Call<Response<Answer>> call, retrofit2.Response<Response<Answer>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Response<Answer> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        updateUI(apiResponse.getData());
                    } else {
                        ZhihuCloneApplication.showToast("获取回答详情失败: " + apiResponse.getMessage());
                    }
                } else {
                    ZhihuCloneApplication.showToast("获取回答详情失败，请稍后重试");
                }
            }

            @Override
            public void onFailure(Call<Response<Answer>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
            }
        });
    }

    private void updateUI(Answer answer) {
        if (answer.getQuestionTitle() != null) {
            tvQuestionTitle.setText(answer.getQuestionTitle());
        } else {
            tvQuestionTitle.setText("未知问题");
        }

        tvContent.setText(answer.getContent());

        if (answer.getNickname() != null) {
            tvAuthor.setText(answer.getNickname());
        } else {
            tvAuthor.setText("匿名用户");
        }

        if (answer.getCreateTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            tvTime.setText(sdf.format(new Date(answer.getCreateTime())));
        } else {
            tvTime.setText("");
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