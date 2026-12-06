# 在同一个 Git 仓库里逐课演进

第 00 课先建立 CLI 基线，第 01 课提供第一次替换命令。本文件用于第 02、03、04 课，从上一课已提交且已停止的版本继续。工作目录始终是练习仓库 java-task-foundations，参考 ZIP 解压为同级 java-http-service-source；不要在参考目录执行替换。

每次把 step 改为当前课号，只处理一课：02 有 2 项测试，03 有 3 项，04 有 15 项。所有检查点都是完整项目，不含未来测试。代码复制只是对齐起点；先读课文并查看 git diff，理解每个新文件，再自己实现扩展题。

Windows PowerShell：

```powershell
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$step = '02'
if ($step -notin @('02','03','04')) { throw '检查点只能是 02、03、04' }
$repo = (Get-Location).Path
if ((git rev-parse --show-toplevel).Trim().Replace('\','/') -ne $repo.Replace('\','/')) { throw '请回到练习仓库根目录' }
if (git status --porcelain) { throw '工作树有改动；先检查并提交' }
$checkpoint = Join-Path (Split-Path -Parent $repo) "java-http-service-source/checkpoints/$step"
if (-not (Test-Path -LiteralPath "$checkpoint/pom.xml")) { throw '缺少当前课检查点' }
git rm -r -- src pom.xml
Copy-Item -LiteralPath "$checkpoint/pom.xml" -Destination .
Copy-Item -LiteralPath "$checkpoint/src" -Destination . -Recurse
mvn -B -ntp clean verify
git add -- .
git diff --cached --check
git diff --cached --stat
git commit -m "stage 1 lesson $step"
```

macOS / Linux：

```sh
set -eu
step='02'
case "$step" in 02|03|04) ;; *) echo '检查点只能是 02、03、04' >&2; exit 1;; esac
repo="$(pwd)"
test "$(git rev-parse --show-toplevel)" = "$repo" || { echo '请回到练习仓库根目录' >&2; exit 1; }
test -z "$(git status --porcelain)" || { echo '工作树有改动；先检查并提交' >&2; exit 1; }
checkpoint="$(dirname "$repo")/java-http-service-source/checkpoints/$step"
test -f "$checkpoint/pom.xml" || { echo '缺少当前课检查点' >&2; exit 1; }
git rm -r -- src pom.xml
cp "$checkpoint/pom.xml" .
cp -R "$checkpoint/src" .
mvn -B -ntp clean verify
git add -- .
git diff --cached --check
git diff --cached --stat
git commit -m "stage 1 lesson $step"
```

删除的是本练习仓库 Git 已跟踪的 src 和 pom.xml，历史仍在；.git 保留，target 被忽略且由 clean 重建。没有通过测试时先停下，不提交失败版本。PowerShell 可在单次课程终端开头设 `$ErrorActionPreference='Stop'; $PSNativeCommandUseErrorActionPreference=$true`，让原生命令非零时停止；练习题明确预期失败时需临时关闭后者并检查退出码。

02：新增 DTO、严格 JSON、Unicode 与字节过滤器；03：只补 405/415 映射；04：增加领域任务与快照；05：按第五课复制根部 src/pom/exercises，最终版 17 项测试。TaskList 保持阶段 0 行为。`git show main:TaskList.java` 可以对照旧实现，`git log --oneline` 保留逐课历史。

每课 commit 前用 git diff --cached 阅读改动，不要将快照、个人配置或 target 加入代码历史。源码 ZIP 本身包含 checks 的完整目录，复制进入练习仓库时只取指定检查点，不把所有未来课节一次混入。
