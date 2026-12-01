# 部署说明（DEPLOY.md）

本文档面向未参与开发的部署者，从零开始复现部署本系统。技术基线固定为 **JavaEE8（`javax.*`）+ Tomcat 9 + JDK 11+ + MySQL 8**，请勿使用 Tomcat 10+ 或 `jakarta.*` 依赖。

## 1. 环境前提

| 组件       | 版本要求                    | 说明 |
|------------|-----------------------------|------|
| JDK        | 11（兼容 8/11/17/21）       | 命令行 `java -version`、`javac -version` 可用 |
| Maven      | 3.8+（仅构建时需要）        | `mvn -v` 可查版本；仅用外部 Tomcat 运行时可省略 |
| Tomcat     | 9.0.x（**必须 9，不能是 10+**） | 解压即用，无需安装为系统服务 |
| MySQL      | 8.0.x                       | 服务已启动，可本地连接 |
| 端口       | 8080（Tomcat）、3306（MySQL） | 确保未被占用 |

检查命令（Windows PowerShell）：
```powershell
java -version
mvn -v
mysql --version
```

## 2. 数据库初始化

### 2.1 登录 MySQL 并执行脚本
脚本位于项目 `sql/club_system.sql`，会创建数据库 `club_system`、四张表（users / activities / registrations / checkins）并写入初始账号与示例数据。

```powershell
# 进入 MySQL 安装目录的 bin（示例路径，按本机实际调整）
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"

# 执行建库脚本（-u 用户名 -p 回车后输入密码，或直接 -p密码）
.\mysql.exe -uroot -p123456 --default-character-set=utf8mb4 < "项目路径\sql\club_system.sql"
```

### 2.2 核对数据
```sql
USE club_system;
SELECT * FROM users;          -- 应有 admin、student 两条
SELECT * FROM activities;     -- 应有 2 条示例活动
```

### 2.3 修改连接配置
打开 `src/main/resources/jdbc.properties`，按本机实际修改：
```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/club_system?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8
jdbc.username=root
jdbc.password=你的MySQL密码
```

## 3. 构建 WAR 包

在项目根目录（含 `pom.xml`）执行：
```bash
mvn clean package
```
构建成功后产物：`target/club-sign.war`。

> 若本机没有独立 Maven，可在 IntelliJ IDEA 右侧 Maven 面板执行 `package` 生命周期，或直接使用已随仓库提供的 `target/club-sign.war`。

## 4. 部署到 Tomcat 9

### 方式 A：手动放入 webapps（推荐，与实验一要求一致）
1. 关闭 Tomcat（若正在运行）。
2. 复制 `target/club-sign.war` 到 Tomcat 安装目录的 `webapps`：
   ```powershell
   Copy-Item "target\club-sign.war" "D:\apache-tomcat-9.0.124\webapps\club-sign.war"
   ```
3. 启动 Tomcat：
   ```powershell
   # Windows
   D:\apache-tomcat-9.0.124\bin\startup.bat
   # Linux
   /opt/tomcat9/bin/startup.sh
   ```
4. 启动日志出现 `服务器启动` / `Server startup in [xxxx] ms`，且 `webapps` 下自动解压出 `club-sign` 目录即部署成功。

### 方式 B：IDE 中配置 Tomcat
- **IDEA Ultimate**：Run → Edit Configurations → Add → Tomcat Server → Local，选择本机 Tomcat 9 目录；Deployment 标签添加 `club-sign.war`，Application Context 设为 `/club-sign`，启动后由 IDEA 自动部署。
- **IDEA Community（本工程实际环境）**：Community 版不内置 Tomcat Server 集成，需安装 **SmartTomcat** 插件后，Run → Edit Configurations → Add → **Smart Tomcat**：
  - Tomcat server 选 `Apache Tomcat/9.0.124`（家目录 `D:/apache-tomcat-9.0.124`）；
  - Deployment directory 选 `src/main/webapp`；Use classpath of module 选本工程模块；
  - Context path 填 `/club-sign`，Server port `8080`；前置任务保留"构建"。
  - 本工程已把该运行配置保存为 **ClubSign-Tomcat9**（见 `.idea/workspace.xml`），打开工程后在顶部下拉直接选它、点绿色三角即可启动。

