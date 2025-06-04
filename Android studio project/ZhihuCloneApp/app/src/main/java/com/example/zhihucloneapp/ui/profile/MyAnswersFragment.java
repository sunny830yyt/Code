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
import com.example.zhihucloneapp.model.Answer;
import com.example.zhihucloneapp.model.PageResult;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.ui.answer.AnswerAdapter;
import com.example.zhihucloneapp.ui.question.QuestionDetailActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;

/**
 * 我的回答列表Fragment
 */
public class MyAnswersFragment extends Fragment {
    private static final int PAGE_SIZE = 10;

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvEmptyView;

    private ProfileAnswerAdapter answerAdapter;
    private List<Answer> answerList = new ArrayList<>();
    private int currentPage = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_answers, container, false);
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
            loadAnswers(true);
        });

        // 加载回答列表
        loadAnswers(false);
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyView = view.findViewById(R.id.tv_empty_view);
    }

    private void setupRecyclerView() {
        answerAdapter = new ProfileAnswerAdapter(getContext(), answerList, answer -> {
            // 点击回答时导航到问题详情页
            Intent intent = new Intent(getContext(), QuestionDetailActivity.class);
            intent.putExtra("question_id", answer.getQuestionId());
            startActivity(intent);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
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
        isLoading = true;

        if (!isRefresh) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getApiService().getMyAnswers(currentPage, PAGE_SIZE)
                .enqueue(new Callback<Response<PageResult<Answer>>>() {
                    @Override
                    public void onResponse(Call<Response<PageResult<Answer>>> call,
                            retrofit2.Response<Response<PageResult<Answer>>> response) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        isLoading = false;

                        if (response.isSuccessful() && response.body() != null) {
                            Response<PageResult<Answer>> apiResponse = response.body();
                            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                                PageResult<Answer> pageResult = apiResponse.getData();

                                if (currentPage == 1) {
                                    answerList.clear();
                                }

                                answerList.addAll(pageResult.getList());
                                answerAdapter.notifyDataSetChanged();

                                if (answerList.isEmpty()) {
                                    tvEmptyView.setVisibility(View.VISIBLE);
                                } else {
                                    tvEmptyView.setVisibility(View.GONE);
                                }

                                // 检查是否为最后一页
                                isLastPage = pageResult.getPageNum() >= pageResult.getPages();
                            } else {
                                ZhihuCloneApplication.showToast("获取回答列表失败: " + apiResponse.getMessage());
                            }
                        } else {
                            ZhihuCloneApplication.showToast("获取回答列表失败，请稍后重试");
                        }
                    }

                    @Override
                    public void onFailure(Call<Response<PageResult<Answer>>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        isLoading = false;
                        ZhihuCloneApplication.showToast("网络连接失败，请检查网络设置");
                    }
                });
    }

    private void loadMoreAnswers() {
        isLoading = true;
        currentPage++;
        loadAnswers(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次返回页面都重新加载数据
        currentPage = 1;
        loadAnswers(true);
    }
}