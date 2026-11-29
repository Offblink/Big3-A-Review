# 作业调度算法计算-OS

> 来源：DeepSeek（chat.deepseek.com）置顶会话  
> 会话 ID：`e90967b9-89bd-4151-b8e0-c1b5b0d2bbb3` · 最后更新：2026-11-29 10:46  
> 原始链接：https://chat.deepseek.com/a/chat/s/e90967b9-89bd-4151-b8e0-c1b5b0d2bbb3

---

## 第 1 轮

**我**

![deepseek-1792638869715_3613455092634383245.webp](../images/作业调度算法计算-OS-1.webp)

**DeepSeek**

<details><summary>思考过程</summary>

1.  **Analyze the Request**:
    *   **Image**: A photo of a textbook problem.
    *   **Problem Text**:
        *   "4.10 假设有 4 道作业，它们的提交时刻及执行时间由表 4.1 给出。" (Assume there are 4 jobs, their submission times and execution times are given in Table 4.1.)
        *   Table 4.1 columns: 作业号 (Job Number), 提交时刻/hh:mm (Submission Time), 执行时间/h (Execution Time).
        *   Data:
            *   Job 1: 10:00, 2h
            *   Job 2: 10:20, 1h
            *   Job 3: 10:40, 0.5h
            *   Job 4: 10:50, 0.3h
        *   Question: "计算在单道程序环境下采用先来先服务调度算法和最短作业优先调度算法时的平均周转时间和平均带权周转时间，并指出它们的调度顺序。" (Calculate the average turnaround time and average weighted turnaround time under a single-programming environment using the First-Come First-Served (FCFS) scheduling algorithm and the Shortest Job First (SJF) scheduling algorithm, and indicate their scheduling orders.)

2.  **Deconstruct the Problem**:
    *   **Environment**: Single-programming (单道程序环境). This means only one job can run at a time. No preemption unless stated otherwise, but these algorithms typically don't preempt in this context. CPU is dedicated to one job until it finishes.
    *   **Metrics**:
        *   Turnaround Time (周转时间) = Completion Time (完成时间) - Submission Time (提交时刻).
        *   Weighted Turnaround Time (带权周转时间) = Turnaround Time / Execution Time.
        *   Average Turnaround Time = Sum of Turnaround Times / Number of Jobs.
        *   Average Weighted Turnaround Time = Sum of Weighted Turnaround Times / Number of Jobs.
    *   **Algorithms**:
        1.  **FCFS (First-Come First-Served)**: Jobs are executed in the order they arrive.
        2.  **SJF (Shortest Job First)**: Among the jobs that have arrived and are waiting, the one with the shortest execution time is chosen next. *Note: Since it's a single-programming environment, non-preemptive SJF is usually implied unless "SRTF" (Shortest Remaining Time First) is specifically mentioned. I will assume non-preemptive SJF.*

3.  **Step-by-Step Calculation - FCFS**:
    *   **Job 1**: Arrives at 10:00. Executes for 2h.
        *   Starts at 10:00.
        *   Finishes at 10:00 + 2h = 12:00.
        *   Turnaround = 12:00 - 10:00 = 2h.
        *   Weighted Turnaround = 2 / 2 = 1.
    *   **Job 2**: Arrives at 10:20. Job 1 is still running. Waits until 12:00. Executes for 1h.
        *   Starts at 12:00.
        *   Finishes at 12:00 + 1h = 13:00.
        *   Turnaround = 13:00 - 10:20 = 2h 40m = 2.67h (or 8/3 h).
        *   Weighted Turnaround = (8/3) / 1 = 8/3 ≈ 2.67.
    *   **Job 3**: Arrives at 10:40. Waits until 13:00. Executes for 0.5h.
        *   Starts at 13:00.
        *   Finishes at 13:00 + 0.5h = 13:30.
        *   Turnaround = 13:30 - 10:40 = 2h 50m = 2.83h (or 17/6 h).
        *   Weighted Turnaround = (17/6) / 0.5 = 17/3 ≈ 5.67.
    *   **Job 4**: Arrives at 10:50. Waits until 13:30. Executes for 0.3h (18 mins).
        *   Starts at 13:30.
        *   Finishes at 13:30 + 0.3h = 13:48.
        *   Turnaround = 13:48 - 10:50 = 2h 58m = 2.966h. Let's use decimals or fractions. 2h + 58/60h = 2 + 29/30 = 89/30 h ≈ 2.97h.
        *   Weighted Turnaround = (89/30) / 0.3 = (89/30) / (3/10) = 89/9 ≈ 9.89.
    *   *Self-Correction/Check with decimals*:
        *   Job 1: Arr=10.0, Exec=2.0. Start=10.0, End=12.0. TAT=2.0, WTAT=1.0.
        *   Job 2: Arr=10.333 (10:20), Exec=1.0. Start=12.0, End=13.0. TAT=13.0-10.333=2.667 (or 2h40m = 2 + 2/3 = 8/3). WTAT = (8/3)/1 = 8/3 ≈ 2.667.
        *   Job 3: Arr=10.667 (10:40), Exec=0.5. Start=13.0, End=13.5. TAT=13.5-10.667=2.833 (or 2h50m = 2 + 5/6 = 17/6). WTAT = (17/6)/0.5 = 17/3 ≈ 5.667.
        *   Job 4: Arr=10.833 (10:50), Exec=0.3. Start=13.5, End=13.8 (13:48). TAT=13.8-10.833=2.967 (or 2h58m = 2 + 58/60 = 178/60 = 89/30). WTAT = (89/30)/0.3 = 89/9 ≈ 9.889.
    *   *Sums (FCFS)*:
        *   Total TAT = 2 + 8/3 + 17/6 + 89/30 = 60/30 + 80/30 + 85/30 + 89/30 = 314/30 = 10.467h.
            *   Average TAT = (314/30) / 4 = 314/120 = 157/60 ≈ 2.617h. Let's re-verify.
            *   Job 1: 2.0
            *   Job 2: 2 + 40/60 = 2.667
            *   Job 3: 2 + 50/60 = 2.833
            *   Job 4: 2 + 58/60 = 2.967
            *   Sum = 10.467. Avg = 2.617h.
        *   Total WTAT = 1 + 8/3 + 17/3 + 89/9 = 9/9 + 24/9 + 51/9 + 89/9 = 173/9 ≈ 19.222.
            *   Average WTAT = (173/9) / 4 = 173/36 ≈ 4.806.
    *   *Let's stick to minutes for intermediate steps to avoid precision errors*.
        *   Base time: 10:00 (T=0 mins).
        *   Job 1: Arr=0, Exec=120. Start=0, End=120. TAT=120m, WTAT=120/120=1.
        *   Job 2: Arr=20, Exec=60. Start=120, End=180. TAT=180-20=160m. WTAT=160/60=8/3 ≈ 2.67.
        *   Job 3: Arr=40, Exec=30. Start=180, End=210. TAT=210-40=170m. WTAT=170/30=17/3 ≈ 5.67.
        *   Job 4: Arr=50, Exec=18. Start=210, End=228. TAT=228-50=178m. WTAT=178/18=89/9 ≈ 9.89.
        *   Sum TAT = 120 + 160 + 170 + 178 = 628 mins = 10.467 hours.
        *   Avg TAT = 628 / 4 = 157 mins = 2.617 hours.
        *   Sum WTAT = 1 + 8/3 + 17/3 + 89/9 = 9/9 + 24/9 + 51/9 + 89/9 = 173/9.
        *   Avg WTAT = 173/36 ≈ 4.8055.
        *   Scheduling order: 1 -> 2 -> 3 -> 4.

