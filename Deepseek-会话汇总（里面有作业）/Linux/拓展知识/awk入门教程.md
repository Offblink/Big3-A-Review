# awk入门教程

> 来源：DeepSeek（chat.deepseek.com）置顶会话  
> 会话 ID：`6bd19c2f-d0e4-437a-a2c1-edbbc70fb556` · 最后更新：2026-11-29 10:40  
> 原始链接：https://chat.deepseek.com/a/chat/s/6bd19c2f-d0e4-437a-a2c1-edbbc70fb556

---

## 第 1 轮

**我**

教我用一下awk

**DeepSeek**

<details><summary>思考过程</summary>

用户想学习awk的使用。我应该用中文,给出系统性的教程,从基础到进阶,配实例。让我组织一个清晰的结构。

awk是文本处理三剑客之一,核心模式是 `pattern { action }`。

我应该覆盖:
1. 基本概念和工作原理(记录、字段)
2. 基本语法和常用变量
3. 常用内置变量
4. 模式匹配
5. 常用函数
6. 实战例子
7. 一些进阶技巧

用markdown格式,代码块,表格。保持实用,例子要贴近真实场景。注意不要太冗长但要全面。

让我写一个好教程。

</details>

# awk 入门到实用

## 一、awk 是什么

awk 是一门**面向行的文本处理语言**,基本模型是:

```
awk 'pattern { action }' file
```

- 逐行读取文件(默认按换行符切分成"记录")
- 每行再按分隔符切成若干"字段"(默认空格/Tab)
- 对匹配 `pattern` 的行执行 `action`

三个常用实现:`awk`(原版)、`mawk`(快)、`gawk`(GNU 版,功能最全,推荐)。下文以 gawk 为准,大部分语法通用。

---

## 二、最小可用示例

```bash
# 打印每行第一个字段
awk '{ print $1 }' file.txt

# 打印整行(等价于 cat)
awk '{ print }' file.txt

# 打印行号 + 整行
awk '{ print NR, $0 }' file.txt

# 打印最后一列
awk '{ print $NF }' file.txt
```

`$0` = 整行,`$1` = 第 1 列,`$NF` = 最后一列,`$(NF-1)` = 倒数第二列。

---

## 三、核心变量

| 变量 | 含义 |
|------|------|
| `$0` | 当前整行 |
| `$1..$n` | 第 n 个字段 |
| `NF` | 当前行字段数 |
| `NR` | 当前行号(跨文件累计) |
| `FNR` | 当前文件内的行号 |
| `FS` | 输入字段分隔符(默认空格) |
| `OFS` | 输出字段分隔符(默认空格) |
| `RS` | 输入记录分隔符(默认换行) |
| `ORS` | 输出记录分隔符 |
| `FILENAME` | 当前文件名 |

**常用设置方式:**

```bash
# -F 指定输入分隔符
awk -F: '{ print $1 }' /etc/passwd
awk -F'\t' '{ print $2 }' file.tsv

# -v 传入变量
awk -v threshold=100 '$3 > threshold { print }' data.txt

# 在 BEGIN 里设置
awk 'BEGIN{ FS=","; OFS="|" } { print $1, $2 }' file.csv
```

---

## 四、模式(pattern)的几种写法

```bash
# 1. 正则匹配整行
awk '/error/' log.txt

# 2. 取反
awk '!/error/' log.txt

# 3. 字段匹配
awk -F: '$1 ~ /root/' /etc/passwd
awk -F: '$1 !~ /root/' /etc/passwd

# 4. 数值/字符串比较
awk '$3 > 100' data.txt
awk '$2 == "OK"' data.txt

# 5. 组合条件
awk '$3 > 100 && $4 == "active"' data.txt
awk '/error/ || /warning/' log.txt

# 6. 行号范围
awk 'NR>=10 && NR<=20' file.txt      # 10~20 行
awk 'NR==1, NR==5' file.txt          # 1~5 行

# 7. 正则区间
awk '/START/, /END/' file.txt        # 从 START 行到 END 行

# 8. BEGIN / END 块
awk 'BEGIN{ print "开始" } { print } END{ print "结束" }' file.txt
```

---

## 五、动作(action)常用写法

```bash
# 多语句用分号分隔
awk '{ sum += $1; count++ } END { print sum, count }' nums.txt

# if / else
awk '{ if ($3 > 60) print $1, "及格"; else print $1, "不及格" }' scores.txt

# 三元表达式
awk '{ print ($1 > 0 ? "正" : "非正") }' nums.txt

# while / for
awk '{ for (i=1; i<=NF; i++) print $i }' file.txt
```

