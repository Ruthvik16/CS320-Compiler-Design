declare ptr @strcpy(ptr noundef, ptr noundef)
declare noalias ptr @malloc(i64 noundef)
declare i32 @printf(ptr noundef, ...)
declare i64 @strlen(ptr noundef)
declare ptr @strncpy(ptr noundef, ptr noundef, i64 noundef)
@.str_str = private unnamed_addr constant [4 x i8] c"%s\0A\00", align 1
@.str_int = private unnamed_addr constant [4 x i8] c"%d\0A\00", align 1
define noundef ptr @String_concat(ptr noundef %l0, ptr noundef %l1) {
  ; > string concat
  
            %3 = call i64 @strlen(ptr noundef nonnull dereferenceable(1) %l0)
%4 = call i64 @strlen(ptr noundef nonnull dereferenceable(1) %l1)
            %5 = add i64 %3, 1
            %6 = add i64 %5, %4
            %7 = tail call noalias ptr @malloc(i64 noundef %6)
            %8 = getelementptr inbounds i8, ptr %7, i64 %3
            %9 = tail call ptr @strncpy(ptr noundef %7, ptr noundef %l0, i64 noundef %3)
            %10 = tail call ptr @strncpy(ptr noundef %8, ptr noundef %l0, i64 noundef %4)
            %11 = getelementptr inbounds i8, ptr %7, i64 %6
            store i8 0, ptr %11, align 1
            
  ret ptr %7
}

define noundef ptr @Std_digitToString(i32 noundef %l0) {
  ; > digit2stringimplicit
  ret ptr null
}

define noundef ptr @Std_readString() {
  ; > readStringImpl
  ret ptr null
}

define i32 @Std_printString(ptr noundef %l0) {
  ; > printStringImpl
  %1 = call i32 (ptr, ...) @printf(ptr noundef @.str_str, ptr noundef %l0)
  ret i32 %1
}

define i32 @Std_readInt() {
  ; > readIntImpl
  ret i32 0
}

define i32 @Std_printInt(i32 noundef %l0) {
  ; > def printInt(i: Int(32)): Unit = {
  ; |   printString(intToString(i))
  ; | }
  ; > Call: printString_0, Std, printString
  ; > LASTREG: 3
  ; > Call: intToString_0, Std, intToString
  ; > LASTREG: 2
  ; > VAR: i
  %2 = add i32 %l0, 0
  %3 = call ptr @Std_intToString(i32 %2)
  ; > EndCall
  %4 = call i32 @Std_printString(ptr %3)
  ; > EndCall
  ret i32 %4
}

define i32 @Std_printBoolean(i32 noundef %l0) {
  ; > def printBoolean(b: Boolean): Unit = {
  ; |   printString(booleanToString(b))
  ; | }
  ; > Call: printString_0, Std, printString
  ; > LASTREG: 3
  ; > Call: booleanToString_0, Std, booleanToString
  ; > LASTREG: 2
  ; > VAR: b
  %2 = add i32 %l0, 0
  %3 = call ptr @Std_booleanToString(i32 %2)
  ; > EndCall
  %4 = call i32 @Std_printString(ptr %3)
  ; > EndCall
  ret i32 %4
}

