#include "stdio.h"
#include "stdlib.h"
#include <string.h>

int test(int x, int y) { return x + y; }

int test2(int x, int y) { return x - y; }

#define INPUT_BUFFER_SIZE 8000

char input_buffer[INPUT_BUFFER_SIZE];

char *string_concat(char *a, char *b) {
  size_t len1 = strlen(a);         // length of new string
  size_t len2 = strlen(b);         // length of new string
  size_t newlen = len1 + len2 + 1; // length of new string
  char *c = malloc(newlen);
  char *ptr2 = c + len1;
  strncpy(c, a, len1);
  strncpy(ptr2, b, len2);
  *(c + newlen) = 0;
  return c;
}

char *digit_to_string(int digit) {
  char *c = malloc(2);
  c[0] = (char)(digit + '0');
  c[1] = '\0';
  return c;
}

char *read_string() {
  if (fgets(input_buffer, INPUT_BUFFER_SIZE, stdin)) {
    int len = strlen(input_buffer);

    if (len > 0 && input_buffer[len - 1] == '\n') {
      input_buffer[len - 1] = '\0';
      len--; // Adjust length
    }
    int len_alloc = len + 1;

    char *c = malloc(len_alloc);
    strncpy(c, input_buffer, len_alloc + 1);
    return c;
  }
  return NULL;
}

int read_int() {
  int x;
  if (scanf("%d", &x) != 1) {
    return 0; // Silently fail...
  }
  return x;
}

int main() {
  char *input_buffer = malloc(INPUT_BUFFER_SIZE);

  int bbbb = 0;
  struct aaaa {
    int a;
    int *b;
  };

  struct aaaa kkkk = {3, &bbbb};

  char *cccc = read_string();
  fprintf(stderr, "%s\n", cccc);
  printf("%s\n", cccc);

  if (cccc[0] == 5) {
    abort();
  }

  int a = 5;
  char testString[] = "asdfasdf";
  printf("%s\n", testString);
  char testString2[] = "bbbbb";
  char *testString3 = string_concat(testString, testString2);
  printf("%s\n", testString3);

  int echo = strlen(testString);

  char *c = malloc(3);
  c[0] = 'a';
  c[1] = 'b';
  c[2] = '\0';

  // char *dd = c;

  size_t dddd = 332;

  printf("%zu", dddd);
  printf("%s", c);

  int x = 2;
  int y = 0;
  printf("%d\n", x);
  if (x > 5) {
    y = 0;
  } else {
    y = 10;
  }
  y += 5;
  y = test(x, y);
  y = test2(y, x);

  return y;
}
