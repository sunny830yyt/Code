package com.example.zhihucloneapp.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.api.ApiClient;
import com.example.zhihucloneapp.model.PageResult;
import com.example.zhihucloneapp.model.Question;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.ui.main.QuestionAdapter;
import com.example.zhihucloneapp.ui.question.QuestionDetailActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;

public class SearchActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private EditText etSearch;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;

    private QuestionAdapter adapter;
    private List<Question> questionList = new ArrayList<>();
    private int pageNum = 1;
    private int pageSize = 20;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        initViews();
        setupToolbar();
        setupRecyclerView();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.et_search);
        recyclerView = findViewById(R.id.recycler_view);
        progressBar = findViewById(R.id.progress_bar);

        // 设置搜索监听
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            performSearch();
            return true;
        });
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("搜索");
        }
    }

    private void setupRecyclerView() {
        adapter = new QuestionAdapter(this, questionList, question -> {
            Intent intent = new Intent(this, QuestionDetailActivity.class);
            intent.putExtra("questionId", question.getId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // 添加滚动监听来实现分页加载
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {
                        loadMoreResults();
                    }
                }
            }
        });
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show();
            return;
        }

        currentQuery = query;
        pageNum = 1;
        isLastPage = false;
        questionList.clear();
        adapter.notifyDataSetChanged();
        searchQuestions(true);
    }

    private void searchQuestions(boolean isRefresh) {
        if (currentQuery.isEmpty())
            return;

        isLoading = true;
        if (isRefresh) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getApiService().searchQuestions(currentQuery, pageNum, pageSize)
                .enqueue(new Callback<Response<PageResult<Question>>>() {
                    @Override
                    public void onResponse(Call<Response<PageResult<Question>>> call,
                            retrofit2.Response<Response<PageResult<Question>>> response) {
                        isLoading = false;
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            Response<PageResult<Question>> apiResponse = response.body();
                            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                                PageResult<Question> pageResult = apiResponse.getData();
                                questionList.addAll(pageResult.getList());
                                adapter.notifyDataSetChanged();

                                if (pageNum >= pageResult.getPages()) {
                                    isLastPage = true;
                                }
                            } else {
                                Toast.makeText(SearchActivity.this,
                                        "搜索失败: " + apiResponse.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(SearchActivity.this,
                                    "搜索失败，请稍后重试",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Response<PageResult<Question>>> call, Throwable t) {
                        isLoading = false;
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(SearchActivity.this,
                                "网络错误: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadMoreResults() {
        if (!isLoading && !isLastPage) {
            pageNum++;
            searchQuestions(false);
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