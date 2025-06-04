package com.example.zhihucloneapp.ui.answer;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.model.Answer;
import com.example.zhihucloneapp.ui.user.UserDetailActivity;
import com.example.zhihucloneapp.ui.image.ImageViewerActivity;

import java.util.List;
import java.util.ArrayList;

/**
 * 回答列表适配器
 */
public class AnswerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_LOADING = 1;

    private final Context context;
    private final List<Answer> answerList;
    private boolean isLoadingMore = false;
    private OnAnswerClickListener answerClickListener;

    public interface OnAnswerClickListener {
        void onAnswerClick(Answer answer);
    }

    public AnswerAdapter(Context context) {
        this.context = context;
        this.answerList = new ArrayList<>();
    }

    public AnswerAdapter(Context context, OnAnswerClickListener listener) {
        this.context = context;
        this.answerList = new ArrayList<>();
        this.answerClickListener = listener;
    }

    public void setOnAnswerClickListener(OnAnswerClickListener listener) {
        this.answerClickListener = listener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_answer, parent, false);
            return new AnswerViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
            return new LoadingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof AnswerViewHolder) {
            bindAnswerViewHolder((AnswerViewHolder) holder, position);
        } else if (holder instanceof LoadingViewHolder) {
            bindLoadingViewHolder((LoadingViewHolder) holder);
        }
    }

    private void bindAnswerViewHolder(AnswerViewHolder holder, int position) {
        Answer answer = answerList.get(position);
        android.util.Log.d("AnswerDebug", "bind position: " + position + ", content: " + answer.getContent());
        holder.tvContent.setText(answer.getContent());

        // 设置作者信息
        if (answer.getNickname() != null) {
            holder.tvNickname.setText(answer.getNickname());
            // 添加点击事件
            holder.tvNickname.setOnClickListener(v -> {
                Intent intent = new Intent(context, UserDetailActivity.class);
                intent.putExtra("user_id", answer.getUserId());
                context.startActivity(intent);
            });
        } else {
            holder.tvNickname.setText("匿名用户");
            holder.tvNickname.setOnClickListener(null);
        }

        holder.tvLikeCount.setText(String.valueOf(answer.getLikeCount()));
        holder.tvCollectCount.setText(String.valueOf(answer.getCollectCount()));
        holder.tvCommentCount.setText(String.valueOf(answer.getCommentCount()));

        // 添加点赞点击事件
        holder.tvLikeCount.setOnClickListener(v -> {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
            builder.setTitle("功能开发中")
                    .setMessage("点赞功能正在开发中，敬请期待！")
                    .setPositiveButton("确定", null)
                    .show();
        });

        // 添加收藏点击事件
        holder.tvCollectCount.setOnClickListener(v -> {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
            builder.setTitle("功能开发中")
                    .setMessage("收藏功能正在开发中，敬请期待！")
                    .setPositiveButton("确定", null)
                    .show();
        });

        // 添加评论点击事件
        holder.tvCommentCount.setOnClickListener(v -> {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
            builder.setTitle("功能开发中")
                    .setMessage("评论功能正在开发中，敬请期待！")
                    .setPositiveButton("确定", null)
                    .show();
        });

        // 加载头像
        if (answer.getPhoto() != null && !answer.getPhoto().isEmpty()) {
            Glide.with(context)
                    .load(answer.getPhoto())
                    .placeholder(R.drawable.default_avatar)
                    .error(R.drawable.default_avatar)
                    .circleCrop()
                    .into(holder.ivPhoto);
            // 添加头像点击事件
            holder.ivPhoto.setOnClickListener(v -> {
                // 启动图片预览 Activity
                Intent intent = new Intent(context, ImageViewerActivity.class);
                intent.putExtra("image_url", answer.getPhoto());
                context.startActivity(intent);
            });
        } else {
            holder.ivPhoto.setImageResource(R.drawable.default_avatar);
            holder.ivPhoto.setOnClickListener(null);
        }

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            try {
                if (answerClickListener != null && answer != null) {
                    answerClickListener.onAnswerClick(answer);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void bindLoadingViewHolder(LoadingViewHolder holder) {
        holder.progressBar.setVisibility(isLoadingMore ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return answerList.size() + (isLoadingMore ? 1 : 0);
    }

    @Override
    public int getItemViewType(int position) {
        return (position == answerList.size() && isLoadingMore) ? VIEW_TYPE_LOADING : VIEW_TYPE_ITEM;
    }

    public void setLoadingMore(boolean isLoadingMore) {
        this.isLoadingMore = isLoadingMore;
    }

    public void setData(List<Answer> answers) {
        answerList.clear();
        if (answers != null) {
            answerList.addAll(answers);
        }
        notifyDataSetChanged();
    }

    /**
     * 追加回答数据
     *
     * @param newAnswers 新的回答列表
     */
    public void addAnswers(List<Answer> newAnswers) {
        if (newAnswers != null && !newAnswers.isEmpty()) {
            int startPosition = answerList.size();
            answerList.addAll(newAnswers);
            notifyItemRangeInserted(startPosition, newAnswers.size());
        }
    }

    /**
     * 回答视图持有者
     */
    static class AnswerViewHolder extends RecyclerView.ViewHolder {
        TextView tvContent;
        TextView tvNickname;
        TextView tvLikeCount;
        TextView tvCollectCount;
        TextView tvCommentCount;
        ImageView ivPhoto;

        AnswerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvNickname = itemView.findViewById(R.id.tv_nickname);
            tvLikeCount = itemView.findViewById(R.id.tv_like_count);
            tvCollectCount = itemView.findViewById(R.id.tv_collect_count);
            tvCommentCount = itemView.findViewById(R.id.tv_comment_count);
            ivPhoto = itemView.findViewById(R.id.iv_photo);
        }
    }

    /**
     * 加载更多视图持有者
     */
    static class LoadingViewHolder extends RecyclerView.ViewHolder {
        ProgressBar progressBar;

        LoadingViewHolder(@NonNull View itemView) {
            super(itemView);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }
    }
}