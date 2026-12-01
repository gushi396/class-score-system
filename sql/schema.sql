-- =========================================================
-- J.4A 班级学生成绩管理系统  数据库结构（MySQL 8）
-- 用法：mysql -uroot -p < sql/schema.sql   然后   mysql -uroot -p < sql/data.sql
-- =========================================================
DROP DATABASE IF EXISTS score_db;
CREATE DATABASE score_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE score_db;

-- 教师（账号即 username，密码 BCrypt 加密）
CREATE TABLE teacher (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(32)  NOT NULL UNIQUE COMMENT '登录账号',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    name          VARCHAR(32)  NOT NULL COMMENT '姓名'
) ENGINE=InnoDB COMMENT='教师';

-- 学生（学号即登录账号）
CREATE TABLE student (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    student_no    VARCHAR(20)  NOT NULL UNIQUE COMMENT '学号（登录账号）',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    name          VARCHAR(32)  NOT NULL COMMENT '姓名',
    class_name    VARCHAR(40)  NOT NULL COMMENT '班级'
) ENGINE=InnoDB COMMENT='学生';

-- 课程：每门课由一位教师任教，教师只能录入/修改自己课程的成绩
CREATE TABLE course (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(50) NOT NULL COMMENT '课程名',
    credit     DECIMAL(3,1) NOT NULL DEFAULT 3.0 COMMENT '学分',
    teacher_id INT NOT NULL COMMENT '任课教师',
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id)
) ENGINE=InnoDB COMMENT='课程';

-- 选课：课程有哪些学生（成绩列表、录入、统计都只针对选了这门课的学生）
CREATE TABLE course_student (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    course_id  INT NOT NULL,
    student_id INT NOT NULL,
    UNIQUE KEY uk_course_student (course_id, student_id),
    CONSTRAINT fk_cs_course  FOREIGN KEY (course_id)  REFERENCES course(id),
    CONSTRAINT fk_cs_student FOREIGN KEY (student_id) REFERENCES student(id)
) ENGINE=InnoDB COMMENT='选课';

-- 成绩：同一学生同一课程只能有一条成绩（唯一约束），分数 0~100
CREATE TABLE score (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id  INT NOT NULL,
    score      DECIMAL(4,1) NOT NULL COMMENT '分数 0~100',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_course (student_id, course_id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_score_course  FOREIGN KEY (course_id)  REFERENCES course(id),
    CONSTRAINT ck_score_range CHECK (score >= 0 AND score <= 100)
) ENGINE=InnoDB COMMENT='成绩';