4.  **Step-by-Step Calculation - SJF (Non-preemptive)**:
    *   At T=0 (10:00): Only Job 1 is available. It must run.
        *   Job 1: Starts at 0, finishes at 120.
    *   At T=120 (12:00): Jobs 2, 3, and 4 have arrived.
        *   Job 2: Exec=60m (1h).
        *   Job 3: Exec=30m (0.5h).
        *   Job 4: Exec=18m (0.3h).
        *   Shortest is Job 4. So, Job 4 runs next.
    *   Job 4: Starts at 120, finishes at 120 + 18 = 138.
        *   TAT = 138 - 50 = 88 mins.
        *   WTAT = 88 / 18 = 44/9 ≈ 4.89.
    *   At T=138: Remaining jobs are 2 and 3.
        *   Job 3 is shorter (30m) than Job 2 (60m). So, Job 3 runs next.
    *   Job 3: Starts at 138, finishes at 138 + 30 = 168.
        *   TAT = 168 - 40 = 128 mins.
        *   WTAT = 128 / 30 = 64/15 ≈ 4.27.
    *   At T=168: Job 2 runs.
    *   Job 2: Starts at 168, finishes at 168 + 60 = 228.
        *   TAT = 228 - 20 = 208 mins.
        *   WTAT = 208 / 60 = 52/15 ≈ 3.47.
    *   *Sums (SJF)*:
        *   Total TAT = 120 (Job 1) + 88 (Job 4) + 128 (Job 3) + 208 (Job 2) = 544 mins = 9.067 hours.
        *   Average TAT = 544 / 4 = 136 mins = 2.267 hours.
        *   Total WTAT = 1 (Job 1) + 44/9 (Job 4) + 64/15 (Job 3) + 52/15 (Job 2)
            *   = 45/45 + 220/45 + 192/45 + 156/45 = 613/45 ≈ 13.622.
        *   Average WTAT = (613/45) / 4 = 613/180 ≈ 3.406.
    *   *Let's re-verify the math*.
        *   Job 1: TAT=120, WTAT=1.
        *   Job 4: TAT=88, WTAT=88/18 = 44/9.
        *   Job 3: TAT=128, WTAT=128/30 = 64/15.
        *   Job 2: TAT=208, WTAT=208/60 = 52/15.
        *   Sum TAT = 120 + 88 + 128 + 208 = 544. Avg TAT = 544 / 4 = 136 mins = 2.267h. (Correct)
        *   Sum WTAT = 1 + 4.888 + 4.266 + 3.466 = 13.62.
        *   Fraction check: 1 + 44/9 + 64/15 + 52/15 = 1 + 44/9 + 116/15 = 45/45 + 220/45 + 348/45 = 613/45.
        *   Avg WTAT = (613/45) / 4 = 613/180 ≈ 3.405. (Correct)
        *   Scheduling order: 1 -> 4 -> 3 -> 2.

