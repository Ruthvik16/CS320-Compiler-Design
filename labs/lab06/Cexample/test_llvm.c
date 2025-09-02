#include "stdio.h"

unsigned fn() { return 0; }

typedef struct {
  int x;
  int y;
  int z;
} Vec3;

typedef struct {
  Vec3 start;
  Vec3 direction;
} Ray;

typedef struct {
  Vec3 center;
  Vec3 redius;
} Sphere;

int dot(Vec3 a, Vec3 b) { return a.x * b.x + a.y * b.y + a.z * b.z; }

void innerRow(int xcoord, int ycoord, int width, int height) {}
void innerCol(int xcoord, int ycoord, int width, int height) {}

void render() {}

int main() {
  unsigned w = 0;
  unsigned h = 0;

  // sscanf(jkkkj, "%d");
  printf("Please input the width of the image");
  printf("Please input the height of the image");
}
