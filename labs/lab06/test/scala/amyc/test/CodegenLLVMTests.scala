package amyc.test

import amyc.analyzer.NameAnalyzer
import amyc.analyzer.TypeChecker
import amyc.codegenLLVM.*
import amyc.parsing.*
import amyc.utils.*
import amyc.llvm.ModuleLLVM

import java.io.ByteArrayInputStream
import scala.collection.JavaConverters.*
import scala.sys.process.*

class CodegenLLVMTests extends ExecutionTests {

  object CodePrinterExecutorLLVM extends Pipeline[ModuleLLVM, Unit] {
    def run(ctx: Context)(m: ModuleLLVM) = {
      CodePrinterLLVM.run(ctx)(m)
      val fileName = s"${m.name}"

      // Consume all standard input!
      val input = Console.in.lines.iterator().asScala.toList.mkString("\n")
      val inputS = new ByteArrayInputStream(input.getBytes("UTF-8"))

      val binaryExtension = {
        import Env._
        os match {
          case Linux   => ""
          case Windows => ".exe"
          case Mac     => ""
        }
      }

      // TODO: Look at this bit
      val exitCode =
        s"./llvmout/$fileName$binaryExtension" #< inputS ! ProcessLogger(
          Console.out.println,
          Console.err.println
        )
      if (exitCode != 0) {
        throw AmycFatalError(
          s"For:${s"./llvmout/$fileName/$binaryExtension" #< inputS} \n Nonzero code returned from executable that was compiled from LLVM IR: ${exitCode}"
        )
      }
    }
  }

  val pipeline =
    AmyLexer
      .andThen(Parser)
      .andThen(NameAnalyzer)
      .andThen(TypeChecker)
      .andThen(CodeGenLLVM)
      .andThen(CodePrinterExecutorLLVM)
}