5.  **Format the Output**:
    *   Present the solution clearly.
    *   State the formulas for Turnaround Time (周转时间) and Weighted Turnaround Time (带权周转时间).
    *   Create tables for both algorithms to show the calculation steps clearly. This is standard practice for OS scheduling problems.
    *   **FCFS Section**:
        *   Order: 1 -> 2 -> 3 -> 4.
        *   Table showing: Job, Arrival, Execution, Start, Finish, Turnaround, Weighted Turnaround.
        *   Calculations for averages.
    *   **SJF Section**:
        *   Order: 1 -> 4 -> 3 -> 2.
        *   Table showing: Job, Arrival, Execution, Start, Finish, Turnaround, Weighted Turnaround.
        *   Calculations for averages.
    *   Double check units (hours vs minutes). The problem gives time in hh:mm and execution in hours. It's usually safest to convert everything to a common unit (e.g., minutes) or keep it in hours with decimals/fractions. I will provide both hours (with fractions/decimals) and perhaps minutes to be absolutely clear. Let's stick to hours as requested by the column header, but use fractions or 2 decimal places to be precise.
        *   Job 1: 2h.
        *   Job 2: 1h.
        *   Job 3: 0.5h.
        *   Job 4: 0.3h.
        *   Time diffs:
            *   10:20 - 10:00 = 20 mins = 1/3 h ≈ 0.33 h.
            *   10:40 - 10:00 = 40 mins = 2/3 h ≈ 0.67 h.
            *   10:50 - 10:00 = 50 mins = 5/6 h ≈ 0.83 h.
        *   Let's use a base time of 10:00 = 0.
        *   Calculations in hours:
            *   Arrivals: J1=0, J2=1/3, J3=2/3, J4=5/6.
            *   FCFS:
                *   J1: Start=0, End=2. TAT=2. WTAT=2/2=1.
                *   J2: Start=2, End=3. TAT=3 - 1/3 = 8/3 ≈ 2.67. WTAT=(8/3)/1 = 8/3.
                *   J3: Start=3, End=3.5. TAT=3.5 - 2/3 = 7/2 - 2/3 = 17/6 ≈ 2.83. WTAT=(17/6)/0.5 = 17/3 ≈ 5.67.
                *   J4: Start=3.5, End=3.8. TAT=3.8 - 5/6 = 19/5 - 5/6 = (114-25)/30 = 89/30 ≈ 2.97. WTAT=(89/30)/0.3 = (89/30)/(3/10) = 89/9 ≈ 9.89.
                *   Avg TAT = (2 + 8/3 + 17/6 + 89/30) / 4 = (60+80+85+89)/120 = 314/120 = 157/60 ≈ 2.62 h.
                *   Avg WTAT = (1 + 8/3 + 17/3 + 89/9) / 4 = (9+24+51+89)/36 = 173/36 ≈ 4.81 h.
            *   SJF:
                *   J1: Start=0, End=2. TAT=2. WTAT=1.
                *   At t=2, jobs 2,3,4 available. Exec times: 1, 0.5, 0.3. Order: 4, 3, 2.
                *   J4: Start=2, End=2.3. TAT=2.3 - 5/6 = 23/10 - 5/6 = (69-25)/30 = 44/30 = 22/15 ≈ 1.47. WTAT=(22/15)/0.3 = (22/15)/(3/10) = 44/9 ≈ 4.89.
                *   J3: Start=2.3, End=2.8. TAT=2.8 - 2/3 = 14/5 - 2/3 = (42-10)/15 = 32/15 ≈ 2.13. WTAT=(32/15)/0.5 = 64/15 ≈ 4.27.
                *   J2: Start=2.8, End=3.8. TAT=3.8 - 1/3 = 19/5 - 1/3 = (57-5)/15 = 52/15 ≈ 3.47. WTAT=(52/15)/1 = 52/15 ≈ 3.47.
                *   Avg TAT = (2 + 22/15 + 32/15 + 52/15) / 4 = (30 + 106)/60 = 136/60 = 34/15 ≈ 2.27 h.
                *   Avg WTAT = (1 + 44/9 + 64/15 + 52/15) / 4 = (1 + 44/9 + 116/15)/4 = (45/45 + 220/45 + 348/45)/4 = (613/45)/4 = 613/180 ≈ 3.41 h.
    *   Let's present the table in a standard, easy-to-read format. I will use minutes for table entries to make it intuitive, then convert the final averages to hours as requested by the column header "执行时间/h". Actually, using decimal hours is probably fine. Let's do both or just keep it exact (fractions) and provide decimal approximations.
    *   Using minutes is very clear:
        *   Arrival: J1=0, J2=20, J3=40, J4=50.
        *   Exec: J1=120, J2=60, J3=30, J4=18.
    *   Let's re-run the calculations with minutes to guarantee no arithmetic errors.
        *   **FCFS**:
            *   J1: 0 -> 120. TAT=120. WTAT=120/120=1.
            *   J2: 120 -> 180. TAT=180-20=160. WTAT=160/60=8/3.
            *   J3: 180 -> 210. TAT=210-40=170. WTAT=170/30=17/3.
            *   J4: 210 -> 228. TAT=228-50=178. WTAT=178/18=89/9.
            *   Avg TAT = (120+160+170+178)/4 = 628/4 = 157 mins = 2.617 hours.
            *   Avg WTAT = (1 + 8/3 + 17/3 + 89/9)/4 = (9/9 + 24/9 + 51/9 + 89/9)/4 = (173/9)/4 = 173/36 ≈ 4.806.
        *   **SJF**:
            *   J1: 0 -> 120. TAT=120. WTAT=1.
            *   J4: 120 -> 138. TAT=138-50=88. WTAT=88/18=44/9.
            *   J3: 138 -> 168. TAT=168-40=128. WTAT=128/30=64/15.
            *   J2: 168 -> 228. TAT=228-20=208. WTAT=208/60=52/15.
            *   Avg TAT = (120+88+128+208)/4 = 544/4 = 136 mins = 2.267 hours.
            *   Avg WTAT = (1 + 44/9 + 64/15 + 52/15)/4 = (45/45 + 220/45 + 192/45 + 156/45)/4 = (613/45)/4 = 613/180 ≈ 3.406.
    *   The calculations are solid. I'll write them down clearly.

