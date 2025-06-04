package com.example.zhihucloneapp.ui.answer;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.Answer;
import com.example.zhihucloneapp.model.Response;

import retrofit2.Call;
import retrofit2.Callback;

public class CreateAnswerActivity extends AppCompatActivity {
    private long questionId;
    private String questionTitle;

    private Toolbar toolbar;
    private TextView tvQuestionTitle;
    private EditText etContent;
    private Button btnSubmit;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_answer);

        // 获取问题ID和标题
        questionId = getIntent().getLongExtra("question_id", -1);
        questionTitle = getIntent().getStringExtra("question_title");

        if (questionId == -1) {
            ZhihuCloneApplication.showToast("问题不存在");
            finish();
            return;
        }

        // 初始化视图
        initViews();

        // 设置标题栏
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("写回答");
        }

        // 显示问题标题
        tvQuestionTitle.setText(questionTitle);

        // 提交按钮点击事件
        btnSubmit.setOnClickListener(v -> {
            if (validateInput()) {
                submitAnswer();
            }
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvQuestionTitle = findViewById(R.id.tv_question_title);
        etContent = findViewById(R.id.et_content);
        btnSubmit = findViewById(R.id.btn_submit);
        progressBar = findViewById(R.id.progress_bar);
    }

    private boolean validateInput() {
        String content = etContent.getText().toString().trim();

        if (content.isEmpty()) {
            etContent.setError("回答内容不能为空");
            etContent.requestFocus();
            return false;
        }

        return true;
    }

    private void submitAnswer() {
        // 显示进度条
        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        String content = etContent.getText().toString().trim();

        // 创建回答对象
        Answer answer = new Answer();
        answer.setQuestionId(questionId);
        answer.setContent(content);

        // 调用API提交回答
        ApiClient.getApiService().createAnswer(answer).enqueue(new Callback<Response<Answer>>() {
            @Override
            public void onResponse(Call<Response<Answer>> call, retrofit2.Response<Response<Answer>> response) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Response<Answer> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        // 发布成功，返回上一页
                        ZhihuCloneApplication.showToast("回答发布成功");
                        finish();
                    } else {
                        // 发布失败，显示错误信息
                        ZhihuCloneApplication.showToast("回答发布失败: " + apiResponse.getMessage());
                    }
                } else {
                    // HTTP请求失败
                    ZhihuCloneApplication.showToast("回答发布失败，请稍后重试");
                }
            }

            @Override
            public void onFailure(Call<Response<Answer>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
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