#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <netdb.h>
#include <sys/socket.h>
#include <netinet/in.h>

#define PORT 3333

// 读一行: 逐字节读到 '\n' 为止, 返回读到的字符数, 0 表示对端关闭, -1 表示出错
static int read_line(int fd, char *buf, int cap)
{
    int i = 0;

    while (i < cap - 1 && read(fd, buf + i, 1) > 0 && buf[i] != '\n')
        i++;
    buf[i] = '\0';
    return i;
}

int main(int argc, char *argv[])
{
    int sockfd;
    struct hostent *host;
    struct sockaddr_in addr;
    char line[200], reply[200];

    // 操作数太少
    if (argc < 2) {
        printf("usage: %s <server-ip>\n", argv[0]);
        return 1;
    }
    // 获取服务器
    host = gethostbyname(argv[1]);

    // 获取包
    sockfd = socket(AF_INET, SOCK_STREAM, 0);

    // 设置了一些服务器参数
    memset(&addr, 0, sizeof(addr));
   addr.sin_family = AF_INET;
    addr.sin_port = htons(PORT);
    memcpy(&addr.sin_addr, host->h_addr, host->h_length);

    // 创建连接
    connect(sockfd, (struct sockaddr *)&addr, sizeof(addr));

    // 先收服务器发来的欢迎串
    read_line(sockfd, reply, sizeof(reply));
    printf("Server: %s\n", reply);

    while (fgets(line, sizeof(line), stdin) != NULL) {   // 键盘读一行命令
        line[strcspn(line, "\r\n")] = '\0'; 	       	// 去掉行尾换行

        if (line[0] == '\0')                           // 空行不发
            continue;

        printf("Client: send \"%s\"\n", line);
        write(sockfd, line, strlen(line));               // 发命令
        write(sockfd, "\n", 1);                          // 补换行, 服务器按行收
							 
        if (line[0] == 'q') {                            // 输入 q 就断开
            printf("Client: quit, close connection\n");
            break;
        }

        read_line(sockfd, reply, sizeof(reply));         // 收结果
        printf("The answer is : %s\n", reply);
    }
    close(sockfd);
    return 0;
}