6.  **Structure the final response**:
    *   **Introduction**: Briefly define turnaround time and weighted turnaround time.
    *   **FCFS part**:
        *   State the scheduling order.
        *   Present the calculation table (using times like 10:00, or relative minutes/hours). I'll use relative time (0, 20, 40, 50 mins) for easier calculation, but display the final answers in hours as requested. I'll add a note explaining the conversion.
        *   Calculate average TAT and average WTAT.
    *   **SJF part**:
        *   State the scheduling order (non-preemptive is standard for this type of problem).
        *   Present the calculation table.
        *   Calculate average TAT and average WTAT.
    *   **Summary**: Conclude with a clear list of the requested values.

    *Self-Correction during drafting*: The prompt asks for average turnaround time in hours? The column says "执行时间/h". The time is "hh:mm". The result should ideally be in hours.
    Let's convert everything to hours from the start to match the unit.
    Arrival times:
    Job 1: 10:00 -> 0
    Job 2: 10:20 -> 1/3 h ≈ 0.333 h
    Job 3: 10:40 -> 2/3 h ≈ 0.667 h
    Job 4: 10:50 -> 5/6 h ≈ 0.833 h

    Execution times:
    Job 1: 2 h
    Job 2: 1 h
    Job 3: 0.5 h
    Job 4: 0.3 h

    Let's write out the tables with these exact values (using fractions for precision).

    **Table 1: FCFS**
    | Job | Arrival | Exec | Start | Finish | Turnaround | Weighted TAT |
    |---|---|---|---|---|---|---|
    | 1 | 0 | 2 | 0 | 2 | 2 | 1 |
    | 2 | 1/3 | 1 | 2 | 3 | 8/3 (2.67) | 8/3 (2.67) |
    | 3 | 2/3 | 0.5 | 3 | 3.5 | 17/6 (2.83) | 17/3 (5.67) |
    | 4 | 5/6 | 0.3 | 3.5 | 3.8 | 89/30 (2.97) | 89/9 (9.89) |
    *Check finish time of job 4*: 3.5 + 0.3 = 3.8 = 3 hours 48 mins. 10:00 + 3:48 = 13:48. Correct.
    *Check TAT of job 4*: 3.8 - 5/6 = 19/5 - 5/6 = (114-25)/30 = 89/30. Correct.
    *Check WTAT of job 4*: (89/30) / 0.3 = (89/30) / (3/10) = 89/9. Correct.

    Average Turnaround Time = (2 + 8/3 + 17/6 + 89/30) / 4 = 157/60 ≈ 2.62 h.
    Average Weighted Turnaround Time = (1 + 8/3 + 17/3 + 89/9) / 4 = 173/36 ≈ 4.81.

    **Table 2: SJF**
    | Job | Arrival | Exec | Start | Finish | Turnaround | Weighted TAT |
    |---|---|---|---|---|---|---|
    | 1 | 0 | 2 | 0 | 2 | 2 | 1 |
    | 4 | 5/6 | 0.3 | 2 | 2.3 | 22/15 (1.47)| 44/9 (4.89) |
    | 3 | 2/3 | 0.5 | 2.3 | 2.8 | 32/15 (2.13)| 64/15 (4.27) |
    | 2 | 1/3 | 1 | 2.8 | 3.8 | 52/15 (3.47)| 52/15 (3.47) |
    *Check finish time J4*: 2 + 0.3 = 2.3.
    *Check TAT J4*: 2.3 - 5/6 = 23/10 - 5/6 = (69-25)/30 = 44/30 = 22/15. Correct.
    *Check WTAT J4*: (22/15) / 0.3 = 44/9. Correct.
    *Check finish time J3*: 2.3 + 0.5 = 2.8.
    *Check TAT J3*: 2.8 - 2/3 = 14/5 - 2/3 = (42-10)/15 = 32/15. Correct.
    *Check WTAT J3*: (32/15) / 0.5 = 64/15. Correct.
    *Check finish time J2*: 2.8 + 1 = 3.8.
    *Check TAT J2*: 3.8 - 1/3 = 19/5 - 1/3 = (57-5)/15 = 52/15. Correct.
    *Check WTAT J2*: (52/15) / 1 = 52/15. Correct.

    Average Turnaround Time = (2 + 22/15 + 32/15 + 52/15) / 4 = (30+106)/60 = 136/60 = 34/15 ≈ 2.27 h.
    Average Weighted Turnaround Time = (1 + 44/9 + 64/15 + 52/15) / 4 = 613/180 ≈ 3.41.

    Both sets of calculations are perfectly aligned. I will present the final output using decimal hours for readability, but show the intermediate fractions to maintain precision. Providing the answer in minutes might be clearer for the user to follow, so I will add a note or a secondary table using minutes. Actually, presenting it in hours is fine, just use clear formatting.

    Let's double check if SJF should be preemptive (SRTF). Usually, textbook problems specifying "调度算法" without "抢占式" (preemptive) imply non-preemptive. If it were preemptive:
    *   T=0: J1 runs.
    *   T=1/3 (10:20): J2 arrives (1h). J1 has 5/3h left. J1 continues.
    *   T=2/3 (10:40): J3 arrives (0.5h). J1 has 4/3h left. J1 continues.
    *   T=5/6 (10:50): J4 arrives (0.3h). J1 has 7/6h (1.167h) left. J1 continues.
    *   T=2 (12:00): J1 finishes. Available: J2(1h), J3(0.5h), J4(0.3h).
    *   Shortest is J4. Runs.
    *   T=2.3: J4 finishes. Available: J2(1h), J3(0.5h).
    *   Shortest is J3. Runs.
    *   T=2.8: J3 finishes. Remaining: J2(1h).
    *   J2 runs. T=3.8: J2 finishes.
    The result is exactly the same because no new jobs arrive after T=5/6, and at T=2, the shortest remaining job is J4. The non-preemptive assumption holds and yields the same result here.

    I will write the final response clearly, step-by-step.
    - Definitions.
    - FCFS calculation and result.
    - SJF calculation and result.
    - Final summary.
    Ensure terms align with Chinese conventions:
    - 周转时间 = 完成时间 - 提交时刻
    - 带权周转时间 = 周转时间 / 执行时间
    - 先来先服务 (FCFS)
    - 最短作业优先 (SJF)

    All set.

