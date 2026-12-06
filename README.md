# Java HTTP/JSON：从阶段 0 任务到本机服务

仓库根目录直接含 pom.xml、src、checkpoints、exercises、samples 和本说明。第 00 课开始按正文逐步实现；检查点说明见 [CHECKPOINTS.md](CHECKPOINTS.md)。根目录是第 05 课最终版，学习时按课程正文逐步编写，不要直接从最终版开始。

需要 JDK 21 和 Maven 3.9+、Git、curl。Windows 使用 PowerShell 7.4+。Spring Boot 固定 3.5.7，完整解析版本见 [DEPENDENCIES.txt](DEPENDENCIES.txt)，依赖与原创文件来源见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。首次构建需 Maven 仓库可访问或本机缓存已齐；源码包不携带第三方 JAR。

## 快速运行最终版

工作目录为 ZIP 解压根目录。预期 17 项测试通过并打包成功，随后服务在前台运行；另开终端请求 /health。服务只监听 127.0.0.1:18081；测试用随机端口。停止用原启动终端 Ctrl+C。完整请求及恢复命令见 [PLATFORM_COMMANDS.md](PLATFORM_COMMANDS.md)。

PowerShell 7.4+ 遇到原生命令失败即停止，避免测试或编译失败后继续启动旧 JAR：

```powershell
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
mvn -B -ntp clean verify
java -jar target/java-http-service-basics-1.0.0.jar
```

macOS / Linux 的 bash 或 zsh：

```sh
set -eu
mvn -B -ntp clean verify
java -jar target/java-http-service-basics-1.0.0.jar
```

若是按路线接续阶段 0，快照在同级父目录，运行：

```text
mvn -B -ntp "-Dstage0.handoff=../java-stage0-handoff-learner.v1.json" "-Dtest=Stage0HandoffTest,Stage0HandoffRuntimeTest" test
java -Dlesson.stage0-handoff=../java-stage0-handoff-learner.v1.json -jar target/java-http-service-basics-1.0.0.jar
```

前者 4 项定向测试加载自己真实导出的任务，后者启动正式练习进程。无路径时为空列表；有路径时严格读入不超过 64 KiB 的 UTF-8 快照，保留 ID/title/done。它只读不写：运行中变更在重启时丢失；重启后重新加载原快照。错误文件导致启动失败，不降级为空列表。

## 端点与边界

- GET /health：200，固定 JSON，仅检查进程请求链。
- POST /api/echo：text 非空白、最多 200 UTF-16 单元，额外字段忽略但不回显；JSON 重复键/尾随对象/标量转字符串拒绝。
- GET/POST /api/tasks，PATCH /api/tasks/{id}/complete：阶段 0 TaskList 规则，HTTP 层拒绝坏 Unicode；非法输入400、未知任务404、创建201。
- POST /api/ticket-preview：恰好 subject/body 字符串，strip 后分别1–160/1–800 Unicode 码点；只回显合成文本，不创建工单或改任务。

POST/PATCH 最多 8192 字节，已知长度与 chunked 都限制；同步过滤器没有慢请求总时限或异步支持。synchronized 只保护当前单 JVM 适配器。没有数据库、身份、Provider 或外部业务服务。不自动重试有副作用的 POST。

## 学会独立修改

按第 05 课复制 exercises/starter/TaskFilter.java 和 TaskFilterExerciseTest.java 到 src，再运行指定测试，预期失败。自己实现只读筛选后对照 exercises/answer/TaskFilter.java；全量应为 19 项，原17项保持通过。不要只对成品运行测试。

## 平台支持

Windows 11/JDK 21.0.2/Maven 3.9.10 与 Ubuntu 22.04.5/WSL2 已实际运行本课。macOS 提供 bash/zsh 命令，原生环境尚未验证。WSL2 的运行记录也不代表原生 Linux 主机的文件系统行为。
