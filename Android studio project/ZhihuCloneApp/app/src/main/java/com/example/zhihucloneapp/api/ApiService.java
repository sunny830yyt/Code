package com.example.zhihucloneapp.api;

import com.example.zhihucloneapp.model.Answer;
import com.example.zhihucloneapp.model.LoginRequest;
import com.example.zhihucloneapp.model.LoginResponse;
import com.example.zhihucloneapp.model.PageResult;
import com.example.zhihucloneapp.model.Question;
import com.example.zhihucloneapp.model.RegisterRequest;
import com.example.zhihucloneapp.model.Response;
import com.example.zhihucloneapp.model.User;
import com.example.zhihucloneapp.model.QuestionAnswersResponse;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * API服务接口，定义与后端API的交互方法
 */
public interface ApiService {
        // 用户认证相关接口
        @POST("api/auth/register")
        Call<Response<User>> register(@Body RegisterRequest request);

        @POST("api/auth/login")
        Call<Response<LoginResponse>> login(@Body LoginRequest request);

        @GET("api/auth/user-info")
        Call<Response<User>> getUserInfo();

        // 问题相关接口
        @GET("api/questions/latest")
        Call<Response<PageResult<Question>>> getLatestQuestions(@Query("pageNum") int pageNum,
                        @Query("pageSize") int pageSize);

        @GET("api/questions/my")
        Call<Response<PageResult<Question>>> getMyQuestions(@Query("pageNum") int pageNum,
                        @Query("pageSize") int pageSize);

        @GET("api/questions/user/{userId}")
        Call<Response<PageResult<Question>>> getUserQuestions(@Path("userId") long userId,
                        @Query("pageNum") int pageNum,
                        @Query("pageSize") int pageSize);

        @GET("api/questions/search")
        Call<Response<PageResult<Question>>> searchQuestions(@Query("keyword") String keyword,
                        @Query("pageNum") int pageNum, @Query("pageSize") int pageSize);

        @POST("api/questions")
        Call<Response<Question>> createQuestion(@Body Question question);

        // 回答相关接口
        @GET("api/answers/question/{questionId}")
        Call<Response<QuestionAnswersResponse>> getQuestionAnswers(@Path("questionId") long questionId,
                        @Query("pageNum") int pageNum, @Query("pageSize") int pageSize);

        @GET("api/answers/my")
        Call<Response<PageResult<Answer>>> getMyAnswers(@Query("pageNum") int pageNum, @Query("pageSize") int pageSize);

        @GET("api/answers/user/{userId}")
        Call<Response<PageResult<Answer>>> getUserAnswers(@Path("userId") long userId, @Query("pageNum") int pageNum,
                        @Query("pageSize") int pageSize);

        @POST("api/answers")
        Call<Response<Answer>> createAnswer(@Body Answer answer);

        @GET("api/answers/{answerId}")
        Call<Response<Answer>> getAnswerDetail(@Path("answerId") long answerId);

        @GET("api/users/{userId}")
        Call<Response<User>> getUserDetail(@Path("userId") long userId);

        // 获取问题详情
        @GET("api/questions/{questionId}")
        Call<Response<Question>> getQuestionDetail(@Path("questionId") long questionId);

        // 头像上传接口
        @Multipart
        @POST("api/users/avatar")
        Call<Response<String>> uploadAvatar(@Part MultipartBody.Part file);

        // 更新用户资料
        @PUT("api/users/profile")
        Call<Response<User>> updateUserProfile(@Body User user);
}