define noundef ptr @Std_intToString(i32 noundef %l0) {
  ; > def intToString(i: Int(32)): String = {
  ; |   (if((i < 0)) {
  ; |     ("-" ++ intToString(-(i)))
  ; |   } else {
  ; |     (
  ; |       val rem: Int(32) =
  ; |         (i % 10);
  ; |       val div: Int(32) =
  ; |         (i / 10);
  ; |       (if((div == 0)) {
  ; |         digitToString(rem)
  ; |       } else {
  ; |         (intToString(div) ++ digitToString(rem))
  ; |       })
  ; |     )
  ; |   })
  ; | }
  ; > Ite
  ; > VAR: i
  %2 = add i32 %l0, 0
  ; > 0
  %3 = add i32 0, 0
  ; > Lt_s
  %4 = icmp slt i32 %2, %3
  %5 = zext i1 %4 to i32
  %6 = icmp eq i32 %5, 1
  br i1 %6, label %_5, label %_14
  _5: 
  ; > Concat
  ; > "-"
  %7 = call noalias ptr @malloc(i64 noundef 1)
  %8 = getelementptr inbounds i8, ptr %7, i64 0
  store i8 0, ptr %8
  %9 = getelementptr inbounds i8, ptr %7, i64 0
  ; > Call: intToString_0, Std, intToString
  ; > LASTREG: 12
  ; > VAR: i
  %10 = add i32 %l0, 0
  ; > Neg
  %11 = add i32 -1, 0
  %12 = mul i32 %11, %10
  %13 = call ptr @Std_intToString(i32 %12)
  ; > EndCall
  %14 = call ptr @String_concat(ptr %9, ptr %13)
  ; > EndConcat
  br label %_33
  _14: 
  ; > VAR: i
  %15 = add i32 %l0, 0
  ; > 10
  %16 = add i32 10, 0
  ; > Mod
  %17 = srem i32 %15, %16
  %l1 = add i32 %17, 0
  ; > Let
  ; > VAR: i
  %18 = add i32 %l0, 0
  ; > 10
  %19 = add i32 10, 0
  ; > Div
  %20 = sdiv i32 %18, %19
  %l2 = add i32 %20, 0
  ; > Let
  ; > Ite
  ; > VAR: div
  %21 = add i32 %l2, 0
  ; > 0
  %22 = add i32 0, 0
  ; > Eq
  %23 = icmp eq i32 %21, %22
  %24 = zext i1 %23 to i32
  %25 = icmp eq i32 %24, 1
  br i1 %25, label %_24, label %_27
  _24: 
  ; > Call: digitToString_0, Std, digitToString
  ; > LASTREG: 26
  ; > VAR: rem
  %26 = add i32 %l1, 0
  %27 = call ptr @Std_digitToString(i32 %26)
  ; > EndCall
  br label %_32
  _27: 
  ; > Concat
  ; > Call: intToString_0, Std, intToString
  ; > LASTREG: 28
  ; > VAR: div
  %28 = add i32 %l2, 0
  %29 = call ptr @Std_intToString(i32 %28)
  ; > EndCall
  ; > Call: digitToString_0, Std, digitToString
  ; > LASTREG: 30
  ; > VAR: rem
  %30 = add i32 %l1, 0
  %31 = call ptr @Std_digitToString(i32 %30)
  ; > EndCall
  %32 = call ptr @String_concat(ptr %29, ptr %31)
  ; > EndConcat
  br label %_32
  _32: 
  %33 = phi ptr [%27, %_24], [%32, %_27]
  ; > EndIte
  br label %_33
  _33: 
  %34 = phi ptr [%14, %_5], [%33, %_14]
  ; > EndIte
  ret ptr %34
}

define noundef ptr @Std_booleanToString(i32 noundef %l0) {
  ; > def booleanToString(b: Boolean): String = {
  ; |   (if(b) {
  ; |     "true"
  ; |   } else {
  ; |     "false"
  ; |   })
  ; | }
  ; > Ite
  ; > VAR: b
  %2 = add i32 %l0, 0
  %3 = icmp eq i32 %2, 1
  br i1 %3, label %_2, label %_9
  _2: 
  ; > "true"
  %4 = call noalias ptr @malloc(i64 noundef 4)
  %5 = getelementptr inbounds i8, ptr %4, i64 0
  store i8 116, ptr %5
  %6 = getelementptr inbounds i8, ptr %4, i64 1
  store i8 114, ptr %6
  %7 = getelementptr inbounds i8, ptr %4, i64 2
  store i8 117, ptr %7
  %8 = getelementptr inbounds i8, ptr %4, i64 3
  store i8 0, ptr %8
  %9 = getelementptr inbounds i8, ptr %4, i64 0
  br label %_16
  _9: 
  ; > "false"
  %10 = call noalias ptr @malloc(i64 noundef 5)
  %11 = getelementptr inbounds i8, ptr %10, i64 0
  store i8 102, ptr %11
  %12 = getelementptr inbounds i8, ptr %10, i64 1
  store i8 97, ptr %12
  %13 = getelementptr inbounds i8, ptr %10, i64 2
  store i8 108, ptr %13
  %14 = getelementptr inbounds i8, ptr %10, i64 3
  store i8 115, ptr %14
  %15 = getelementptr inbounds i8, ptr %10, i64 4
  store i8 0, ptr %15
  %16 = getelementptr inbounds i8, ptr %10, i64 0
  br label %_16
  _16: 
  %17 = phi ptr [%9, %_2], [%16, %_9]
  ; > EndIte
  ret ptr %17
}

