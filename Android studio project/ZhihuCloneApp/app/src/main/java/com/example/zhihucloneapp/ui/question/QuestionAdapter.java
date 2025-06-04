package com.example.zhihucloneapp.ui.question;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.model.Question;
import com.example.zhihucloneapp.ui.question.QuestionDetailActivity;
import com.example.zhihucloneapp.ui.user.UserDetailActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class QuestionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_QUESTION = 0;
    private static final int TYPE_LOADING = 1;

    private final Context context;
    private final List<Question> questions;
    private boolean isLoading = false;
    private OnQuestionClickListener onQuestionClickListener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    private final SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.getDefault());

    public interface OnQuestionClickListener {
        void onQuestionClick(Question question);
    }

    public QuestionAdapter(Context context, List<Question> questions) {
        this.context = context;
        this.questions = questions;
    }

    public void setOnQuestionClickListener(OnQuestionClickListener listener) {
        this.onQuestionClickListener = listener;
    }

    public void setLoadingMore(boolean loading) {
        if (this.isLoading != loading) {
            this.isLoading = loading;
            if (loading) {
                notifyItemInserted(questions.size());
            } else {
                notifyItemRemoved(questions.size());
            }
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_QUESTION) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_question, parent, false);
            return new QuestionViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
            return new LoadingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof QuestionViewHolder) {
            QuestionViewHolder questionHolder = (QuestionViewHolder) holder;
            Question question = questions.get(position);

            questionHolder.tvTitle.setText(question.getTitle());
            questionHolder.tvContent.setText(question.getContent());

            // 设置作者信息
            if (question.getNickname() != null) {
                questionHolder.tvAuthor.setText(question.getNickname());
                // 添加点击事件
                questionHolder.tvAuthor.setOnClickListener(v -> {
                    Intent intent = new Intent(context, UserDetailActivity.class);
                    intent.putExtra("user_id", question.getUserId());
                    context.startActivity(intent);
                });
            } else {
                questionHolder.tvAuthor.setText("匿名用户");
                questionHolder.tvAuthor.setOnClickListener(null);
            }

            try {
                questionHolder.tvTime.setText(dateFormat.format(inputFormat.parse(question.getCreateTime())));
            } catch (ParseException e) {
                questionHolder.tvTime.setText(question.getCreateTime());
            }
            questionHolder.tvAnswerCount.setText(String.format("%d 个回答", question.getAnswerCount()));

            // 设置问题点击事件
            holder.itemView.setOnClickListener(v -> {
                if (onQuestionClickListener != null) {
                    onQuestionClickListener.onQuestionClick(question);
                } else {
                    // 默认行为：跳转到问题详情页
                    Intent intent = new Intent(context, QuestionDetailActivity.class);
                    intent.putExtra("question_id", question.getId());
                    context.startActivity(intent);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return questions.size() + (isLoading ? 1 : 0);
    }

    @Override
    public int getItemViewType(int position) {
        return position < questions.size() ? TYPE_QUESTION : TYPE_LOADING;
    }

    public void addQuestions(List<Question> newQuestions) {
        int startPosition = questions.size();
        questions.addAll(newQuestions);
        notifyItemRangeInserted(startPosition, newQuestions.size());
    }

    static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvContent;
        TextView tvAuthor;
        TextView tvTime;
        TextView tvAnswerCount;

        QuestionViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvAuthor = itemView.findViewById(R.id.tv_author);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvAnswerCount = itemView.findViewById(R.id.tv_answer_count);
        }
    }

    static class LoadingViewHolder extends RecyclerView.ViewHolder {
        LoadingViewHolder(View itemView) {
            super(itemView);
        }
    }
}