# A2 可能扣分点检查清单

更新时间：2026-12-05  
代码版本：`main` 分支，`synchronized` 并发计数版本  
代码规模：15 个类，1,728 行（精简前 3,122 行）

## 结论

| 项目 | 结论 |
| --- | --- |
| 能否运行 | 可以。JDK 17 release 模式编译 0 警告，完整运行 exit code 0 |
| 八部分功能 | 每一部分都有对应实现和演示输出 |
| 是否“完全符合” | 功能层面符合；提交合规层面还有未完成项，见下表 |

## 高风险项（最可能影响成绩）

| 风险 | 现状 | 怎么处理 |
| --- | --- | --- |
| GenAI 条款 | A2 是 Level 2，brief 明确说不允许用 GenAI 写 solution code 或 comments；这份代码是 AI 生成/整理的 | 必须按课程规则处理并如实声明；如果该用法不被允许，不能原样作为原创提交 |
| GitHub 提交周期 | 只有 2026-12-03 和 12-05 的 6 个提交，没有覆盖整个作业周期 | 不能伪造过去日期；后续每天真实提交。老师如果重点看过程，这一项会扣分 |
| WakaTime | `--today` 显示 0 秒，今天没有真实编辑器心跳 | 打开整个 A2 文件夹，用 VS Code 实际编辑/运行，再导出报告；不能补造 |
| 视频 | 尚未录制 | 按 `docs/VIDEO-PLAN.md` 录 5 分钟，覆盖四个支柱和 collections |
| GenAI 声明 | 尚未填写 | 必须与实际情况一致 |
| 协作者 | 仓库目前只有你自己；A1 也没有已邀请的导师账号 | 在 GitHub Settings → Collaborators 邀请 tutor 和 unit assessor |

## 中风险项（老师可能追问）

| 风险 | 现状/说明 | 建议 |
| --- | --- | --- |
| 是否只用了课程教过的内容 | 用了 `ExecutorService`、`synchronized`、try-with-resources、`LinkedHashMap`、`Comparable/Comparator` | `AtomicInteger` 已换成更基础的 `synchronized`；其余按 Module 3–6 一般都会覆盖，最好对照课件确认 |
| Part 8 共享变量 | `ThemePark.addServedVisitors` 是 `synchronized`，普通 `int` 不会丢更新 | 视频里要能解释“两个线程同时读-改-写会丢更新，synchronized 让这一步互斥” |
| 没有日志的恢复方法 | `Attraction.restore*`、`setCyclesRun`、`ThemePark.restoreAttraction` 故意静默，避免加载时刷屏 | 如果老师严格要求“每个改变状态的方法都打印”，可以把这些改成加载完成后统一摘要；当前加载会打印恢复摘要 |
| 备份范围 | 只备份 attractions、operator、queue、history；不备份 toilet 和 inspection 记录 | brief 的 Part 7 只要求 attractions/operator/queue/history，这一点有 README 说明 |
| 单日模型 | 没有日期、开放时间 | brief 明说模型是单日运营，符合要求 |
| 代码风格 | 一行式 Javadoc，注释比原版少很多 | 已针对“太长太冗杂”精简；如果老师仍要求更多 Javadoc，可以只补 public 方法，不恢复大段说明 |

## 八部分对照

| Part | 代码/演示证据 | 状态 |
| --- | --- | --- |
| 1 人物 | `Person`、`Visitor`、`Staff`；年龄排序、equals/hashCode、非法 ID/年龄、默认票种 | 通过 |
| 2 景点与检查 | `Attraction`、`Ride`、`Show`、`Toilet`、`Inspectable`、`InspectionLog`；operator 分配/移除；检查时关闭 | 通过 |
| 3 等待队列 | `Queue<Visitor>` + `LinkedList`；入队、出队、按到达顺序显示、空队列/null 处理 | 通过 |
| 4 访问历史 | `ArrayList`；记录、contains、计数、服务顺序/年龄/姓名+年龄三种显示 | 通过 |
| 5 运营 | 模板方法 `runCycle`；ride 无 operator/空队列/检查中拒绝；show 空场也计 cycle；容量和 cycle 数 | 通过 |
| 6 公园管理 | `LinkedHashMap` 按 ID 查找；每景点 seat 数；`HashSet` distinct 游客 | 通过 |
| 7 备份恢复 | 文本文件、try-with-resources、缺失/损坏文件继续、恢复后 operator/queue/history/cycle 全 MATCH | 通过 |
| 8 并发 | 固定线程池 + `invokeAll` + `synchronized` 总数；ride 7 + show 5 = 12 | 通过 |

## 运行验证记录

- `javac --release 17 -encoding UTF-8 -Xlint:all`：0 警告
- `java AssignmentTwo`：exit code 0，314 行输出
- Part 7：`all details match=true`
- 损坏文件：保留 1 个有效景点，4 条警告，程序继续
- Part 8：`expected=12, actual=12, match=true`
- zip 解压后重新编译运行：通过

## 提交前优先级

1. 处理 GenAI 声明与课程允许范围（这是合规问题，不是代码问题）
2. 录视频并放链接
3. 用 VS Code 实际编辑并导出 WakaTime 报告
4. 邀请 tutor / unit assessor
5. 在 MySCU comments 填 GitHub、视频、GenAI 声明
6. 继续做真实提交，不要补造日期

## 不建议做的事

- 不要用 `git commit --date` 回填历史日期
- 不要伪造 WakaTime 时长
- 不要在 GenAI 声明里写“没有使用 GenAI”而实际使用了
- 不要把 `out/`、`data/` 或 `.git/` 打进提交 zip
