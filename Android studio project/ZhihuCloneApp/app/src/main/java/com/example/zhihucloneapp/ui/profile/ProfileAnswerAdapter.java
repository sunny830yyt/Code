package com.example.zhihucloneapp.ui.profile;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.model.Answer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 个人中心回答列表适配器
 */
public class ProfileAnswerAdapter extends RecyclerView.Adapter<ProfileAnswerAdapter.AnswerViewHolder> {
    private final Context context;
    private final List<Answer> answerList;
    private final OnAnswerClickListener listener;
    private final SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.getDefault());
    private final SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    public interface OnAnswerClickListener {
        void onAnswerClick(Answer answer);
    }

    public ProfileAnswerAdapter(Context context, List<Answer> answerList, OnAnswerClickListener listener) {
        this.context = context;
        this.answerList = answerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AnswerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_profile_answer, parent, false);
        return new AnswerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnswerViewHolder holder, int position) {
        Answer answer = answerList.get(position);

        if (answer.getQuestionTitle() != null) {
            holder.tvQuestionTitle.setText(answer.getQuestionTitle());
        } else {
            holder.tvQuestionTitle.setText("未知问题");
        }

        holder.tvContent.setText(answer.getContent());

        if (answer.getCreateTime() != null) {
            try {
                Date date = inputFormat.parse(answer.getCreateTime());
                if (date != null) {
                    holder.tvTime.setText(outputFormat.format(date));
                } else {
                    holder.tvTime.setText("");
                }
            } catch (ParseException e) {
                holder.tvTime.setText("");
            }
        } else {
            holder.tvTime.setText("");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAnswerClick(answer);
            }
        });
    }

    @Override
    public int getItemCount() {
        return answerList.size();
    }

    static class AnswerViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionTitle;
        TextView tvContent;
        TextView tvTime;

        AnswerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestionTitle = itemView.findViewById(R.id.tv_question_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvTime = itemView.findViewById(R.id.tv_time);
        }
    }
}