package amyc
package llvm
import InstructionsLLVM.Code

// If isMain = false, represents a function which returns an i32 and will not be exported to js
// If isMain = true , represents a function which does not return a value, and will be exported to js
class FunctionLLVM private (
    val name: String,
    val args: List[Boolean],
    val retType: Boolean,
    val isMain: Boolean,
    val locals: Int,
    val code: Code
) {
  override def toString: String = ModulePrinterLLVM(this)
}

class LocalsHandler(args: Int) {
  private var locals_ = 0
  def getFreshLocal(): Int = {
    locals_ += 1
    args + locals_ - 1
  }
  private[llvm] def locals = locals_
}

object FunctionLLVM {
  def apply(
      name: String,
      args: List[
        Boolean
      ], // List of the argument types, value indicates if boolean.
      retIsPtr: Boolean, // Return type
      isMain: Boolean
  )( // TODO: Make args into a list of true, false ("is pointer?")
      codeGen: LocalsHandler => Code
  ) = {
    val lh = new LocalsHandler(args.length)
    // Make code first, as it may increment the locals in lh
    val code = codeGen(lh)
    new FunctionLLVM(name, args, retIsPtr, isMain, lh.locals, code)
  }
}
