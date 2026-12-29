#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/wait.h>

int main(void)
{
    int i;
    pid_t pid, wpid;

    // 姑且创建5个进程
    for (i = 0; i < 5; i++) {
        pid = fork();
        if (pid == 0)                   /* 子进程跳出循环, 不再继续 fork */
            break;
    }

    if (i == 5) {                       /* 父进程: 逐个回收 5 个子进程 */
 
   	while (1) {
            wpid = waitpid(-1, NULL, 0); /* 阻塞等待, 回收任意一个还没回收的子进程 */
            if (wpid == -1)               /* 返回 -1 说明没有子进程可收了, 结束循环 */
                break;
        }
	printf("全部子进程都回收了！");
 
    } else {                            /* 子进程按序输出, 保证父进程最后退出 */
        sleep(1); // 每个只睡1秒
        printf("我是第%d个子进程\n", i + 1);
    }

    return 0; // 最后子进程来到这里就结束了
}
