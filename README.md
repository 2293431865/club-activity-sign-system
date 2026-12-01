# 校园社团活动报名与签到系统

## 一、项目简介
面向校园社团活动的报名与签到管理系统，支持学生浏览活动、在线报名、取消报名、现场签到，管理员可发布/编辑/下架活动、审核报名、查看报名与签到统计。系统采用传统 JavaEE8 分层架构（Servlet + Service + DAO + JDBC），前端为静态 HTML/JS，通过 JSON 接口与后端交互，数据持久化到 MySQL 8。

## 二、技术栈（课程固定基线）
- **JavaEE 8**：`javax.servlet.*`、`javax.servlet.http.*`（**未使用 JakartaEE 9+，未使用 `jakarta.*` 包名**）
- **容器**：Apache Tomcat 9.0.x（**不使用 Tomcat 10+**）
- **JDK**：11（兼容 8/11/17/21 运行环境，编译目标 11）
- **构建**：Maven 3.8+，打包方式 `war`
- **数据库**：MySQL 8.0
- **持久层**：JDBC + `PreparedStatement`（未引入 ORM 框架）
- **依赖**：`javax.servlet-api 4.0.1`(provided)、`mysql-connector-j 8.0.33`、`org.json 20240303`

> 纪律说明：本项目严格停留在 JavaEE8 / `javax.*` 栈。任何关于升级到 `jakarta.*`、Tomcat 10+、Spring Boot 3 的建议均与本课程基线冲突，不予采用。

## 三、核心功能
- **登录 / 注销**：账号密码校验，登录成功写入 `HttpSession`；注销调用 `session.invalidate()` 销毁会话。
- **登录拦截**：`AuthFilter` 拦截除登录/注销外的 `/api/**` 接口，未登录返回 401 JSON。
- **活动管理（管理员）**：新建、编辑、上下架、删除活动；删除时级联清理报名与签到记录。
- **活动报名（学生）**：校验活动存在、已发布、未截止、名额未满、不可重复报名；新报名进入待审核（pending）。
- **报名审核（管理员）**：通过 / 驳回 / 取消，仅管理员可操作。
- **现场签到**：仅对已通过审核（approved）的报名签到，同一学生同一活动不可重复签到；已签到的报名不可取消。
- **数据查询**：一次性返回活动、报名、签到列表供前端展示。

## 四、目录结构
```
src/main/java/com/club
├── db/        DBUtil：数据库连接获取与配置加载
├── model/     实体：User / Activity / Registration / CheckIn
├── dao/       数据访问层：JDBC PreparedStatement，资源 try-with-resources 关闭
├── service/   业务层：业务规则校验与事务编排
├── servlet/   控制器层：接收请求、调用 Service、返回 JSON
├── exception/ BizException：业务异常
└── util/      TimeUtil：日期时间解析与校验
src/main/webapp
├── index.html / app.js / styles.css   前端页面与脚本
└── WEB-INF/web.xml                    过滤器注册与编码/拦截链顺序
src/main/resources/jdbc.properties      数据库连接配置
sql/club_system.sql                    建库建表与初始数据脚本
```

## 五、默认账号
| 角色   | 账号     | 密码     | 说明           |
|--------|----------|----------|----------------|
| 管理员 | admin    | admin123 | 活动管理、审核 |
| 学生   | student  | 123456   | 张小明         |

## 六、本地开发与启动
1. 准备 JDK 11+、Maven 3.8+、Tomcat 9.0.x、MySQL 8.0。
2. 执行 `sql/club_system.sql` 建库建表，按需修改 `src/main/resources/jdbc.properties` 中的库名、账号、密码。
3. 构建 WAR（命令行，可选）：
   ```bash
   mvn clean package
   ```
   产物为 `target/club-sign.war`。

### 方式 A：IntelliJ IDEA Community 内运行（已配置好运行配置 `ClubSign-Tomcat9`）
> Community 版不内置 Tomcat 集成，依赖已安装的 **SmartTomcat** 插件连接本地 Tomcat 9。
1. 用 IDEA Community 2025.2.4 打开本目录，等待 Maven 导入完成；`File → Project Structure` 中 Project SDK 选 JDK 11+（本工程用 Microsoft OpenJDK 21，语言级别 11）。
2. 顶部运行配置下拉选择 **ClubSign-Tomcat9**，其参数已持久化在 `.idea/workspace.xml`：
   - Tomcat server：`Apache Tomcat/9.0.124`（`D:/apache-tomcat-9.0.124`）
   - Deployment directory：`$PROJECT_DIR$/src/main/webapp`
   - Use classpath of module：`she-tuan-bao-ming`
   - Context path：`/club-sign`；Server port：`8080`
3. 点击绿色三角运行，前置"构建"任务会先编译，控制台出现 `服务器启动` 后即可访问。
4. 浏览器访问：
   ```
   http://localhost:8080/club-sign/
   ```
> 若需重新配置：`Run → Edit Configurations → + → Smart Tomcat`；Tomcat 家目录在 `Settings → 工具 → Tomcat Server` 中注册。

### 方式 B：外部 Tomcat 9 部署 WAR
将 `target/club-sign.war` 放入 Tomcat 9 的 `webapps` 目录，启动 `bin/startup.bat`（Windows）或 `bin/startup.sh`（Linux）。完整命令级步骤见 [DEPLOY.md](./DEPLOY.md)。

## 七、部署方式
从零复现部署（环境前提、数据库初始化、启动命令、验证方式、常见故障排查）详见 [DEPLOY.md](./DEPLOY.md)。

## 八、配对部署验证
> 实验七/八填写区：本项目已由搭档 **吉君豪** 在【待补充：操作系统 + JDK + Tomcat 9 + MySQL 版本】环境中独立部署成功。
> - 搭档姓名：吉君豪；搭档仓库：https://github.com/ShiYuSu01/campus-trade-admin
> - 搭档侧部署记录 / issue 链接：【待补充】
> - 部署证据截图：【待补充】
