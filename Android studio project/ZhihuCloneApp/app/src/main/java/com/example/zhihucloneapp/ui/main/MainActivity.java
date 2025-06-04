package com.example.zhihucloneapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.zhihucloneapp.R;
import com.example.zhihucloneapp.ui.auth.LoginActivity;
import com.example.zhihucloneapp.ui.main.HomeFragment;
import com.example.zhihucloneapp.ui.profile.MyAnswersFragment;
import com.example.zhihucloneapp.ui.profile.MyQuestionsFragment;
import com.example.zhihucloneapp.ui.profile.ProfileActivity;
import com.example.zhihucloneapp.ui.question.CreateQuestionActivity;
import com.example.zhihucloneapp.ui.search.SearchActivity;
import com.example.zhihucloneapp.utils.TokenManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化视图
        initViews();

        // 设置底部导航栏
        setupBottomNavigation();

        // 设置浮动按钮点击事件
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到提问界面
                Intent intent = new Intent(MainActivity.this, CreateQuestionActivity.class);
                startActivity(intent);
            }
        });

        // 默认选中首页
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fabAdd = findViewById(R.id.fab_add);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        Fragment selectedFragment = null;

                        int itemId = item.getItemId();
                        if (itemId == R.id.nav_home) {
                            selectedFragment = new HomeFragment();
                            toolbar.setTitle(R.string.home);
                        } else if (itemId == R.id.nav_my_questions) {
                            selectedFragment = new MyQuestionsFragment();
                            toolbar.setTitle(R.string.my_questions);
                        } else if (itemId == R.id.nav_my_answers) {
                            selectedFragment = new MyAnswersFragment();
                            toolbar.setTitle(R.string.my_answers);
                        } else if (itemId == R.id.nav_profile) {
                            // 启动ProfileActivity而不是使用Fragment
                            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                            startActivity(intent);
                            return true;
                        }

                        if (selectedFragment != null) {
                            getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragment_container, selectedFragment)
                                    .commit();
                            return true;
                        }

                        return false;
                    }
                });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            // 退出登录
            TokenManager.clearToken();

            // 跳转到登录界面
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }

        if (id == R.id.action_search) {
            // 跳转到搜索界面
            Intent intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}