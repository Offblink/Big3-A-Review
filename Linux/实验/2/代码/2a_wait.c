#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/wait.h>

int main(void)
{
    pid_t pid, w; // 这回给我来两个！

    pid = fork();

    if (pid == 0) {                     /* 子进程: 3 秒后打印并退出 */
        sleep(3);
        exit(0);
    } else {                            /* 父进程: 等待, 回收子进程 */
        w = wait(NULL);                 /* 子进程退出前一直等待, 保证父进程后退出 */
    }

    return 0;
}
