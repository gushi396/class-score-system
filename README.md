# J.4A 班级学生成绩管理系统

JavaEE 课程期末大作业（课题 J. 4A：班级学生成绩管理 —— 教师录入 / 学生查询 / 平均分 / 及格率）

- 学生：李嘉辉　学号：24110741072　昆明学院 软件工程

## 一、功能

| 角色 | 功能 |
| --- | --- |
| 教师 | 登录；查看自己任教的课程；查看课程学生成绩列表；**录入 / 修改**单个学生成绩；**成绩统计**（每门课程的平均分、最高分、最低分、及格人数、及格率） |
| 学生 | 登录（学号）；**查询本人各科成绩**（成绩、是否及格），以及已出成绩门数、平均分、不及格门数 |

业务规则：

- 成绩必须是 0 ~ 100 的数字，最多一位小数（Struts 校验 XML + 自定义类型转换器，数据库还有 CHECK 约束兜底）
- 同一学生同一门课程只有一条成绩（数据库唯一约束 `uk_student_course`，保存时 `INSERT ... ON DUPLICATE KEY UPDATE`）
- 教师只能查看 / 录入 / 修改**自己任教课程**的成绩，越权访问返回 403
- 学生只能看到自己的成绩（学生 id 取自 session，不从参数读取）
- 及格率 = 成绩 ≥ 60 的人数 ÷ 已录入成绩人数
- 未登录访问任何页面都会跳转到登录页；密码使用 BCrypt 加密存储

## 二、技术栈（严格按课程要求）

| 项 | 版本 |
| --- | --- |
| Java EE | Java EE 8，**javax** 命名空间（不使用 jakarta、不使用 Spring） |
| Web 容器 | Tomcat **9.0.x** |
| JDK | **11**（`maven.compiler.release=11`） |
| MVC 框架 | **Struts 2 6.x**（6.12.0，javax 版本线；Struts 7 是 jakarta 不能用） |
| 视图 | JSP 2.3 + JSTL 1.2 + Struts 标签 |
| 数据访问 | 原生 JDBC + **DBCP2 连接池**（`dbcpconfig.properties`） |
| 数据库 | MySQL 8 |
| 构建 | Maven 3.8+（war 包） |
| 其它 | jBCrypt（密码加密）、session 登录 |

用到的 Struts 2 知识点：

| 知识点 | 位置 |
| --- | --- |
| 自定义拦截器（登录 + 角色检查） | `interceptor/LoginInterceptor.java`，`struts.xml` 中的 `teacherStack` / `studentStack` |
| ModelDriven | `action/teacher/ScoreEditAction.java`（模型 `ScoreForm`） |
| 校验 XML | `LoginAction-doLogin-validation.xml`、`ScoreEditAction-scoreSave-validation.xml` |
| 类型转换 | `converter/ScoreConverter.java` + `ScoreForm-conversion.properties`（支持全角数字，非数字给出转换错误） |
| 国际化提示文字 | `messages.properties` |
| 全局结果 / 全局异常映射 | `struts.xml` 的 `base` 包 |

## 三、目录结构

```
class-score-system
├── pom.xml
├── sql/
│   ├── schema.sql          建库建表（score_db）
│   └── data.sql            演示数据（2 名教师、12 名学生、3 门课程）
├── src/main/java/com/kmu/score/
│   ├── action/             LoginAction、LogoutAction、BaseAction
│   │   ├── teacher/        CourseListAction、ScoreListAction、ScoreEditAction、StatsAction
│   │   └── student/        MyScoreAction
│   ├── converter/          ScoreConverter（Struts 类型转换器）
│   ├── dao/                UserDao、CourseDao、ScoreDao（JDBC）
│   ├── entity/             LoginUser、Course、ScoreRow、ScoreForm、CourseStat
│   ├── interceptor/        LoginInterceptor
│   └── util/               DBUtil（DBCP2）、AppListener
├── src/main/resources/
│   ├── struts.xml
│   ├── messages.properties
│   ├── dbcpconfig.properties(.example)
│   └── com/kmu/score/...   校验 XML、类型转换配置
├── src/main/webapp/
│   ├── WEB-INF/web.xml
│   ├── WEB-INF/jsp/        login、teacher/*、student/*、error/*、common/*
│   └── static/css/style.css
├── deploy/install-ubuntu.sh  Ubuntu 22.04 一键部署
├── screenshots/
├── README.md
└── DEPLOY.md
```

