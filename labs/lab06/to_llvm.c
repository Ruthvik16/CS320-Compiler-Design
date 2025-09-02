#include <stdio.h>

int test(int x) {
    if (x > 0)
        return 1;
    else
        return -1;
}

int main() {
    int val = 5; 
    int result = test(val);
    printf("test(%d) = %d\n", val, result);
    return 0;
}