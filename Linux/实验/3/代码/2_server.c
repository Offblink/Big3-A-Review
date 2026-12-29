#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <signal.h>
#include <sys/socket.h>
#include <netinet/in.h>

#define PORT 3333

int main(void)
{
    int sockfd, fd, on = 1;
    struct sockaddr_in addr;
    char buf[200], out[64], *op, *x, *y;
    char *hello = "Server can calculate. Please enter (e.g. *,3,5; q to quit):\n";
    double r;

    // 创建套接字: AF_INET=IPv4, SOCK_STREAM=TCP, 0=自动选协议; 返回值就是文件描述符
    sockfd = socket(AF_INET, SOCK_STREAM, 0);
    // 允许端口复用, 不然 kill 掉服务器后 60 秒内重启会 bind 失败(Address already in use)
    setsockopt(sockfd, SOL_SOCKET, SO_REUSEADDR, &on, sizeof(on));

    // 填服务器自己的地址: 协议族 / 端口(htons 转网络字节序) / 本机任意网卡
    memset(&addr, 0, sizeof(addr));
    addr.sin_family = AF_INET;
    addr.sin_port = htons(PORT);
    addr.sin_addr.s_addr = INADDR_ANY;

    bind(sockfd, (struct sockaddr *)&addr, sizeof(addr));   // 端口绑到套接字上
    listen(sockfd, 10);                                     // 开始监听, 队列最多挂 10 个
    signal(SIGCHLD, SIG_IGN);                               // 子进程退出自动回收, 免得留僵尸

    printf("Server listening on port %d ...\n", PORT);
    fflush(stdout);            

    while (1) {
        // 从队列里取出一个已完成握手的连接; 后两个参数不要对端地址, 直接传 NULL
        fd = accept(sockfd, NULL, NULL);

        if (fork() == 0) {             // 子进程
            close(sockfd);             // 关闭服务器进程(监听套接字): 子进程不再 accept
            write(fd, hello, strlen(hello));   // 先给客户端发欢迎串
					       //
            while (1) {
                int i = 0;

                // 逐字节读到 '\n' 为止: 一次 read 可能只拿到半行, 不能假设一读一行
                while (i < (int)sizeof(buf) - 1 &&
                       read(fd, buf + i, 1) > 0 && buf[i] != '\n')
                    i++;

                if (i == 0)            // 读到 0 字节 = 客户端关了连接
                    break;

                buf[i] = '\0';         // 手动补字符串结束符
                buf[strcspn(buf, "\r\n")] = '\0';   // 去掉行尾换行
						    //
                if (buf[0] == 'q')     // 客户端说 q, 本次会话结束
                    break;

                // 按逗号切成三段: 操作符 / 操作数1 / 操作数2
                op = strtok(buf, ",");
                x = strtok(NULL, ","); // 后面的调用一律传 NULL, 表示接着上次的位置切
                y = strtok(NULL, ",");

                // atof 把字符串转成 double, 这样 "/" 也能算出小数
                if (*op == '+')
                    r = atof(x) + atof(y);
                else if (*op == '-')
                    r = atof(x) - atof(y);
                else if (*op == '*')
                    r = atof(x) * atof(y);
                else
                    r = atof(x) / atof(y);

                // %g 去掉多余的 0; 末尾带 '\n', 客户端的按行读才能收完整
                snprintf(out, sizeof(out), "%g\n", r);
                write(fd, out, strlen(out));

            }
            close(fd);                 // 关闭客户端进程(本进程这份连接)
            exit(0);                   // 子进程结束, 别回到 accept 循环里去抢新连接
        }
        close(fd);                     /* 父进程继续 accept */
    }
}