</details>

这是一道典型的操作系统作业调度算法计算题。在单道程序环境下，作业是一个接一个串行执行的。

为了方便计算，我们先将所有时间统一转换为**小时（h）**，并设定 **10:00 为时间起点（t=0）**：
*   **作业1**：提交时刻 0，执行时间 2
*   **作业2**：提交时刻 20分钟 = \(1/3\) 小时，执行时间 1
*   **作业3**：提交时刻 40分钟 = \(2/3\) 小时，执行时间 0.5
*   **作业4**：提交时刻 50分钟 = \(5/6\) 小时，执行时间 0.3

计算公式：
*   **周转时间** = 完成时间 - 提交时刻
*   **带权周转时间** = 周转时间 ÷ 执行时间

---

### 一、 先来先服务调度算法（FCFS）
FCFS 算法按照作业提交的先后顺序进行调度。
**调度顺序：作业1 -> 作业2 -> 作业3 -> 作业4**

| 作业号 | 提交时刻 | 执行时间 | 开始时间 | 完成时间 | 周转时间 | 带权周转时间 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | 0 | 2 | 0 | 2 | 2 | 2 / 2 = 1 |
| 2 | 1/3 | 1 | 2 | 3 | 3 - 1/3 = 8/3 ≈ 2.67 | (8/3) / 1 = 8/3 ≈ 2.67 |
| 3 | 2/3 | 0.5 | 3 | 3.5 | 3.5 - 2/3 = 17/6 ≈ 2.83 | (17/6) / 0.5 = 17/3 ≈ 5.67 |
| 4 | 5/6 | 0.3 | 3.5 | 3.8 | 3.8 - 5/6 = 89/30 ≈ 2.97 | (89/30) / 0.3 = 89/9 ≈ 9.89 |

*   **平均周转时间** = \((2 + 8/3 + 17/6 + 89/30) / 4 = \frac{157}{60} \approx 2.62 \text{ 小时}\)
*   **平均带权周转时间** = \((1 + 8/3 + 17/3 + 89/9) / 4 = \frac{173}{36} \approx 4.81\)

---

### 二、 最短作业优先调度算法（SJF）
SJF 算法在每次调度时，从已经到达的作业中选择执行时间最短的作业（非抢占式）。
*   0 时刻：只有作业1到达，执行作业1。
*   2 时刻：作业1完成。此时作业2、3、4均已到达，执行时间分别为 1、0.5、0.3。最短的是作业4。
*   2.3 时刻：作业4完成。剩下作业2、3，执行时间分别为 1、0.5。最短的是作业3。
*   2.8 时刻：作业3完成。最后执行作业2。

**调度顺序：作业1 -> 作业4 -> 作业3 -> 作业2**

| 作业号 | 提交时刻 | 执行时间 | 开始时间 | 完成时间 | 周转时间 | 带权周转时间 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | 0 | 2 | 0 | 2 | 2 | 2 / 2 = 1 |
| 4 | 5/6 | 0.3 | 2 | 2.3 | 2.3 - 5/6 = 22/15 ≈ 1.47 | (22/15) / 0.3 = 44/9 ≈ 4.89 |
| 3 | 2/3 | 0.5 | 2.3 | 2.8 | 2.8 - 2/3 = 32/15 ≈ 2.13 | (32/15) / 0.5 = 64/15 ≈ 4.27 |
| 2 | 1/3 | 1 | 2.8 | 3.8 | 3.8 - 1/3 = 52/15 ≈ 3.47 | (52/15) / 1 = 52/15 ≈ 3.47 |

*   **平均周转时间** = \((2 + 22/15 + 32/15 + 52/15) / 4 = \frac{34}{15} \approx 2.27 \text{ 小时}\)
*   **平均带权周转时间** = \((1 + 44/9 + 64/15 + 52/15) / 4 = \frac{613}{180} \approx 3.41\)

---

### 📝 总结答语：
1. **先来先服务（FCFS）**：
   * 调度顺序：**1 -> 2 -> 3 -> 4**
   * 平均周转时间：**157/60 h (约 2.62 h)**
   * 平均带权周转时间：**173/36 (约 4.81)**

