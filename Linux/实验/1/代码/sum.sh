#!/bin/bash

sum=0

while [ $# -ne 0 ]; do  # $#表示参数个数
	sum=$((sum + $1))   # 那就把第一个加进来
	shift               # 然后整体移位，2变1，3变2……
done

echo sum is $sum
exit 0  # 正常退出
