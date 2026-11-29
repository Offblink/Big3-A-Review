#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>

#define RECSIZE 200

// 这就是一个关闭进程的便捷函数，还带亡语
static void die(const char *msg)
{
    perror(msg);
    exit(1);
}

// 辅助将字符串写入管道，并将空闲位置使用0占位
static void send_record(int fd, const char *s)
{
    char rec[RECSIZE]; // 管道缓冲块

    memset(rec, 0, sizeof(rec)); // 全部写入0
    snprintf(rec, sizeof(rec), "%s", s); // 别看是printf，其实相当于strcpy（字符串复制），将s填入
					 //
    if (write(fd, rec, RECSIZE) != RECSIZE) // 如果写入失败，调用die函数结束进程
        die("write");
}

int main(void)
{
    int pipe1[2], pipe2[2], pipe3[2];
    pid_t p2, p3, p4;
    char buf[RECSIZE]; // 它将会伴随我们到终结……

    if (pipe(pipe1) == -1 || pipe(pipe2) == -1 || pipe(pipe3) == -1)
        die("pipe"); // 如果哪个进程创建失败，那就结束该进程

    /* ---------------- P2: 分流进程 ---------------- */
    if ((p2 = fork()) == 0) { // 子进程
        ssize_t n;

        close(pipe1[1]); // 关闭pipe1的写通道
        close(pipe2[0]); // 关闭pipe2的读通道
        close(pipe3[0]); // 同理

        while ((n = read(pipe1[0], buf, RECSIZE)) > 0) { // 不断从pipe1读数据到buf，n为读大小
            int target; // 写入目标

            if (n != RECSIZE) // 与预期不符，说明读取失败（到底了）
                die("read Pipe1");

            buf[RECSIZE - 1] = '\0';           // 最后一位补充为终止符

            if (strlen(buf) % 2 == 0)
                target = pipe2[1];             // 如果这一次buf的长度是偶数，写入pipe2
            else
                target = pipe3[1];             // 同理
					       
            send_record(target, buf);	       // 第一次使用写入函数

            printf("P2: \"%s\" (length %zu) -> %s\n", buf, strlen(buf),
                   target == pipe2[1] ? "Pipe2" : "Pipe3"); // 原来C里面也有三目表达式！
							    //
            fflush(stdout);
        }

        close(pipe2[1]);                       /* 关闭写端，P3/P4 才能读到 EOF */
        close(pipe3[1]);
        exit(0);
    }

    if (p2 == -1)
        die("fork P2");

    /* ---------------- P3: 偶数支路 ---------------- */
    if ((p3 = fork()) == 0) {
        ssize_t n;

	// 只保留pipe2的读端口
        close(pipe1[0]);
        close(pipe1[1]);
        close(pipe2[1]);
        close(pipe3[0]);
        close(pipe3[1]);

        while ((n = read(pipe2[0], buf, RECSIZE)) > 0) {
            if (n != RECSIZE)
                die("read Pipe2");
            buf[RECSIZE - 1] = '\0';
            printf("Pipe2: Even length string: %s\n", buf); // 输出pipe2中的内容
            fflush(stdout);
        }
        close(pipe2[0]);
        exit(0);
    }
    if (p3 == -1)
        die("fork P3");

    /* ---------- P4: 奇数支路（同理于P3）------------ */
    if ((p4 = fork()) == 0) {
        ssize_t n;

        close(pipe1[0]);
        close(pipe1[1]);
        close(pipe2[0]);
        close(pipe2[1]);
        close(pipe3[1]);

        while ((n = read(pipe3[0], buf, RECSIZE)) > 0) {
            if (n != RECSIZE)
                die("read Pipe3");
            buf[RECSIZE - 1] = '\0';
            printf("Pipe3: Odd length string: %s\n", buf);
            fflush(stdout);
        }
        close(pipe3[0]);
        exit(0);
    }
    if (p4 == -1)
        die("fork P4");

    /* ---------------- P1: 父进程，键盘 -> Pipe1 ---------------- */
    close(pipe1[0]);
    close(pipe2[0]);
    close(pipe2[1]);
    close(pipe3[0]);
    close(pipe3[1]);

    printf("Please input a string (input 'exit' to quit):\n");
    fflush(stdout);
    while (scanf("%199s", buf) == 1) { // 输入不超过199个字符（最后一个留空给\0）写入buf
				       //
        if (strcmp(buf, "exit") == 0) // strcmp相等返回0，表示输入exit退出循环
            break;

        send_record(pipe1[1], buf); // 否则咱就一点一点写进pipe1
    }
    close(pipe1[1]);   /* 关写端: P2 读到 EOF -> 关 Pipe2/Pipe3 写端 -> P3/P4 收到 EOF */

    // 逐个等待并kill
    waitpid(p2, NULL, 0);
    waitpid(p3, NULL, 0);
    waitpid(p4, NULL, 0);

    printf("P1: all children exited, program exit\n");
    return 0;
}
