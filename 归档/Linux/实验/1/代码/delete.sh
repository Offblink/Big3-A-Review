echo "Please input a string:"
read filename
for i in {1..9}; do
	rm -rf $filename$i
done
