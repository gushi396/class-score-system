-- 演示数据：所有账号密码均为 123456（BCrypt 加密后存储）
USE score_db;

INSERT INTO teacher (id, username, password_hash, name) VALUES
(1, 'wangjg', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '王建国'),
(2, 'lihm', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '李慧敏');

INSERT INTO course (id, name, credit, teacher_id) VALUES
(1, 'Java EE 程序设计', 4.0, 1),
(2, '数据结构', 4.0, 2),
(3, '数据库原理', 3.0, 1);

-- 12 名学生，学号 2024110101 ~ 2024110112，班级 软件工程2401班
INSERT INTO student (id, student_no, password_hash, name, class_name) VALUES
(1, '2024110101', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '张伟', '软件工程2401班'),
(2, '2024110102', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '王芳', '软件工程2401班'),
(3, '2024110103', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '李娜', '软件工程2401班'),
(4, '2024110104', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '刘洋', '软件工程2401班'),
(5, '2024110105', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '陈静', '软件工程2401班'),
(6, '2024110106', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '杨磊', '软件工程2401班'),
(7, '2024110107', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '赵敏', '软件工程2401班'),
(8, '2024110108', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '黄涛', '软件工程2401班'),
(9, '2024110109', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '周杰', '软件工程2401班'),
(10, '2024110110', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '吴倩', '软件工程2401班'),
(11, '2024110111', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '徐浩', '软件工程2401班'),
(12, '2024110112', '$2a$10$7c9OZgoNRqQwozfWkuvvHuo2BJZKl7px8MXVkzq6pM9kTnFE80axa', '孙悦', '软件工程2401班');

-- 选课：12 名学生都选了 3 门课程
INSERT INTO course_student (course_id, student_id)
SELECT c.id, s.id FROM course c CROSS JOIN student s ORDER BY c.id, s.id;

-- 成绩（数据库原理有 2 名学生尚未录入，用于演示教师录入）
INSERT INTO score (student_id, course_id, score) VALUES
(1, 1, 88),
(2, 1, 92),
(3, 1, 76),
(4, 1, 54),
(5, 1, 81),
(6, 1, 67),
(7, 1, 95),
(8, 1, 73),
(9, 1, 85),
(10, 1, 60),
(11, 1, 79),
(12, 1, 48),
(1, 2, 91),
(2, 2, 85),
(3, 2, 70),
(4, 2, 62),
(5, 2, 77),
(6, 2, 58),
(7, 2, 89),
(8, 2, 80),
(9, 2, 93),
(10, 2, 66),
(11, 2, 74),
(12, 2, 83),
(1, 3, 86),
(2, 3, 78),
(4, 3, 71),
(5, 3, 90),
(6, 3, 64),
(7, 3, 82),
(9, 3, 88),
(10, 3, 57),
(11, 3, 69),
(12, 3, 75);
