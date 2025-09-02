package amyc
package codegenLLVM

import amyc.ast.Identifier
import llvm.FunctionLLVM
import llvm.InstructionsLLVM._

// Utilities for CodeGen
object UtilsLLVM {

  // The index of the global variable that represents the free memory boundary
  val memoryBoundary: Int = 0
  // The index of the global variable that represents the input buffer
  val inputBuffer: Int = 1
  // # of global variables
  val globalsNo = 2

  // The default imports we will pass to a wasm Module
  val defaultImports: List[String] =
    List(
      "@input_buffer = dso_local global [8000 x i8] zeroinitializer, align 16",
      "@stdin = external global ptr, align 8",
      "declare ptr @strcpy(ptr noundef, ptr noundef)",
      "declare noalias ptr @malloc(i64 noundef)",
      "declare i32 @printf(ptr noundef, ...)",
      "declare i64 @strlen(ptr noundef)",
      "declare ptr @fgets(ptr noundef, i32 noundef, ptr noundef)",
      "declare ptr @strncpy(ptr noundef, ptr noundef, i64 noundef)",
      "declare i32 @__isoc99_scanf(ptr noundef, ...)",
      "@.str_str = private unnamed_addr constant [4 x i8] c\"%s\\0A\\00\", align 1",
      "@.str_int = private unnamed_addr constant [3 x i8] c\"%d\\00\", align 1",
      ""
    )

  // We don't generate code for these functions in CodeGen (they are hard-coded here or in js wrapper)
  val builtInFunctions: Set[String] = Set(
    "Std_printString",
    "Std_digitToString",
    "Std_readInt",
    "Std_readString"
  )

  /** Utilities */
  // A globally unique name for definitions
  def fullName(owner: Identifier, df: Identifier): String =
    owner.name + "_" + df.name

  // Given a pointer to an ADT on the top of the stack,
  // will point at its field in index (and consume the ADT).
  // 'index' MUST be 0-based.
  def adtField(index: Int): Code = {
    Comment("adtField index")
  }

  // Increment a local variable
  def incr(local: Int): Code = {
    Comment("incr")
  }

  // A fresh label name
  def getFreshLabel(name: String = "label") = {
    Identifier.fresh(name).fullName
  }

  // Creates a known string constant s in memory
  def mkString(s: String): Code = {
    val size = s.length
    val padding = 4 - size % 4

    val completeS = s + 0.toChar.toString * padding

    val setChars = for ((c, ind) <- completeS.zipWithIndex.toList) yield {
      Comment("setChars")
    }

    val setMemory = Comment("setMemory") // Set memory to the string

    Comment("readString")
  }

// This was just for printing, don't need this.
  /*
  val stringLenImpl: FunctionLLVM = {
    FunctionLLVM("String_len", 1, false) { lh =>
      val size = lh.getFreshLocal()

      val label = getFreshLabel()
      Comment("stringLenImpl") <:> Return(0)
    }
  }
   */

  // Built-in implementation of concatenation
  // TODO: Remove function signature
  // TODO: Add return pointer
  val concatImpl: FunctionLLVM = {
    FunctionLLVM("String_concat", List(true, true), true, false) { lh =>
      Comment("string concat") <:>
        Verbatim("""
  %1 = tail call i64 @strlen(ptr noundef nonnull dereferenceable(1) %l0)
  %2 = tail call i64 @strlen(ptr noundef nonnull dereferenceable(1) %l1)
  %3 = add i64 %1, 1
  %4 = add i64 %3, %2
  %5 = tail call noalias ptr @malloc(i64 noundef %4)
  %6 = getelementptr inbounds i8, ptr %5, i64 %1
  %7 = tail call ptr @strncpy(ptr noundef %5, ptr noundef %l0, i64 noundef %1)
  %8 = tail call ptr @strncpy(ptr noundef %6, ptr noundef %l1, i64 noundef %2)
  %9 = getelementptr inbounds i8, ptr %5, i64 %4
  store i8 0, ptr %9, align 1
""") <:> Return(true, true, 5)
    }
  }

