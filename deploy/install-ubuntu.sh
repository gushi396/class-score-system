#!/usr/bin/env bash
# =============================================================================
# J.4A 班级学生成绩管理系统 —— Ubuntu 22.04 一键部署脚本
# 安装：JDK 11、Maven 3.9（/opt/maven）、MySQL 8、Tomcat 9（/opt/tomcat9），建库 score_db、用户 sm/123456，
#       打包并部署到 http://<虚拟机IP>:8080/score-sys/
# 用法（在项目根目录执行）：  sudo bash deploy/install-ubuntu.sh
# 重新导入演示数据（会清空成绩）：sudo RESET_DB=1 bash deploy/install-ubuntu.sh
# =============================================================================
set -euo pipefail

TOMCAT_VER="${TOMCAT_VER:-9.0.124}"
MAVEN_VER="${MAVEN_VER:-3.9.11}"
TOMCAT_HOME=/opt/tomcat9
CONTEXT=score-sys
DB_NAME=score_db
DB_USER=sm
DB_PASS="${DB_PASS:-123456}"
APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"

step() { echo -e "\n\033[1;34m==> $*\033[0m"; }

if [ "$(id -u)" -ne 0 ]; then
    echo "请用 sudo 运行：sudo bash deploy/install-ubuntu.sh"; exit 1
fi

step "1/6 安装 JDK 11、MySQL 8、Maven ${MAVEN_VER}"
export DEBIAN_FRONTEND=noninteractive
apt-get update -y
apt-get install -y openjdk-11-jdk-headless mysql-server curl
# Ubuntu 22.04 软件源里的 maven 是 3.6.3，老师要求 3.8+，所以从 Apache 官方下载
if [ ! -x /opt/maven/bin/mvn ]; then
    curl -fL -o /tmp/maven.tgz "https://dlcdn.apache.org/maven/maven-3/${MAVEN_VER}/binaries/apache-maven-${MAVEN_VER}-bin.tar.gz" \
      || curl -fL -o /tmp/maven.tgz "https://archive.apache.org/dist/maven/maven-3/${MAVEN_VER}/binaries/apache-maven-${MAVEN_VER}-bin.tar.gz"
    mkdir -p /opt/maven && tar -xzf /tmp/maven.tgz -C /opt/maven --strip-components=1
fi
MVN=/opt/maven/bin/mvn
JAVA_HOME_11=$(dirname "$(dirname "$(readlink -f /usr/lib/jvm/java-11-openjdk-*/bin/javac)")")
echo "JAVA_HOME=$JAVA_HOME_11"
systemctl enable --now mysql

step "2/6 创建数据库 ${DB_NAME} 和用户 ${DB_USER}"
if [ "${RESET_DB:-0}" = "1" ] || ! mysql -uroot -e "USE ${DB_NAME}" 2>/dev/null; then
    mysql -uroot --default-character-set=utf8mb4 < "$APP_DIR/sql/schema.sql"
    mysql -uroot --default-character-set=utf8mb4 < "$APP_DIR/sql/data.sql"
    echo "已导入 schema.sql + data.sql"
else
    echo "数据库已存在，跳过导入（需要重置请加 RESET_DB=1）"
    # 旧版本数据库没有选课表：执行升级脚本（可重复执行）
    mysql -uroot --default-character-set=utf8mb4 < "$APP_DIR/sql/migrate-v2.sql"
    echo "已执行 migrate-v2.sql（选课表 course_student）"
fi
mysql -uroot <<SQL
CREATE USER IF NOT EXISTS '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASS}';
ALTER USER '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASS}';
GRANT ALL PRIVILEGES ON ${DB_NAME}.* TO '${DB_USER}'@'localhost';
FLUSH PRIVILEGES;
SQL

step "3/6 安装 Tomcat ${TOMCAT_VER} 到 ${TOMCAT_HOME}"
if [ ! -x "$TOMCAT_HOME/bin/catalina.sh" ]; then
    id tomcat >/dev/null 2>&1 || useradd -r -m -U -d "$TOMCAT_HOME" -s /bin/false tomcat
    TGZ=/tmp/apache-tomcat-${TOMCAT_VER}.tar.gz
    curl -fL -o "$TGZ" "https://dlcdn.apache.org/tomcat/tomcat-9/v${TOMCAT_VER}/bin/apache-tomcat-${TOMCAT_VER}.tar.gz" \
      || curl -fL -o "$TGZ" "https://archive.apache.org/dist/tomcat/tomcat-9/v${TOMCAT_VER}/bin/apache-tomcat-${TOMCAT_VER}.tar.gz"
    mkdir -p "$TOMCAT_HOME"
    tar -xzf "$TGZ" -C "$TOMCAT_HOME" --strip-components=1
    rm -rf "$TOMCAT_HOME"/webapps/{docs,examples,host-manager,manager}
    chown -R tomcat:tomcat "$TOMCAT_HOME"
else
    echo "Tomcat 已安装，跳过"
fi

step "4/6 配置 systemd 服务（数据库连接通过环境变量 SM_DB_* 注入）"
cat > /etc/systemd/system/tomcat9.service <<UNIT
[Unit]
Description=Apache Tomcat 9 (score-sys)
After=network.target mysql.service

[Service]
Type=forking
User=tomcat
Group=tomcat
Environment="JAVA_HOME=${JAVA_HOME_11}"
Environment="CATALINA_HOME=${TOMCAT_HOME}"
Environment="CATALINA_BASE=${TOMCAT_HOME}"
Environment="CATALINA_PID=${TOMCAT_HOME}/temp/tomcat.pid"
Environment="JAVA_OPTS=-Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai"
Environment="SM_DB_URL=jdbc:mysql://localhost:3306/${DB_NAME}?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8"
Environment="SM_DB_USER=${DB_USER}"
Environment="SM_DB_PASSWORD=${DB_PASS}"
ExecStart=${TOMCAT_HOME}/bin/startup.sh
ExecStop=${TOMCAT_HOME}/bin/shutdown.sh
Restart=on-failure

[Install]
WantedBy=multi-user.target
UNIT
systemctl daemon-reload

step "5/6 Maven 打包（JDK 11）"
cd "$APP_DIR"
JAVA_HOME="$JAVA_HOME_11" "$MVN" -q -B clean package -DskipTests
systemctl stop tomcat9 2>/dev/null || true
rm -rf "$TOMCAT_HOME/webapps/${CONTEXT}" "$TOMCAT_HOME/webapps/${CONTEXT}.war"
cp "target/${CONTEXT}.war" "$TOMCAT_HOME/webapps/${CONTEXT}.war"
chown tomcat:tomcat "$TOMCAT_HOME/webapps/${CONTEXT}.war"

step "6/6 启动 Tomcat 并检查"
systemctl enable --now tomcat9
systemctl restart tomcat9
for i in $(seq 1 30); do
    code=$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:8080/${CONTEXT}/login.action" || true)
    [ "$code" = "200" ] && break
    sleep 2
done
IP=$(hostname -I | awk '{print $1}')
if [ "$code" = "200" ]; then
    echo -e "\n\033[1;32m部署成功！浏览器打开：http://${IP}:8080/${CONTEXT}/\033[0m"
    echo "教师 wangjg / 123456，学生 2024110101 / 123456"
else
    echo "登录页返回 HTTP ${code}，请查看日志：sudo tail -n 100 ${TOMCAT_HOME}/logs/catalina.out"
    exit 1
fi
