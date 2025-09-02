infile=$1
clang $infile -o "${infile%.ll}.out"
