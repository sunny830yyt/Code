package com.example.zhihucloneapp.ui.profile;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * 个人中心页面的ViewPager适配器
 */
public class ProfilePagerAdapter extends FragmentStateAdapter {
    private static final int TAB_COUNT = 2;
    private static final int TAB_MY_QUESTIONS = 0;
    private static final int TAB_MY_ANSWERS = 1;

    public ProfilePagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_MY_QUESTIONS:
                return new MyQuestionsFragment();
            case TAB_MY_ANSWERS:
                return new MyAnswersFragment();
            default:
                return new MyQuestionsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}