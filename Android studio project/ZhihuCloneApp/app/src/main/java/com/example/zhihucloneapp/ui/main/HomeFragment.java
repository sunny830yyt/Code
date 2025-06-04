package com.example.zhihucloneapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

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
import com.example.zhihucloneapp.ui.question.QuestionDetailActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;

public class HomeFragment extends Fragment implements QuestionAdapter.OnQuestionClickListener {
    private RecyclerView recyclerView;
    private QuestionAdapter adapter;
    private List<Question> questionList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;

    private int pageNum = 1;
    private int pageSize = 20;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);

        setupRecyclerView();
        setupSwipeRefreshLayout();

        // 加载数据
        loadQuestions(true);

        return view;
    }

    private void setupRecyclerView() {
        adapter = new QuestionAdapter(getContext(), questionList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // 添加滚动监听来实现分页加载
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
                            && firstVisibleItemPosition >= 0) {
                        // 加载更多数据
                        pageNum++;
                        loadQuestions(false);
                    }
                }
            }
        });
    }

    private void setupSwipeRefreshLayout() {
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                // 重置页码，重新加载数据
                pageNum = 1;
                isLastPage = false;
                loadQuestions(true);
            }
        });
    }

    private void loadQuestions(final boolean isRefresh) {
        isLoading = true;

        if (isRefresh) {
            swipeRefreshLayout.setRefreshing(true);
        }

        ApiClient.getApiService().getLatestQuestions(pageNum, pageSize)
                .enqueue(new Callback<Response<PageResult<Question>>>() {
                    @Override
                    public void onResponse(Call<Response<PageResult<Question>>> call,
                            retrofit2.Response<Response<PageResult<Question>>> response) {
                        isLoading = false;

                        if (isRefresh) {
                            swipeRefreshLayout.setRefreshing(false);
                        }

                        if (response.isSuccessful() && response.body() != null) {
                            Response<PageResult<Question>> apiResponse = response.body();

                            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                                PageResult<Question> pageResult = apiResponse.getData();

                                if (pageResult.getList() != null) {
                                    if (isRefresh) {
                                        questionList.clear();
                                    }

                                    questionList.addAll(pageResult.getList());
                                    adapter.notifyDataSetChanged();

                                    // 判断是否是最后一页
                                    if (pageNum >= pageResult.getPages()) {
                                        isLastPage = true;
                                    }
                                }
                            } else {
                                Toast.makeText(getContext(), apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getContext(), R.string.network_error, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Response<PageResult<Question>>> call, Throwable t) {
                        isLoading = false;

                        if (isRefresh) {
                            swipeRefreshLayout.setRefreshing(false);
                        }

                        Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onQuestionClick(Question question) {
        // 跳转到问题详情界面
        Intent intent = new Intent(getContext(), QuestionDetailActivity.class);
        intent.putExtra("questionId", question.getId());
        startActivity(intent);
    }
}