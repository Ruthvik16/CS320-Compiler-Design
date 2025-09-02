package amyc
package codegenLLVM

import amyc.utils.Context
import amyc.utils.Env
import amyc.utils.Pipeline

import java.io.*
import scala.sys.process.*

import llvm.ModuleLLVM

// Prints all 4 different files from a wasm Module
object CodePrinterLLVM extends Pipeline[ModuleLLVM, Unit] {
  def run(ctx: Context)(m: ModuleLLVM) = {
    val outDirName = "llvmout"

    def pathWithExt(ext: String) = s"$outDirName/${nameWithExt(ext)}"
    def nameWithExt(ext: String) = s"${m.name}$ext"

    /*
    val (local, inPath) = {
      import Env._
      os match {
        // case Linux   => ("./bin/linux/wat2wasm", "wat2wasm")
        // case Windows => ("./bin/windows/wat2wasm.exe", "wat2wasm.exe")
        // case Mac     => ("./bin/macos/wat2wasm", "wat2wasm")
        case Linux   => ("./bin/linux/wat2wasm", "wat2wasm")
        case Windows => ("./bin/windows/wat2wasm.exe", "wat2wasm.exe")
        case Mac     => ("./bin/macos/wat2wasm", "wat2wasm")
      }
    }
     */

    // File extension for the executable
    val binaryExtension = {
      import Env._
      os match
        case Linux   => ""
        case Windows => ".exe"
        case Mac     => ""

    }

    val clangOptions =
      s"${pathWithExt(".ll")} -o ${pathWithExt("")}$binaryExtension"

    val outDir = new File(outDirName)
    if (!outDir.exists()) {
      outDir.mkdir()
    }

    // Make this .ll
    m.writeLlvmText(pathWithExt(".ll"))

    // Removed the nested try
    try {
      s"clang $clangOptions".!! // !! executes the string as a shell command, and returns the output
    } catch {
      case _: IOException =>
        ctx.reporter.fatal(
          "Could not execute clang. Make sure clang is installed, and in the system path"
        )
      case _: RuntimeException =>
        ctx.reporter.fatal(
          s"clang failed to translate LLVM text file ${pathWithExt(".ll")} to binary"
        )
    }
  }
}
