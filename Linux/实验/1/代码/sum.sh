#! /bin/bash

sum=0

while [ $# != 0 ]; do // 只要当前存在参数
	let sum=sum+$1 // 那就把第一个加进来
	shift // 然后整体移位，2变1，3变2……
done

echo sum is $sum
exit 0
