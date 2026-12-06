# 安装、运行与恢复命令

## 工具与平台

Windows 使用 PowerShell 7.4+；Linux 使用 bash，macOS 可用 bash/zsh。需要 JDK 21、Maven 3.9+、Git、curl。安装参考：JDK [Adoptium 21](https://adoptium.net/temurin/releases/?version=21)、[Maven 安装](https://maven.apache.org/install.html)、[Git](https://git-scm.com/downloads)、[curl](https://curl.se/download.html)。按自己的系统安装到固定目录，设置 JAVA_HOME 指向 JDK 根目录，把该目录 bin 和 Maven bin 加入 PATH，重开终端。

```text
java -version
javac -version
mvn -version
git --version
```

JDK/javac 都须21，Maven 显示相同 Java home；用 JRE 或系统旧 Java 不能代替。Windows 另运行 `curl.exe --version`，POSIX 运行 `curl --version`。本文使用 --fail-with-body 时需 curl 7.76+。Linux/WSL 需在对应环境安装 JDK 和 Maven；Windows 的安装不会自动提供 Linux 工具链。

本课已在 Windows 11/JDK 21.0.2/Maven 3.9.10 与 Ubuntu 22.04.5/WSL2 运行；macOS 提供 POSIX 命令，原生环境尚未验证。

## 构建与启动

在最终版源码根目录执行，两平台通用：

```text
mvn -B -ntp clean verify
java -Dlesson.stage0-handoff=../java-stage0-handoff-learner.v1.json -jar target/java-http-service-basics-1.0.0.jar
```

无快照体验可去掉 -Dlesson.stage0-handoff，不能把缺失路径假装空列表。运行中的服务占用终端，启动日志显示 18081；需要换端口时追加 --server.port=18082，并同步改所有请求。不要停止不属于自己的进程。

另开终端，工作目录仍为练习仓库。参考包 samples 中都是合成数据，JSON 文件发送避开 shell 引号与编码差异。

```powershell
$sample = Join-Path (Split-Path -Parent (Get-Location).Path) 'java-http-service-source/samples/task.json'
curl.exe --noproxy 127.0.0.1 --max-time 3 -i http://127.0.0.1:18081/health
curl.exe --noproxy 127.0.0.1 --max-time 3 -i -H 'Content-Type: application/json' --data-binary "@$sample" http://127.0.0.1:18081/api/tasks
curl.exe --noproxy 127.0.0.1 --max-time 3 -i http://127.0.0.1:18081/api/tasks
```

```sh
sample="$(dirname "$(pwd)")/java-http-service-source/samples/task.json"
curl --noproxy 127.0.0.1 --max-time 3 -i http://127.0.0.1:18081/health
curl --noproxy 127.0.0.1 --max-time 3 -i -H 'Content-Type: application/json' --data-binary "@$sample" http://127.0.0.1:18081/api/tasks
curl --noproxy 127.0.0.1 --max-time 3 -i http://127.0.0.1:18081/api/tasks
```

预期 health200、创建201、列表200。客户端 max-time 3 仅限制等待，不撤销服务端操作。对 POST 未知结果先读列表，不自动重发；本课程不实现幂等键。

## 停止与同端口重启

在原启动终端 Ctrl+C，等待退出；再请求 /health，预期没有状态行。重新执行原 JAR 命令，等待启动，再请求列表。带原快照时重回快照内容；不带时为空。运行中修改没有持久化，这不是数据恢复能力。

## 坏文件拒绝与备份恢复

先停止服务。下面只复制原快照，破坏工作副本，保留备份；已有这些副本时先检查，或换新练习目录。java 非零退出是本实验预期，不要把它说成构建成功。若使用 PowerShell 原生命令错误自动中断，运行预期失败命令时关闭该选项。

Windows PowerShell：

```powershell
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$original = '../java-stage0-handoff-learner.v1.json'
if ((Test-Path ../java-snapshot-backup.json) -or (Test-Path ../java-snapshot-work.json)) { throw '恢复练习副本已存在' }
Copy-Item -LiteralPath $original -Destination ../java-snapshot-backup.json
$before = (Get-FileHash -Algorithm SHA256 -LiteralPath $original).Hash
[IO.File]::WriteAllText((Join-Path (Split-Path -Parent (Get-Location).Path) 'java-snapshot-work.json'), '{bad', [Text.UTF8Encoding]::new($false))
$PSNativeCommandUseErrorActionPreference = $false
java -Dlesson.stage0-handoff=../java-snapshot-work.json -jar target/java-http-service-basics-1.0.0.jar
$javaExitCode = $LASTEXITCODE
$PSNativeCommandUseErrorActionPreference = $true
if ($javaExitCode -eq 0) { throw '损坏快照应使应用启动失败' }
# 启动日志应指向快照解析；同端口不应有本课程健康响应。
if ((Get-FileHash -Algorithm SHA256 -LiteralPath $original).Hash -ne $before) { throw '原快照不应改变' }
Copy-Item -LiteralPath ../java-snapshot-backup.json -Destination ../java-snapshot-work.json -Force
```

macOS / Linux：

```sh
original='../java-stage0-handoff-learner.v1.json'
test ! -e ../java-snapshot-backup.json && test ! -e ../java-snapshot-work.json || { echo '恢复练习副本已存在' >&2; exit 1; }
cp "$original" ../java-snapshot-backup.json
printf '{bad' > ../java-snapshot-work.json
java -Dlesson.stage0-handoff=../java-snapshot-work.json -jar target/java-http-service-basics-1.0.0.jar
# 预期非零；若在 set -e 脚本内做实验，显式检查这个预期失败再继续。
cmp "$original" ../java-snapshot-backup.json
cp ../java-snapshot-backup.json ../java-snapshot-work.json
```

现在用 `java -Dlesson.stage0-handoff=../java-snapshot-work.json -jar target/java-http-service-basics-1.0.0.jar` 启动恢复后的副本。GET /api/tasks 应读到原两条任务，原快照与备份仍逐字节一致。停止进程后只清理你创建的工作副本与备份，保留原快照及阶段1文本交接文件；重新构建可用 mvn clean 清理 target。不要对项目父目录做递归清理。
