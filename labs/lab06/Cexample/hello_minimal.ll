@.str = private unnamed_addr constant [15 x i8] c"Hello, world!\0A\00", align 1

define dso_local i32 @main() #0 {
  %2 = call i32 (ptr, ...) @printf(ptr noundef @.str)
  ret i32 0
}

declare i32 @printf(ptr noundef, ...) #1
