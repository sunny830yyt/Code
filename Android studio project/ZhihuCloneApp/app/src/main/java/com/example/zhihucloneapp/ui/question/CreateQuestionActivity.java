package com.example.zhihucloneapp.ui.question;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.Question;
import com.example.zhihucloneapp.model.Response;

import retrofit2.Call;
import retrofit2.Callback;

/**
 * 创建问题的界面
 */
public class CreateQuestionActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private EditText etTitle;
    private EditText etContent;
    private Button btnSubmit;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_question);

        // 初始化视图
        initViews();

        // 设置标题栏
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.create_question);
        }

        // 提交按钮点击事件
        btnSubmit.setOnClickListener(v -> {
            if (validateInput()) {
                submitQuestion();
            }
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        btnSubmit = findViewById(R.id.btn_submit);
        progressBar = findViewById(R.id.progress_bar);
    }

    private boolean validateInput() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        // 验证标题
        if (title.isEmpty()) {
            etTitle.setError("问题标题不能为空");
            etTitle.requestFocus();
            return false;
        }

        if (title.length() < 5) {
            etTitle.setError("问题标题不能少于5个字符");
            etTitle.requestFocus();
            return false;
        }

        // 验证内容
        if (content.isEmpty()) {
            etContent.setError("问题描述不能为空");
            etContent.requestFocus();
            return false;
        }

        return true;
    }

    private void submitQuestion() {
        // 显示进度条
        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        String title = etTitle.getText().toString().trim();
        String description = etContent.getText().toString().trim();

        // 创建问题对象
        Question question = new Question();
        question.setTitle(title);
        question.setDescription(description);

        // 调用API提交问题
        ApiClient.getApiService().createQuestion(question).enqueue(new Callback<Response<Question>>() {
            @Override
            public void onResponse(Call<Response<Question>> call, retrofit2.Response<Response<Question>> response) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Response<Question> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        // 发布成功，返回上一页
                        ZhihuCloneApplication.showToast("问题发布成功");
                        finish();
                    } else {
                        // 发布失败，显示错误信息
                        ZhihuCloneApplication.showToast("问题发布失败: " + apiResponse.getMessage());
                    }
                } else {
                    // HTTP请求失败
                    ZhihuCloneApplication.showToast("问题发布失败，请稍后重试");
                }
            }

            @Override
            public void onFailure(Call<Response<Question>> call, Throwable t) {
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