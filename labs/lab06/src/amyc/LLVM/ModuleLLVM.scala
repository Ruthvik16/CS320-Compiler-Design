package amyc
package llvm

// A WebAssembly module
case class ModuleLLVM(
    name: String,
    imports: List[String],
    globals: Int,
    functions: List[FunctionLLVM]
) {

  import java.io.{File, FileWriter}

  def writeLlvmText(fileName: String) = {
    val fw = new FileWriter(new File(fileName))
    fw.write(ModulePrinterLLVM(this))
    fw.flush()
  }
}
