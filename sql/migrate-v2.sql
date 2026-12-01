-- =========================================================
-- 升级脚本 v2：给已经初始化过的 score_db 增加选课表 course_student
-- 用法：mysql -uroot -p --default-character-set=utf8mb4 < sql/migrate-v2.sql
-- 旧版本中每门课程默认包含全部学生，这里把现有学生全部加入现有课程，保持原来的成绩列表和统计不变。
-- 新建库请直接执行 schema.sql + data.sql，不需要执行本脚本。
-- =========================================================
USE score_db;

CREATE TABLE IF NOT EXISTS course_student (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    course_id  INT NOT NULL,
    student_id INT NOT NULL,
    UNIQUE KEY uk_course_student (course_id, student_id),
    CONSTRAINT fk_cs_course  FOREIGN KEY (course_id)  REFERENCES course(id),
    CONSTRAINT fk_cs_student FOREIGN KEY (student_id) REFERENCES student(id)
) ENGINE=InnoDB COMMENT='选课';

INSERT IGNORE INTO course_student (course_id, student_id)
SELECT c.id, s.id FROM course c CROSS JOIN student s ORDER BY c.id, s.id;
