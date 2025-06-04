package com.example.zhihucloneapp.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ZhihuCloneApplication;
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

/**
 * 我的问题列表Fragment
 */
public class MyQuestionsFragment extends Fragment implements QuestionAdapter.OnQuestionClickListener {
    private static final int PAGE_SIZE = 10;

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvEmptyView;

    private QuestionAdapter questionAdapter;
    private List<Question> questionList = new ArrayList<>();
    private int currentPage = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_questions, container, false);
        initViews(view);
        setupRecyclerView();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 设置下拉刷新
        swipeRefreshLayout.setOnRefreshListener(() -> {
            currentPage = 1;
            loadQuestions(true);
        });

        // 加载问题列表
        loadQuestions(false);
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyView = view.findViewById(R.id.tv_empty_view);
    }

    private void setupRecyclerView() {
        questionAdapter = new QuestionAdapter(getContext(), questionList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(questionAdapter);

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
                        loadMoreQuestions();
                    }
                }
            }
        });
    }

    private void loadQuestions(boolean isRefresh) {
        isLoading = true;

        if (!isRefresh) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getApiService().getMyQuestions(currentPage, PAGE_SIZE)
                .enqueue(new Callback<Response<PageResult<Question>>>() {
                    @Override
                    public void onResponse(Call<Response<PageResult<Question>>> call,
                            retrofit2.Response<Response<PageResult<Question>>> response) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        isLoading = false;

                        if (response.isSuccessful() && response.body() != null) {
                            Response<PageResult<Question>> apiResponse = response.body();
                            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                                PageResult<Question> pageResult = apiResponse.getData();

                                if (currentPage == 1) {
                                    questionList.clear();
                                }

                                questionList.addAll(pageResult.getList());
                                questionAdapter.notifyDataSetChanged();

                                if (questionList.isEmpty()) {
                                    tvEmptyView.setVisibility(View.VISIBLE);
                                } else {
                                    tvEmptyView.setVisibility(View.GONE);
                                }

                                // 检查是否为最后一页
                                isLastPage = pageResult.getPageNum() >= pageResult.getPages();
                            } else {
                                ZhihuCloneApplication.showToast("获取问题列表失败: " + apiResponse.getMessage());
                            }
                        } else {
                            ZhihuCloneApplication.showToast("获取问题列表失败，请稍后重试");
                        }
                    }

                    @Override
                    public void onFailure(Call<Response<PageResult<Question>>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        isLoading = false;
                        ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
                    }
                });
    }

    private void loadMoreQuestions() {
        isLoading = true;
        currentPage++;
        loadQuestions(false);
    }

    @Override
    public void onQuestionClick(Question question) {
        Intent intent = new Intent(getContext(), com.example.zhihucloneapp.ui.question.QuestionDetailActivity.class);
        intent.putExtra("questionId", question.getId());
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次返回页面都重新加载数据
        currentPage = 1;
        loadQuestions(true);
    }
}