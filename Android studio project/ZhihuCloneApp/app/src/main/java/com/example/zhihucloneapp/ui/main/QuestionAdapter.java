package com.example.zhihucloneapp.ui.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.model.Question;

import java.util.List;

public class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.QuestionViewHolder> {
    private Context context;
    private List<Question> questionList;
    private OnQuestionClickListener listener;

    // 问题点击监听器接口
    public interface OnQuestionClickListener {
        void onQuestionClick(Question question);
    }

    public QuestionAdapter(Context context, List<Question> questionList, OnQuestionClickListener listener) {
        this.context = context;
        this.questionList = questionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_question, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        Question question = questionList.get(position);

        // 设置问题标题
        holder.tvTitle.setText(question.getTitle());

        // 设置问题内容（如果有）
        if (question.getContent() != null && !question.getContent().isEmpty()) {
            holder.tvContent.setVisibility(View.VISIBLE);
            holder.tvContent.setText(question.getContent());
        } else {
            holder.tvContent.setVisibility(View.GONE);
        }

        // 设置作者和时间
        holder.tvAuthor.setText(question.getNickname());
        holder.tvTime.setText(question.getCreateTime());

        // 设置回答数量
        holder.tvAnswerCount.setText(String.format("%d个回答", question.getAnswerCount()));

        // 设置点击事件
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onQuestionClick(question);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return questionList.size();
    }

    // ViewHolder类
    public static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvContent;
        TextView tvAuthor;
        TextView tvTime;
        TextView tvAnswerCount;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvAuthor = itemView.findViewById(R.id.tv_author);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvAnswerCount = itemView.findViewById(R.id.tv_answer_count);
        }
    }
}