> 注意：无论 Ultimate 内置 Tomcat 还是 Community 的 SmartTomcat，连接的容器都必须是 **Tomcat 9**，不能指向 Tomcat 10+。

## 5. 访问验证

浏览器打开：
```
http://localhost:8080/club-sign/
```

逐项验证：
1. 登录页出现；用 `admin / admin123` 登录成功进入管理后台；`student / 123456` 登录进入学生视图。
2. 未登录直接访问接口应返回 401：
   ```
   http://localhost:8080/club-sign/api/data
   ```
3. 学生浏览活动 → 报名；管理员在后台审核通过；通过审核的报名可签到。
4. 重复报名、已截止报名、超额报名、未审核签到等应被业务规则拦截并返回中文提示。
5. 数据库客户端核对：新报名记录出现在 `registrations`，签到记录出现在 `checkins`。

命令行接口自检（PowerShell，带会话）：
```powershell
$base = "http://localhost:8080/club-sign"
$sess = New-Object Microsoft.PowerShell.Commands.WebRequestSession
# 登录
Invoke-WebRequest "$base/api/login" -Method POST -Body '{"account":"admin","password":"admin123"}' `
  -ContentType "application/json;charset=UTF-8" -WebSession $sess
# 取数据
Invoke-WebRequest "$base/api/data" -WebSession $sess
# 注销
Invoke-WebRequest "$base/api/logout" -Method POST -WebSession $sess
```

## 6. 常见问题与故障排查

| 现象 | 可能原因 | 处理 |
|------|----------|------|
| 启动后访问 404 | WAR 未解压、上下文路径错误 | 确认 `webapps` 下有 `club-sign` 目录；URL 为 `/club-sign/` 而非 `/club-sign.war/` |
| 控制台报 `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | MySQL 驱动未打入 WAR | 重新 `mvn clean package`，确认 `WEB-INF/lib` 下有 `mysql-connector-j-8.0.33.jar` |
| 登录报数据库连接失败 / 通信失败 | MySQL 未启动、账号密码或库名错误 | 检查 MySQL 服务；核对 `jdbc.properties`；用客户端先连上库 |
| 中文乱码 | 编码过滤器未生效或库/连接编码非 utf8 | 确认 `web.xml` 中 `encodingFilter` 在 `authFilter` 之前；连接串带 `characterEncoding=utf8`，库字符集 utf8mb4 |
| 接口返回 401 | 会话过期或未登录 | 重新登录；确认浏览器保留了 `JSESSIONID` Cookie |
| 报名提示"报名已截止" | 活动截止时间早于当前时间 | 在数据库把活动 `registration_deadline` 改为未来时间，或新建未来活动 |
| Tomcat 启动报 Servlet 类版本错误 / `jakarta` 相关异常 | 误用 Tomcat 10+ 或混入 jakarta 依赖 | 换回 Tomcat 9；确认 `pom.xml` 为 `javax.servlet-api 4.0.1`，源码无 `jakarta.*` |
| 8080 端口被占用 | 其他程序占用 | 关闭占用程序，或修改 Tomcat `conf/server.xml` 中 `Connector port` |
| WAR 未自动解压 | Tomcat 配置 `autoDeploy=false` | 检查 `conf/server.xml` / `conf/context.xml`，或手动解压 WAR |

## 7. 停止服务
```powershell
# Windows
D:\apache-tomcat-9.0.124\bin\shutdown.bat
# Linux
/opt/tomcat9/bin/shutdown.sh
```

## 8. 部署工件清单
| 工件 | 仓库路径 |
|------|----------|
| 构建配置 | `pom.xml` |
| 数据库初始化脚本 | `sql/club_system.sql` |
| 数据库连接配置模板 | `src/main/resources/jdbc.properties` |
| Web 配置（过滤器链） | `src/main/webapp/WEB-INF/web.xml` |
| 部署 WAR 产物 | `target/club-sign.war` |
| 本部署文档 | `DEPLOY.md` |
