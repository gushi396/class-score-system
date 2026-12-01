# 部署说明（Ubuntu 22.04 虚拟机）

目标：在 Ubuntu 22.04 上安装 JDK 11、Maven 3.9、MySQL 8、Tomcat 9（`/opt/tomcat9`），
创建数据库 `score_db` 和用户 `sm / 123456`，部署到 `http://<虚拟机IP>:8080/score-sys/`。

## 一、一键部署（推荐）

```bash
# 1. 获取代码（任选一种）
git clone https://github.com/<你的账号>/class-score-system.git
#   或者在 Windows 上下载 ZIP，用 scp 传到虚拟机后 unzip

# 2. 在项目根目录执行
cd class-score-system
sudo bash deploy/install-ubuntu.sh
```

脚本依次完成 6 步：

1. `apt` 安装 `openjdk-11-jdk-headless`、`mysql-server`；从 Apache 官网下载 Maven 3.9.x 到 `/opt/maven`
   （Ubuntu 22.04 源里的 Maven 是 3.6.3，不满足 3.8+ 的要求）
2. 导入 `sql/schema.sql`、`sql/data.sql`，创建 MySQL 用户 `sm@localhost`（密码 `123456`），授权 `score_db.*`
   - 数据库已存在时跳过导入，只执行升级脚本 `sql/migrate-v2.sql`（补建选课表，可重复执行）；
     需要恢复演示数据：`sudo RESET_DB=1 bash deploy/install-ubuntu.sh`
3. 下载 Tomcat 9.0.124 解压到 `/opt/tomcat9`，创建系统用户 `tomcat`
4. 写入 systemd 服务 `/etc/systemd/system/tomcat9.service`，数据库连接通过环境变量注入：
   `SM_DB_URL`、`SM_DB_USER=sm`、`SM_DB_PASSWORD=123456`（代码仓库里不保存密码）
5. `mvn clean package` 打包，复制为 `/opt/tomcat9/webapps/score-sys.war`
6. 启动 Tomcat，检查 `http://localhost:8080/score-sys/login.action` 返回 200，并打印访问地址

可选参数（环境变量）：`TOMCAT_VER`（默认 9.0.124）、`MAVEN_VER`（默认 3.9.11）、`DB_PASS`（默认 123456）。

## 二、手动部署（不用脚本时）

```bash
sudo apt update
sudo apt install -y openjdk-11-jdk-headless mysql-server
# Maven 3.8+ 与 Tomcat 9 从 Apache 官网下载解压（略）

sudo mysql < sql/schema.sql
sudo mysql < sql/data.sql
# 已经用旧版本建过库、不想清空数据时，改为只执行：sudo mysql < sql/migrate-v2.sql
sudo mysql -e "CREATE USER 'sm'@'localhost' IDENTIFIED BY '123456'; GRANT ALL ON score_db.* TO 'sm'@'localhost';"

mvn clean package
cp target/score-sys.war /opt/tomcat9/webapps/

# 在 /opt/tomcat9/bin/setenv.sh 中写入：
export SM_DB_USER=sm
export SM_DB_PASSWORD=123456

/opt/tomcat9/bin/startup.sh
```

## 三、验证

```bash
curl -s -o /dev/null -w '%{http_code}\n' http://localhost:8080/score-sys/login.action   # 期望 200
curl -s -o /dev/null -w '%{http_code}\n' http://localhost:8080/score-sys/teacher/courses.action  # 未登录，期望 302
```

浏览器打开 `http://<虚拟机IP>:8080/score-sys/`，用 `wangjg / 123456`（教师）或 `2024110101 / 123456`（学生）登录。

## 四、常用命令与排错

| 操作 | 命令 |
| --- | --- |
| 查看 / 重启 Tomcat | `sudo systemctl status tomcat9`、`sudo systemctl restart tomcat9` |
| 查看日志 | `sudo tail -n 100 /opt/tomcat9/logs/catalina.out` |
| 虚拟机 IP | `hostname -I` |
| 修改数据库密码 | 改 `/etc/systemd/system/tomcat9.service` 中的 `SM_DB_PASSWORD`，然后 `sudo systemctl daemon-reload && sudo systemctl restart tomcat9` |

- 页面提示 `Access denied for user 'sm'`：数据库用户或密码不对，检查第 2 步和 systemd 中的环境变量。
- 宿主机浏览器打不开：确认虚拟机网络（NAT/桥接）能 ping 通，以及防火墙 `sudo ufw allow 8080`。
- 8080 端口被占用：修改 `/opt/tomcat9/conf/server.xml` 中的 `Connector port`。
- 中文乱码：确认用 `--default-character-set=utf8mb4` 导入 SQL（脚本已处理）。