define i32 @main() {
  ; > Seq
  ; > Ite
  ; > false
  %1 = add i32 0, 0
  %2 = icmp eq i32 %1, 1
  br i1 %2, label %_1, label %_9
  _1: 
  ; > 1
  %3 = add i32 1, 0
  ; > 2
  %4 = add i32 2, 0
  ; > Plus
  %5 = add i32 %3, %4
  ; > 3
  %6 = add i32 3, 0
  ; > Plus
  %7 = add i32 %5, %6
  ; > 4
  %8 = add i32 4, 0
  ; > Plus
  %9 = add i32 %7, %8
  br label %_10
  _9: 
  ; > 5
  %10 = add i32 5, 0
  br label %_10
  _10: 
  %11 = phi i32 [%9, %_1], [%10, %_9]
  ; > EndIte
  ; > "What a lovely day..."
  %12 = call noalias ptr @malloc(i64 noundef 20)
  %13 = getelementptr inbounds i8, ptr %12, i64 0
  store i8 87, ptr %13
  %14 = getelementptr inbounds i8, ptr %12, i64 1
  store i8 104, ptr %14
  %15 = getelementptr inbounds i8, ptr %12, i64 2
  store i8 97, ptr %15
  %16 = getelementptr inbounds i8, ptr %12, i64 3
  store i8 116, ptr %16
  %17 = getelementptr inbounds i8, ptr %12, i64 4
  store i8 32, ptr %17
  %18 = getelementptr inbounds i8, ptr %12, i64 5
  store i8 97, ptr %18
  %19 = getelementptr inbounds i8, ptr %12, i64 6
  store i8 32, ptr %19
  %20 = getelementptr inbounds i8, ptr %12, i64 7
  store i8 108, ptr %20
  %21 = getelementptr inbounds i8, ptr %12, i64 8
  store i8 111, ptr %21
  %22 = getelementptr inbounds i8, ptr %12, i64 9
  store i8 118, ptr %22
  %23 = getelementptr inbounds i8, ptr %12, i64 10
  store i8 101, ptr %23
  %24 = getelementptr inbounds i8, ptr %12, i64 11
  store i8 108, ptr %24
  %25 = getelementptr inbounds i8, ptr %12, i64 12
  store i8 121, ptr %25
  %26 = getelementptr inbounds i8, ptr %12, i64 13
  store i8 32, ptr %26
  %27 = getelementptr inbounds i8, ptr %12, i64 14
  store i8 100, ptr %27
  %28 = getelementptr inbounds i8, ptr %12, i64 15
  store i8 97, ptr %28
  %29 = getelementptr inbounds i8, ptr %12, i64 16
  store i8 121, ptr %29
  %30 = getelementptr inbounds i8, ptr %12, i64 17
  store i8 46, ptr %30
  %31 = getelementptr inbounds i8, ptr %12, i64 18
  store i8 46, ptr %31
  %32 = getelementptr inbounds i8, ptr %12, i64 19
  store i8 0, ptr %32
  %33 = getelementptr inbounds i8, ptr %12, i64 0
  ; > EndSeq
  %34 = call i32 (ptr, ...) @printf(ptr noundef @.str_int, i32 %11)
  %35 = call i32 @Std_printString(ptr %33)
  %36 = add i32 5, 0
  %37 = call ptr @Std_digitToString(i32 %36)
  %38 = call i32 @Std_printString(ptr %37)
  ret i32 0
}