2. **最短作业优先（SJF）**：
   * 调度顺序：**1 -> 4 -> 3 -> 2**
   * 平均周转时间：**34/15 h (约 2.27 h)**
   * 平均带权周转时间：**613/180 (约 3.41)**

*(注：如果要求以分钟为单位，FCFS平均周转时间为 157 分钟，SJF平均周转时间为 136 分钟)*

## 第 2 轮

**我**

什么是实时调度

**DeepSeek**

<details><summary>思考过程</summary>

1.  **拆解用户请求**：
    *   **问题**：“什么是实时调度”
    *   **背景**：用户刚刚问了一个关于操作系统作业调度（FCFS 和 SJF）的计算问题。现在他们正在转向一个不同的调度概念。这表明他们正在学习操作系统课程，需要针对“实时调度”的定义、特点、类型和示例进行清晰、结构化且易于理解的解释。

2.  **定义“实时调度”**：
    *   *它是什么？* 一种调度算法/策略，其正确性不仅取决于逻辑结果，还取决于产生结果的时间。
    *   *核心目标*：满足截止时间（Deadline）。如果任务错过了截止时间，就被认为是失败的，即使计算是正确的。
    *   *背景*：用于实时操作系统（RTOS），如嵌入式系统、工业控制、航空航天、自动驾驶等。

3.  **构建解释结构**：
    一个好的技术解释应该逻辑清晰：
    *   **核心定义**（一句话总结）。
    *   **关键特征**（与普通调度的不同之处）。
    *   **任务分类**（硬实时 vs. 软实时）。
    *   **常见算法**（它实际上是如何工作的？）。
    *   **应用场景**（在哪里使用？）。

4.  **充实各个部分**：

    *   **核心定义**：
        *   强调*截止时间*。不仅仅是“快”，而是*足够快*以满足特定的时间约束。

    *   **关键特征（与通用操作系统相比）**：
        *   *可预测性*：这一点至关重要。你需要知道最坏情况执行时间（WCET），才能保证截止时间。
        *   *抢占*：高优先级任务必须立即中断低优先级任务。（通常是抢占式的）。
        *   *优先级驱动*：优先级严格按时间紧急性来定义。

    *   **任务分类（非常重要）**：
        *   **硬实时**：绝对截止时间。错过截止时间 = 灾难性故障（例如，汽车安全气囊、起搏器）。
        *   **软实时**：截止时间很重要，但偶尔错过只会降低性能，而不会导致系统崩溃（例如，视频流、在线游戏）。
        *   **（可选但有帮助）固实时**：介于两者之间（例如，错过了会变得无用，但不致命）。

    *   **常见算法（与之前的 FCFS/SJF 问题相呼应）**：
        *   *速率单调调度（RMS）*：静态优先级。周期越短 = 优先级越高。
        *   *最早截止时间优先（EDF）*：动态优先级。截止时间最接近 = 优先级最高。理论上 CPU 利用率最高。

    *   **应用**：嵌入式系统、工业控制、自动驾驶、机器人、多媒体。

5.  **精炼语言（中文）**：
    *   保持专业、清晰、简洁。
    *   使用格式（项目符号、粗体文字）使其易于阅读。
    *   将其与用户之前的问题（单道批处理系统）联系起来——实时调度通常涉及不同的范式（通常是多任务、抢占式）。

6.  **对照用户提问进行审查**：
    *   我回答了“什么是实时调度吗？”是的。
    *   这有用吗？是的，它涵盖了基础知识、类型、算法和应用。

7.  **最终润色（起草过程中的自我修正）**：
    *   *最初的想法*：只给出一个定义。
    *   *修正*：不，定义需要上下文。解释*为什么*它存在（截止时间）。引入 RMS 和 EDF，因为它们是经典示例。不要只提名字就抛出去；简要解释*它们如何*选择任务。

</details>

**实时调度（Real-Time Scheduling）**是操作系统调度策略中的一种，它的核心目标不是单纯地让作业“跑得快”或“平均等待时间最短”，而是**必须确保任务在严格的时间限制（Deadline，截止时间）内完成**。

在实时系统中，结果产生的**正确性不仅取决于计算结果的逻辑正确，还取决于产生结果的时间**。如果错过了截止时间，即使结果正确，也被认为是失败的（比如汽车安全气囊晚弹出0.1秒，或者心脏起搏器延迟响应）。

为了让你更好地理解，我们可以从以下几个维度来拆解：

### 1. 实时任务的分类
根据对错过截止时间的容忍度，实时任务通常分为两类：
*   **硬实时（Hard Real-Time）**：绝对不允许错过截止时间。一旦错过，可能导致灾难性后果（如人员伤亡、设备损毁）。常见于航空航天、工业控制、汽车刹车系统。
*   **软实时（Soft Real-Time）**：偶尔错过截止时间是可以容忍的，只会导致服务质量下降，不会造成严重后果。常见于视频流媒体播放、在线游戏、语音通话（偶尔卡顿一下可以接受）。

### 2. 实时调度的核心特点
*   **可预测性**：系统必须能够预知任务的最坏执行时间（WCET），从而判断能否满足截止时间。
*   **抢占式调度为主**：当高优先级的实时任务到达时，必须能立即打断正在执行的低优先级任务。
*   **优先级驱动**：任务的优先级通常由时间紧迫程度决定，而不是根据谁先来（FCFS）或谁最短（SJF）。

### 3. 常见的实时调度算法
根据任务优先级是否固定，主要分为两大类：