## 四、数据库配置

`src/main/resources/dbcpconfig.properties` 中默认连接 `localhost:3306/score_db`，账号 `sm`，**密码留空**（不把密码提交到仓库）。
运行时用环境变量覆盖（优先级高于文件）：

| 环境变量 | 示例 |
| --- | --- |
| `SM_DB_URL` | `jdbc:mysql://localhost:3306/score_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8` |
| `SM_DB_USER` | `sm` |
| `SM_DB_PASSWORD` | `123456` |

本地不想设置环境变量时，可以参考 `dbcpconfig.properties.example` 在本地填上密码（不要提交）。

## 五、在 IDEA + Tomcat 9 中运行

1. 准备环境：JDK 11、Maven 3.8+、Tomcat 9.0.x、MySQL 8。
2. 建库并导入演示数据（MySQL 命令行或 Navicat 执行均可）：
   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < sql/schema.sql
   mysql -uroot -p --default-character-set=utf8mb4 < sql/data.sql
   ```
   创建数据库用户（也可以直接用 root，把环境变量改成 root 的账号密码）：
   ```sql
   CREATE USER 'sm'@'localhost' IDENTIFIED BY '123456';
   GRANT ALL PRIVILEGES ON score_db.* TO 'sm'@'localhost';
   ```
   > 注意：`schema.sql` 会先 `DROP DATABASE score_db`，重新执行会清空已有成绩。
3. IDEA：`File → Open` 选择项目根目录（按 Maven 项目导入），`Project Structure` 中 SDK 选 JDK 11。
4. `Run → Edit Configurations → + → Tomcat Server → Local`，Application server 选 Tomcat 9；
   `Deployment` 页添加 artifact `class-score-system:war exploded`，Application context 填 **`/score-sys`**；
   `Startup/Connection` 页勾选 Pass environment variables，添加 `SM_DB_USER=sm`、`SM_DB_PASSWORD=123456`（`SM_DB_URL` 用默认即可）。
5. 启动后访问 <http://localhost:8080/score-sys/>。

命令行打包：`mvn clean package`，得到 `target/score-sys.war`，复制到 Tomcat 9 的 `webapps/` 即可。

## 六、演示账号（密码都是 123456）

| 角色 | 账号 | 姓名 | 说明 |
| --- | --- | --- | --- |
| 教师 | `wangjg` | 王建国 | 任教《Java EE 程序设计》《数据库原理》（数据库原理有 2 人未录入，可演示录入） |
| 教师 | `lihm` | 李慧敏 | 任教《数据结构》 |
| 学生 | `2024110101` ~ `2024110112` | 张伟、王芳、李娜、刘洋 …… | 软件工程2401班，共 12 人 |

登录页先选择“教师”或“学生”身份，学生用学号登录。

## 七、运行截图

| 页面 | 截图 |
| --- | --- |
| 登录 | ![登录](screenshots/01-login.png) |
| 教师录入成绩（输入 105 时的校验提示） | ![录入](screenshots/02-teacher-entry-validation.png) |
| 教师课程成绩列表（保存后提示） | ![成绩列表](screenshots/03-teacher-score-list.png) |
| 成绩统计（平均分 / 最高 / 最低 / 及格率） | ![统计](screenshots/04-teacher-stats.png) |
| 学生查询成绩 | ![学生](screenshots/05-student-scores.png) |

## 八、部署到 Ubuntu 22.04 虚拟机

见 [DEPLOY.md](DEPLOY.md)，一条命令：`sudo bash deploy/install-ubuntu.sh`。
