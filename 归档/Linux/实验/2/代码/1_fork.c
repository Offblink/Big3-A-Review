#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

int main(void)
{
    pid_t pid; // pid类型

    pid = fork();                       /* 调用 fork() 创建子进程 */

    if (pid > 0) {                     // 当pid > 0时，意味着这是子进程号，也就是说当前进程为父进程
        printf("I am the parent, 我的pid是%d, 子进程的pid是%d\n", getpid(), pid);
    } else {                           // 反之，若pid为0（我们忽略失败的情况），则说明这是子进程本身
        printf("I am the child, 我的pid=%d, 父进程的pid=%d\n", getpid(), getppid());
    }

    return 0;
}