**A. 静态优先级算法（优先级在运行前就固定）**
*   **速率单调调度算法（Rate Monotonic Scheduling, RMS）**：
    *   **规则**：任务的**周期越短**（即发生频率越高），优先级越高。
    *   **特点**：常用于周期性任务，实现简单，但CPU利用率有一定的上限（理论上限约69.3%）。

**B. 动态优先级算法（优先级在运行过程中动态变化）**
*   **最早截止时间优先算法（Earliest Deadline First, EDF）**：
    *   **规则**：每次调度时，选择**距离截止时间最近**（最紧迫）的任务执行。
    *   **特点**：理论上可以做到100%的CPU利用率，但实现起来比RMS复杂，且在系统过载时表现较差（可能引发多米诺骨牌效应，导致大量任务集体超时）。
*   **最低松弛度优先（Least Laxity First, LLF）**：
    *   **规则**：松弛度 = 截止时间 - 剩余执行时间 - 当前时间。选择松弛度最小（最没有缓冲时间）的任务执行。

### 4. 与普通调度的区别
*   你上一题中做的**先来先服务（FCFS）**和**短作业优先（SJF）**属于**批处理系统的调度**，目标是提高系统的吞吐量和资源利用率。
*   **实时调度**属于**实时操作系统的调度**（如VxWorks、FreeRTOS、RT-Linux），目标是**保证确定性和及时性**。在实时调度中，系统可能会为了保住关键任务的截止时间，而故意让一些非关键任务“饿死”（一直得不到执行）。

**总结一句话**：实时调度就是一套围绕“**Deadline（截止时间）**”转的调度规则，它要求操作系统具备极强的可预测性和抢占能力，确保关键任务在规定的时间点前交卷。

## 第 3 轮

**我**

![deepseek-1792640436901_4146441177180160199.webp](../images/作业调度算法计算-OS-2.webp)

**DeepSeek**

<details><summary>思考过程</summary>

1.  **分析请求**：
    *   用户提供了一张包含题目“4.16”的图片。
    *   题目文本：“设周期性任务 \(P_1, P_2, P_3\) 的周期 \(T_1, T_2, T_3\) 分别为 100, 150, 350，执行时间分别为 20, 40, 100，是否可用频率单调调度算法进行调度？”
    *   用户要求解答这个问题。

2.  **识别核心概念**：
    *   **频率单调调度算法 (Rate Monotonic Scheduling, RMS)**：一种静态优先级实时调度算法。
    *   **规则**：周期越短，频率越高，优先级越高。
    *   **可调度性判定 (Schedulability Test)**：判断一组任务在 RMS 下是否一定能满足截止时间（即不发生超时）。
    *   **判定公式 (充分条件)**：对于 \(n\) 个独立、周期性、可抢占的任务，如果 CPU 总利用率 \(U\) 满足：
        \(U = \sum_{i=1}^{n} \frac{C_i}{T_i} \le n(2^{1/n} - 1)\)
        则这组任务一定可调度。
        其中：
        *   \(C_i\) 为任务 \(i\) 的执行时间 (Worst-Case Execution Time, WCET)。
        *   \(T_i\) 为任务 \(i\) 的周期。
        *   \(n\) 为任务数。
        *   \(n(2^{1/n} - 1)\) 称为 Liu & Layland 界限。

3.  **提取题目数据**：
    *   任务数 \(n = 3\)。
    *   \(P_1\)：周期 \(T_1 = 100\)，执行时间 \(C_1 = 20\)。
    *   \(P_2\)：周期 \(T_2 = 150\)，执行时间 \(C_2 = 40\)。
    *   \(P_3\)：周期 \(T_3 = 350\)，执行时间 \(C_3 = 100\)。

4.  **进行计算**：
    *   **步骤 1：计算各个任务的 CPU 利用率 (Utilization)**。
        *   \(U_1 = C_1 / T_1 = 20 / 100 = 0.2\)
        *   \(U_2 = C_2 / T_2 = 40 / 150 = 4 / 15 \approx 0.2667\)
        *   \(U_3 = C_3 / T_3 = 100 / 350 = 2 / 7 \approx 0.2857\)
    *   **步骤 2：计算总 CPU 利用率 \(U\)**。
        *   \(U = U_1 + U_2 + U_3 = 0.2 + 4/15 + 2/7\)
        *   找公分母：\(100, 150, 350\) 的最小公倍数。或者直接分数相加：\(1/5 + 4/15 + 2/7 = 3/15 + 4/15 + 2/7 = 7/15 + 2/7 = (49 + 30) / 105 = 79 / 105\)
        *   计算数值：\(79 / 105 \approx 0.75238\)
    *   **步骤 3：计算 RMS 理论界限 \(n(2^{1/n} - 1)\)**。
        *   当 \(n=3\) 时，界限 \(L = 3 \times (2^{1/3} - 1)\)。
        *   \(2^{1/3} \approx 1.2599\)。
        *   \(1.2599 - 1 = 0.2599\)。
        *   \(L = 3 \times 0.2599 = 0.7797 \approx 0.78\)。
        *   （或者查表记忆：n=1时1.0，n=2时0.828，n=3时0.780，n=4时0.757，\(\lim_{n \to \infty} n(2^{1/n}-1) = \ln 2 \approx 0.693\)）
    *   **步骤 4：比较 \(U\) 和 \(L\)**。
        *   \(U \approx 0.752\)
        *   \(L \approx 0.780\)
        *   因为 \(0.752 < 0.780\)，即 \(U \le n(2^{1/n} - 1)\)。
        *   根据充分条件，这组任务在 RMS 下是**可调度的**。