  val digitToStringImpl: FunctionLLVM = {
    FunctionLLVM("Std_digitToString", List(false), true, false) { lh =>
      Comment("digit2stringimplicit") <:>
        Verbatim("""
  %1 = tail call noalias dereferenceable_or_null(2) ptr @malloc(i64 noundef 2)
  %2 = trunc i32 %l0 to i8
  %3 = add i8 %2, 48
  store i8 %3, ptr %1, align 1
  %4 = getelementptr inbounds i8, ptr %1, i64 1
  store i8 0, ptr %4, align 1
  """) <:> Return(true, true, 1)
    }
  }

  // You don't need to understand this or printString, but know that we use the following for
  // reading and writing from stdin and to stdout in WASI.
  // https://github.com/WebAssembly/WASI/blob/main/legacy/preview1/docs.md
  val readStringImpl: FunctionLLVM = {
    FunctionLLVM("Std_readString", List(), true, false) { lh =>
      Comment("readStringImpl")
        <:> Verbatim("""
  %1 = load ptr, ptr @stdin, align 8
  %2 = tail call ptr @fgets(ptr noundef nonnull @input_buffer, i32 noundef 8000, ptr noundef %1)
  %3 = icmp eq ptr %2, null
  br i1 %3, label %24, label %4

4:
  %5 = tail call i64 @strlen(ptr noundef nonnull dereferenceable(1) @input_buffer)
  %6 = trunc i64 %5 to i32
  %7 = icmp sgt i32 %6, 0
  br i1 %7, label %8, label %16

8:
  %9 = add i64 %5, 4294967295
  %10 = and i64 %9, 4294967295
  %11 = getelementptr inbounds [8000 x i8], ptr @input_buffer, i64 0, i64 %10
  %12 = load i8, ptr %11, align 1
  %13 = icmp eq i8 %12, 10
  br i1 %13, label %14, label %16

14:
  store i8 0, ptr %11, align 1
  %15 = add nsw i32 %6, -1
  br label %16

16:
  %17 = phi i32 [ %15, %14 ], [ %6, %8 ], [ %6, %4 ]
  %18 = add nsw i32 %17, 1
  %19 = sext i32 %18 to i64
  %20 = tail call noalias ptr @malloc(i64 noundef %19)
  %21 = add nsw i32 %17, 2
  %22 = sext i32 %21 to i64
  %23 = tail call ptr @strncpy(ptr noundef %20, ptr noundef nonnull @input_buffer, i64 noundef %22)
  br label %24

24:
  %25 = phi ptr [ %20, %16 ], [ null, %0 ]
""")
        <:> Return(true, true, 25)
    }
  }

  val printStringImpl: FunctionLLVM = {
    FunctionLLVM("Std_printString", List(true), false, false) { lh =>
      Comment("printStringImpl") <:> Verbatim(
        "%1 = call i32 (ptr, ...) @printf(ptr noundef @.str_str, ptr noundef %l0)"
      ) <:> Return(false, true, 1)
    }
  }

  val readIntImpl: FunctionLLVM = {
    FunctionLLVM("Std_readInt", List(), false, false) { lh =>
      val isNegative = lh.getFreshLocal()
      val ptr = lh.getFreshLocal()
      val tmp = lh.getFreshLocal()

      // Initialized to 0, by convention.
      val value = lh.getFreshLocal()

      val loop = getFreshLabel()

      // Reads a digit from ptr and leaves it on the stack
      // Traps if there is no digit.
      Comment("readIntImpl")
        <:>
          Verbatim("""
  %1 = alloca i32, align 4
  %2 = alloca i32, align 4
  %3 = call i32 (ptr, ...) @__isoc99_scanf(ptr noundef @.str_int, ptr noundef %2)
  %4 = icmp ne i32 %3, 1
  br i1 %4, label %5, label %6

5:
  store i32 0, ptr %1, align 4
  br label %8

6:
  %7 = load i32, ptr %2, align 4
  store i32 %7, ptr %1, align 4
  br label %8

8:
  %9 = load i32, ptr %1, align 4
        """)
          <:> Return(false, true, 9)

    }
  }

  val llvmFunctions = List(
    concatImpl,
    digitToStringImpl,
    readStringImpl,
    printStringImpl,
    readIntImpl
  )
}