---

## 六、常用内置函数

**字符串:**

```bash
length($0)              # 行长
length($1)              # 字段长
toupper($1), tolower($1)
substr($0, 3, 5)        # 从第3位起取5个字符
index($0, "abc")        # 子串首次位置,没找到返回 0
split($0, arr, ",")     # 按分隔符拆分到数组 arr,返回元素数
sub(/pat/, "repl", $0)  # 替换第一次匹配
gsub(/pat/, "repl", $0) # 替换全部匹配
sprintf("%d-%s", $1, $2) # 格式化
```

**数值:**

```bash
int(x), sqrt(x), exp(x), log(x), sin(x), cos(x)
rand(), srand()
```

**统计类实战:**

```bash
# 求和、平均、最大值
awk '{ s += $2; if ($2 > max) max = $2 } END { print s, s/NR, max }' data.txt

# 计数
awk '{ count[$1]++ } END { for (k in count) print k, count[k] }' file.txt
```

注意:`$2` 是字符串,做数值运算时 awk 会自动转换,但比较时用 `$2+0` 更稳妥。

---

## 七、数组与去重/分组统计

```bash
# 按某列去重(保持原顺序)
awk '!seen[$0]++' file.txt

# 按 IP 统计访问次数并排序
awk '{ ip[$1]++ } END { for (i in ip) print ip[i], i }' access.log | sort -rn

# 按月份汇总金额
awk '{ sum[$2] += $3 } END { for (m in sum) print m, sum[m] }' bills.txt
```

`!seen[$0]++`:先判断 `seen[$0]` 是否为 0,是则取反为真 → 打印;同时后置 `++` 让它变 1。

---

## 八、字段操作(改列、增列)

```bash
# 给每行加一列(OFS 控制分隔符)
awk 'BEGIN{OFS="\t"} { $5 = "new"; print }' file.txt

# 删除第 3 列
awk '{$3=""; print}' file.txt

# 交换前两列
awk '{ t=$1; $1=$2; $2=t; print }' file.txt
```

修改字段后 `$0` 会自动用 `OFS` 重新拼接,这是 awk 的一个便利点。

---

## 九、`printf` 格式化输出

```bash
awk '{ printf "%-10s %5d\n", $1, $2 }' data.txt
```

常用格式:`%s` 字符串、`%d` 整数、`%f` 浮点、`%.2f` 两位小数、`%-10s` 左对齐宽度 10。

---

## 十、真实场景小抄

```bash
# 1. 看某进程占用的内存(MB)
ps aux | grep java | awk '{ printf "%.1f MB\n", $6/1024 }'

# 2. 统计日志里的状态码分布
awk '{ code[$9]++ } END { for (c in code) print c, code[c] }' access.log

# 3. 找出访问量前 10 的 IP
awk '{ ip[$1]++ } END { for (i in ip) print ip[i], i }' access.log | sort -rn | head

# 4. CSV 中金额 > 1000 的行,输出第1列和第3列
awk -F, 'NR>1 && $3+0 > 1000 { print $1, $3 }' sales.csv

# 5. 合并两个文件的相同 key(用 NR==FNR 区分文件)
awk 'NR==FNR { map[$1]=$2; next } $1 in map { print $0, map[$1] }' a.txt b.txt

# 6. 每 3 行拼成一行
awk 'NR%3==1 { a=$0; next } NR%3==2 { b=$0; next } { print a, b, $0 }' file.txt

# 7. 打印最长的一行
awk 'length > max { max = length; line = $0 } END { print line }' file.txt

# 8. 去重并计数
awk '{ c[$0]++ } END { for (k in c) print c[k], k }' file.txt
```

**`NR==FNR` 技巧讲解:** 第一个文件读完后 `FNR` 会归零,所以 `NR==FNR` 只对第一个文件成立,`next` 跳过后续处理,专门用来"先读入映射表"。

---

## 十一、调试与易错点

1. **引号**:单引号包裹程序,里面用双引号包字符串;shell 变量要用 `-v` 传入,不要用单引号内 `$var`。
2. **`$1+0`**:比较数值时用 `$1+0` 强制转数字,避免 "10" < "9"(字符串比较)。
3. **`FS` 支持正则**,`-F'[,;:]'` 可以多分隔符。
4. **`$0` 重新拼装**:一旦赋值 `$n`,`OFS` 生效,想保留原样要用 `print` 前先处理。
5. **`sub/gsub` 第三参省略时默认改 `$0`**。
6. 程序较长建议写成文件 `prog.awk`,用 `awk -f prog.awk file` 执行。

