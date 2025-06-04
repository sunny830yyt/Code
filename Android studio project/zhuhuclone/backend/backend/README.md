# 知乎克隆项目后端

这是一个基于 Spring Boot 3 的知乎式问答系统后端。

## 技术栈

- Spring Boot 3.1.3
- Spring Security + JWT
- MyBatis-Plus
- Redis
- MySQL

## 主要功能

- 用户认证模块：注册、登录、刷新令牌、登出
- 问题模块：发布问题、查看问题列表、问题详情
- 回答模块：回答问题、查看回答列表
- 个人中心：我的问题、我的回答
- 搜索功能：根据关键词搜索问题

## 项目结构

```
src/main/java/com/example/zhihuclone
├── ZhihuCloneApplication.java        # 启动类
├── common/                          # 通用类
│   └── Result.java                  # 统一响应结果
├── config/                          # 配置类
│   ├── RedisConfig.java             # Redis配置
│   └── SecurityConfig.java          # Spring Security配置
├── controller/                      # 控制器
│   ├── AnswerController.java        # 回答控制器
│   ├── AuthController.java          # 认证控制器
│   └── QuestionController.java      # 问题控制器
├── dto/                             # 数据传输对象
│   └── auth/
│       ├── LoginDTO.java            # 登录请求
│       └── RegisterDTO.java         # 注册请求
├── entity/                          # 实体类
│   ├── Answer.java                  # 回答实体
│   ├── Question.java                # 问题实体
│   └── User.java                    # 用户实体
├── exception/                       # 异常处理
│   ├── BusinessException.java       # 业务异常
│   └── GlobalExceptionHandler.java  # 全局异常处理器
├── mapper/                          # 数据访问层
│   ├── AnswerMapper.java            # 回答Mapper
│   ├── QuestionMapper.java          # 问题Mapper
│   └── UserMapper.java              # 用户Mapper
├── security/                        # 安全相关
│   └── JwtAuthenticationFilter.java # JWT认证过滤器
├── service/                         # 服务层
│   ├── AnswerService.java           # 回答服务接口
│   ├── QuestionService.java         # 问题服务接口
│   ├── RedisService.java            # Redis服务接口
│   ├── UserService.java             # 用户服务接口
│   └── impl/                        # 服务实现
│       ├── AnswerServiceImpl.java   # 回答服务实现
│       ├── QuestionServiceImpl.java # 问题服务实现
│       ├── RedisServiceImpl.java    # Redis服务实现
│       └── UserServiceImpl.java     # 用户服务实现
├── util/                            # 工具类
│   ├── JwtUtil.java                 # JWT工具类
│   └── UserContext.java             # 用户上下文工具类
└── vo/                              # 视图对象
    ├── answer/                      # 回答相关VO
    │   ├── AnswerCreateVO.java      # 创建回答请求
    │   └── AnswerVO.java            # 回答响应
    ├── auth/                        # 认证相关VO
    │   └── TokenVO.java             # 令牌响应
    └── question/                    # 问题相关VO
        ├── QuestionCreateVO.java    # 创建问题请求
        ├── QuestionDetailVO.java    # 问题详情响应
        └── QuestionVO.java          # 问题列表响应
```

## 接口说明

### 认证接口

- 注册：`POST /api/auth/register`
- 登录：`POST /api/auth/login`
- 刷新令牌：`POST /api/auth/refresh?refreshToken=xxx`
- 登出：`POST /api/auth/logout`

### 问题接口

- 创建问题：`POST /api/questions`
- 问题列表：`GET /api/questions?page=1&size=10`
- 问题详情：`GET /api/questions/{id}`
- 我的问题：`GET /api/questions/my?page=1&size=10`
- 搜索问题：`GET /api/questions/search?keyword=xxx&page=1&size=10`

### 回答接口

- 创建回答：`POST /api/answers`
- 问题的回答列表：`GET /api/answers?questionId=xxx&page=1&size=10`
- 我的回答：`GET /api/answers/my?page=1&size=10`
- 回答详情：`GET /api/answers/{id}`

## 运行说明

1. 创建数据库 `zhihu_clone`
2. 修改 `application.yml` 中的数据库配置
3. 确保 Redis 服务已启动
4. 运行项目

```bash
mvn spring-boot:run
```

## API 文档

项目集成了 Swagger 文档，启动后访问：`http://localhost:8080/swagger-ui.html`