5.  **进一步分析 (仅作自我验证，如果充分条件不满足，可能需要用时间轴模拟法或响应时间分析法)**：
    *   题目只问“是否可用”，给出充分条件判断就足够了。但为了让回答更完善，可以写出优先级顺序。
    *   优先级排序 (RMS)：周期越短，优先级越高。
        *   优先级：\(P_1 > P_2 > P_3\)
    *   模拟一下前 350 个时间单位（一个超周期）的执行情况，确认不会超时：
        *   \(t=0\)：\(P_1\) 抢占，执行 20。\(t=20\) 完成。
        *   \(t=20\)：\(P_2\) 执行 40。\(t=60\) 完成。
        *   \(t=60\)：\(P_3\) 执行 100。执行到 \(t=100\)。
        *   \(t=100\)：\(P_1\) 下一个周期到达，抢占 \(P_3\)。\(P_3\) 已执行 40，剩余 60。\(P_1\) 执行 20，到 \(t=120\) 完成。
        *   \(t=120\)：\(P_3\) 恢复执行。\(P_2\) 下一个周期在 150 到达。\(P_3\) 执行 30 到 \(t=150\)。\(P_3\) 总共执行了 40+30=70，剩余 30。
        *   \(t=150\)：\(P_2\) 到达，抢占 \(P_3\)。执行 40，到 \(t=190\)。
        *   \(t=190\)：\(P_3\) 恢复执行剩余的 30。到 \(t=220\) 完成第一轮。
        *   ...看起来一切正常。

6.  **构建回答**：
    *   **明确结论**：可以。使用频率单调调度（RMS）算法，任务集是可调度的。
    *   **展示计算过程**：
        *   列出各个任务的 \(C_i\) 和 \(T_i\)。
        *   计算 CPU 利用率 \(U = \sum (C_i / T_i)\)。
        *   给出判定公式 \(n(2^{1/n}-1)\)，代入 \(n=3\)。
        *   比较数值。
    *   **解释原理**：说明为什么这个公式能用于判断。
    *   **补充优先级顺序**：指出周期短的优先级高（\(P_1 > P_2 > P_3\)）。
    *   **注意点**：说明该公式是**充分条件**（Sufficient Condition），满足则一定可调度；不满足不一定不可调度（需要进一步用精确方法分析）。

7.  **检查语气和格式**：确保排版清晰，步骤明确，方便阅读。使用 Markdown 数学公式让它看起来更专业。

</details>

**结论：可以用频率单调调度算法（RMS）进行调度。**

---

### 详细解答与计算过程：

频率单调调度算法（Rate Monotonic Scheduling, RMS）是一种静态优先级实时调度算法，其核心规则是：**任务的周期越短（即频率越高），优先级越高。**

要判断一组周期任务在 RMS 下是否可调度，可以使用 **Liu & Layland 利用率判定定理**（这也是最常用的充分条件）。

#### 1. 计算各任务的 CPU 利用率
CPU 利用率公式为 \(U_i = \frac{C_i}{T_i}\)（执行时间 / 周期）：
*   任务 \(P_1\)：\(U_1 = 20 / 100 = 0.2\)
*   任务 \(P_2\)：\(U_2 = 40 / 150 \approx 0.2667\)
*   任务 \(P_3\)：\(U_3 = 100 / 350 \approx 0.2857\)

**系统的总 CPU 利用率 \(U\) 为：**
\[
U = U_1 + U_2 + U_3 = \frac{20}{100} + \frac{40}{150} + \frac{100}{350} = \frac{1}{5} + \frac{4}{15} + \frac{2}{7} = \frac{79}{105} \approx 0.7524
\]

#### 2. 计算 RMS 的理论可调度上限
对于 \(n\) 个相互独立、周期性、可抢占的任务，RMS 算法保证可调度的充分条件是：
\[
U \le n \times (2^{\frac{1}{n}} - 1)
\]

本题中任务数 \(n = 3\)，代入公式计算上限：
\[
3 \times (2^{\frac{1}{3}} - 1) \approx 3 \times (1.2599 - 1) = 3 \times 0.2599 \approx 0.7797
\]

#### 3. 对比与结论
*   实际总利用率：\(U \approx 0.7524\)
*   RMS 理论界限：\(L \approx 0.7797\)

因为 **\(0.7524 < 0.7797\)**，即 \(U \le n(2^{1/n} - 1)\) 成立。

**根据 Liu & Layland 定理，这组任务一定可以被 RMS 算法成功调度。**

---

### 💡 补充说明（调度顺序及知识点）：
1.  **优先级分配**：根据 RMS 规则，周期越短优先级越高。因此优先级从高到低依次为：**\(P_1\) > \(P_2\) > \(P_3\)**。
2.  **充分非必要条件**：上述公式是**充分条件**。如果算出来的 \(U\) 大于 \(0.7797\)，**不代表一定不可调度**，只是说明该定理无法保证。在实际工程中，如果利用率超限，还可以通过“响应时间分析（RTA）”或画出时序图进行更精确的判定。
3.  **题外话**：如果这题改用**最早截止时间优先（EDF）**算法，因为 EDF 的理论利用率上限是 100%，而本题 \(U \approx 75.24\% < 100\%\)，所以 EDF 同样也能完美调度这组任务。