---

## 十二、学习路线建议

1. 先把 `print $n`、`NR/NF`、`-F`、`BEGIN/END` 练熟 —— 能覆盖 70% 需求。
2. 掌握 `$1 ~ /regex/` 和条件组合。
3. 学会数组计数 + `END` 里遍历 —— 这就是 awk 最强的地方。
4. 结合 `sort / uniq / head / xargs` 组管道。
5. 进阶再看 `gawk` 的 `PROCINFO`、`match()` 捕获组、多维数组(`a[i][j]`)。

需要我针对某个具体场景(比如日志分析、CSV 处理、和 sed 对比)再展开讲讲吗?

## 第 2 轮

**我**

那个|管道呢

**DeepSeek**

<details><summary>思考过程</summary>

用户问的是管道 `|`。在 awk 语境下有两个相关东西:shell 管道,以及 awk 内部的管道(`print | "cmd"`、`cmd | getline`)。用户说"那个|管道呢",很可能是看到我上文示例里用了大量 `| sort -rn` 这类 shell 管道,想搞明白它。也可能是问 awk 内部的管道。两个都讲一下,重点讲 shell 管道(因为示例里频繁出现),再补充 awk 内部管道。

保持实用风格,和上一条回复格式一致。

</details>

# 管道 `|` 详解

管道在 awk 语境里其实有**两个完全不同的东西**,很多人会混淆,分开讲:

---

## 一、Shell 管道(命令行里的 `|`)

这是你在我上面示例里看到的 `| sort -rn`、`| head` 那种。

### 1. 本质

把**前一个命令的标准输出**接到**后一个命令的标准输入**。

```
命令A | 命令B | 命令C
```

数据像水流一样,从左往右一条线走。每一段都独立进程,同时运行(不是串行跑完再传)。

### 2. awk 在管道里的位置

awk 只是管道中的一环,它**不关心数据从哪来、到哪去**:

```bash
# awk 作为"消费者":前面的输出喂给 awk
ps aux | awk '{ print $1 }'

# awk 作为"生产者":awk 的输出喂给后面
awk '{ print $1 }' file.txt | sort | uniq -c

# awk 在中间
cat access.log | awk '{ ip[$1]++ } END{ for(i in ip) print i, ip[i] }' | sort -k2 -rn | head
```

**关键点:** awk 默认读 `stdin`,所以 `file` 参数可以省略:

```bash
awk '{ print $1 }' file.txt      # 读文件
cat file.txt | awk '{ print $1 }'  # 读管道(等价,但多一个 cat 进程,不推荐)
```

`cat file | awk ...` 这种写法叫 **UUOC(无用的 cat)**,直接用 `awk ... file` 就行。只有当前面本身是别的命令输出时才需要管道。

### 3. 常见"awk 后接谁"

| 后接命令 | 作用 | 例子 |
|---------|------|------|
| `sort` | 排序 | `... \| sort -k2 -rn` |
| `uniq -c` | 相邻去重计数 | `... \| sort \| uniq -c` |
| `head / tail` | 取头/尾 | `... \| head -n 20` |
| `wc -l` | 数行 | `... \| wc -l` |
| `column -t` | 对齐成表格 | `... \| column -t` |
| `less` | 分页看 | `... \| less` |
| `xargs` | 转成参数 | `... \| xargs rm` |

注意 `uniq` 只去**相邻**重复,所以 `uniq` 前必须先 `sort`。

### 4. 完整实战:日志 Top 10 IP

```bash
awk '{ ip[$1]++ } END { for (i in ip) print ip[i], i }' access.log \
  | sort -rn \
  | head -n 10
```

拆解:

1. awk:统计每个 IP 出现次数,输出 `次数 IP`
2. sort -rn:按数字倒序
3. head:取前 10

awk 负责"分组聚合",管道后面的工具负责"排序/截断",各司其职。

### 5. 管道里的退出码与 `set -o pipefail`

管道默认只看**最后一个命令**的退出码:

```bash
false | true; echo $?   # 输出 0,因为 true 成功了
```

脚本里想捕捉中间环节失败,加:

```bash
set -o pipefail
false | true; echo $?   # 输出 1
```

