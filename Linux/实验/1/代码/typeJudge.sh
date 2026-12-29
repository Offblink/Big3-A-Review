#!/bin/bash

read filename
if [ -d $filename ]; then
	echo $filename
elif [ -f $filename ]; then
	ls -l $filename
else
	echo "Error!"
fi
exit 0
