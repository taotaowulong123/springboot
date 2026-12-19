# 结构健康监测系统后端

本项目是 BIM 结构健康监测大屏的 Spring Boot 后端，提供温度、振动、应力、位移、气象和风数据查询，以及用户登录等基础功能。可与 `Large visual screen` 前端配合使用。

当前上传版本来自 `sringboot_new` 非副本目录，包含后续增加的 BIM 构件属性查询、报警归并、处置建议、工单和现场反馈功能。

## 运行环境

- Java 17：已在本机验证运行；源码编译目标为 Java 8。
- Maven。
- MySQL，数据库名为 `honey2024`。
- 后端端口为 `9091`；前端应配置接口地址 `http://127.0.0.1:9091`。

请提前准备 `honey2024` 数据库及原有业务表和数据。本仓库未包含本机数据库备份或数据库密码。

## 数据库配置

上传版本的 `src/main/resources/application.yml` 使用环境变量：

| 环境变量 | 用途 | 默认值 |
| --- | --- | --- |
| `DB_HOST` | MySQL 主机 | `localhost` |
| `DB_USERNAME` | MySQL 用户名 | `root` |
| `DB_PASSWORD` | MySQL 密码 | 空字符串 |

例如，在 PowerShell 中设置：

```powershell
$env:DB_HOST = 'localhost'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '在本机填写数据库密码'
```

这些环境变量只作用于当前终端及其子进程。若从已经打开的 IntelliJ IDEA 启动，请在运行配置的 **Environment variables** 中设置相同变量；不要将真实密码提交到仓库。

## 启动

推荐用 IntelliJ IDEA 打开仓库根目录或 `pom.xml`，导入 Maven 项目后运行：

```text
com.example.springboot.SpringbootApplication
```

当前 `pom.xml` 的 Spring Boot Maven 插件保留了原项目的 `<skip>true</skip>` 配置。因此，直接执行 `mvn spring-boot:run` 会跳过实际启动，即使显示 `BUILD SUCCESS` 也不代表服务已运行。

也可以在设置好数据库环境变量的 PowerShell 终端中，通过主类启动：

```powershell
mvn compile dependency:build-classpath '-Dmdep.outputFile=target/classpath.txt'
$bimClasspath = 'target/classes;' + (Get-Content -LiteralPath 'target/classpath.txt' -Raw).Trim()
java '-Dfile.encoding=UTF-8' -cp $bimClasspath com.example.springboot.SpringbootApplication
```

启动成功后，日志应出现 Tomcat 在 `9091` 端口启动的提示。新增报警总览接口为 `GET /alarm/dashboard`；BIM 构件属性接口位于 `/bim/property`。

## 查看监测数据

温度、振动、应力和位移接口需要先登录，前端会通过 `token` 请求头携带登录凭证。没有登录时，接口会返回业务状态码 `401`，前端会跳转到登录页。

本机已核实的主要传感器历史数据集中在 `2025-04-07` 和 `2025-04-08`。大屏默认选择当天日期，查看这份历史数据时应手动选择上述日期；新部署时请以实际导入的数据日期为准。

## 提交内容

仓库保存源码、Maven 配置和原来已经跟踪的图片资源。构建产物、IDE 配置、归档文件、日志、本地环境文件及后续运行产生的上传文件均通过 `.gitignore` 排除。