### 6. 管道 vs 重定向,别搞混

| 符号 | 方向 | 含义 |
|------|------|------|
| `\|` | 进程→进程 | 前一个的输出给后一个当输入 |
| `>` | →文件 | 覆盖写文件 |
| `>>` | →文件 | 追加写文件 |
| `<` | 文件→ | 文件内容作为输入 |
| `2>` | stderr→文件 | 错误输出重定向 |
| `2>&1` | stderr→stdout | 合并错误到标准输出 |

```bash
# 管道 + 重定向组合:结果存文件
awk '{ print $1 }' file.txt | sort -u > result.txt

# 只把错误丢掉,stdout 继续走管道
somecmd 2>/dev/null | awk '{ print $1 }'

# 屏幕和文件都看(tee)
awk '{ print $1 }' file.txt | tee out.txt | wc -l
```

---

## 二、awk **内部**的管道

这是 awk 语言自己的特性,写在**单引号程序内部**,和 shell 管道长得像但含义不同。

### 1. `print | "命令"` —— 往外部命令写

```bash
awk '{ print $1 | "sort" }' file.txt
```

意思是:awk 的每一行输出,通过管道发给外部 `sort` 进程的标准输入。awk 会启动一个 `sort` 子进程并保持打开,直到 `END` 或 `close()`。

⚠️ **易错点:** 上面这个写法 `sort` 是流式处理的,但 awk 关闭管道时 `sort` 才输出结果。想真正用它的结果,通常要配合 `close()`:

```bash
awk 'END { close("sort") } { print $1 | "sort" }' file.txt
```

但实际上这种"awk 内部调 sort"极其少见,**90% 场景直接用 shell 管道更简单**:

```bash
awk '{ print $1 }' file.txt | sort    # 推荐
```

### 2. `"命令" | getline` —— 从外部命令读

这是内部管道真正有用的场景:在 awk 处理每行时,去调用别的命令并读它的输出。

```bash
# 用 external 命令检查每个 IP 是否能 ping 通
awk '{ cmd = "ping -c1 -W1 " $1; cmd | getline res; close(cmd); print $1, (res ? "UP" : "DOWN") }' ips.txt
```

要点:

- `cmd | getline var`:执行 `cmd`,把输出第一行存进 `var`
- 必须 `close(cmd)` 否则同一命令只会执行一次(管道保持打开,后续 getline 读到 EOF)
- 返回值 1 表示读到了,0 表示到末尾,-1 出错
- 这个写法**慢**(每个 IP 起一个进程),大批量慎用,能用 awk 内置函数解决的别外调

### 3. 为什么内部管道少用

| 需求 | 推荐做法 |
|------|---------|
| 结果排序 | shell 管道 `awk ... \| sort` |
| 结果去重 | `awk '!seen[$0]++'` 内置 |
| 调外部命令 | 优先 shell 管道,内部 `\| getline` 仅当确实要在 awk 逻辑里用到结果 |

内部管道主要解决"awk 循环中需要逐条调用外部命令并拿返回值"的情况,普通文本处理用不上。

---

## 三、一张图记住

```
文件/命令输出 ──→ awk 处理 ──→ 后续命令
      ↑                        ↑
   可以用 < 重定向           用 | 接下一个
   或前一个命令 | 进来

awk '...' file       ← awk 读文件
cat x | awk '...'    ← awk 读管道(shell 管道)
awk '...' x | sort   ← awk 输出进管道(shell 管道)

awk '{ print $1 | "sort" }'  ← awk 语言内部的管道(少见)
awk '{ "cmd" | getline x }'  ← awk 内部从命令读(特定场景)
```

---

## 四、练习一下

```bash
# 1. 统计当前目录各扩展名文件数,倒序
ls | awk -F. 'NF>1{ print $NF }' | sort | uniq -c | sort -rn

# 2. 找出占用内存前 5 的进程
ps aux | awk 'NR>1{ print $6, $11 }' | sort -rn | head -5

# 3. 看磁盘哪个目录最大(top 5)
du -sh * 2>/dev/null | sort -rh | head -5

# 4. 日志中 5xx 错误按小时统计
awk '$9 ~ /^5/ { h=substr($4,2,14); c[h]++ } END{ for(k in c) print k, c[k] }' access.log | sort
```

要不要再讲讲 `awk` 和 `sed`、`xargs` 怎么组管道,或者写一个完整的日志分析脚本?

