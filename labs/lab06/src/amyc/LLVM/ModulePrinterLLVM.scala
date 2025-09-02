package amyc
package llvm

import scala.language.implicitConversions
import amyc.utils._
import InstructionsLLVM._

// TODO: Printer for LLVM modules
object ModulePrinterLLVM {
  private implicit def s2d(s: String): Raw = Raw(s)

  private def mkMod(mod: ModuleLLVM): Document = Stacked(
    Stacked(mod.imports map mkImport),
    Stacked(mod.functions map mkFun)
  )

  private def mkImport(s: String): Document =
    Lined(List(s))

  private def mkFun(fh: FunctionLLVM): Document = {
    val name = fh.name
    val isMain = fh.isMain
    // val exportDoc: Document =
    // if (isMain) s"""(export "_start" (func $$$name))""" else ""
    val paramsDoc: Document =
      if (fh.args.length == 0) "()"
      else {
        Lined(
          List(
            "(",
            Lined(
              fh.args
                .map(it =>
                  if (it) then Raw("ptr noundef ") else Raw("i32 noundef ")
                )
                .zipWithIndex
                .map((r, i) =>
                  r <:> Raw(s"%l$i") <:> (if (i < fh.args.length - 1) then
                                            Raw(", ")
                                          else Raw(""))
                )
            ),
            ")"
          )
        )
      }
    val resultDoc: Document = if (isMain) "" else "(result i32) "
    val localsDoc: Document =
      if (fh.locals > 0)
        "(local " <:> Lined(
          List
            .fill(fh.locals)(Raw("i32 noundef "))
            .zipWithIndex
            .map((r, i) =>
              r <:> Raw(s" %$i,") <:> (if (i < fh.locals - 1) then ", "
                                       else "")
            ),
          " "
        ) <:> ")"
      else
        "()"

    val funname = if (isMain) then "main" else fh.name

    Stacked(
      // exportDoc,
      Lined(
        List(
          (if (fh.retType) then s"define noundef ptr @${funname}"
           else s"define i32 @${funname}"),
          paramsDoc,
          " {"
        )
      ),
      Indented(Stacked(mkCode(fh.code))),
      "}",
      ""
    )
  }

  private def mkCode(code: Code): List[Document] = code.instructions match {
    case Nil => Nil
    case h :: t =>
      h match {
        case End =>
          Unindented(mkInstr(h)) ::
            (mkCode(t) map Unindented.apply)
        case If_void | If_i32 | Block(_) | Loop(_) =>
          mkInstr(h) ::
            (mkCode(t) map Indented.apply)
        case _ =>
          mkInstr(h) ::
            mkCode(t)
      }
  }

  private def mkInstr(instr: Instruction): Document = {
    instr match {
      case Const(target, value)  => s"%$target = add i32 $value, 0"
      case Add(target, lhs, rhs) => s"%$target = add i32 %$lhs, %$rhs"
      case Sub(target, lhs, rhs) => s"%$target = sub i32 %$lhs, %$rhs"
      case Mul(target, lhs, rhs) => s"%$target = mul i32 %$lhs, %$rhs"
      case Div(target, lhs, rhs) => s"%$target = sdiv i32 %$lhs, %$rhs"
      case Mod(target, lhs, rhs) => s"%$target = srem i32 %$lhs, %$rhs"
      case Rem                   => "i32.rem_s"
      // Use bitwise operations here
      case And(target: Int, lhs: Int, rhs: Int) =>
        s"%$target = and i32 %$lhs, %$rhs"

      case Or(target: Int, lhs: Int, rhs: Int) =>
        s"%$target = or i32 %$lhs, %$rhs"

      case Eqz(target, reg) => s"%$target = icmp eq i32 %$reg, 0"
      case Lt_s(target: Int, lhs: Int, rhs: Int) =>
        s"%$target = icmp slt i32 %$lhs, %$rhs"
      case Le_s(target: Int, lhs: Int, rhs: Int) =>
        s"%$target = icmp sle i32 %$lhs, %$rhs"
      case Lt_u              => "i32.lt_u"
      case Le_u              => "i32.le_u"
      case Zext(target, src) => s"%$target = zext i1 %$src to i32"
      case Eq(target: Int, lhs: Int, rhs: Int, is_ptr: Boolean) =>
        s"%$target = icmp eq ${if is_ptr then "ptr" else "i32"} %$lhs, %$rhs"
      case Eq_one(target, reg) => s"%$target = icmp eq i32 %$reg, 1"
      case Drop                => "drop"
      case If_void             => "if"
      // case class If_i32(comp_reg: Int, label_then: Int, label_else: Int) extends Instruction // Marks the beginning of an if-block (with implicit 'then'). Must leave an i32 on the stack
      case If_i32(comp_reg, label_then, label_else) =>
        s"br i1 %$comp_reg, label %_$label_then, label %_$label_else"
      case Phi(target, val_one, branch_one, val_two, branch_two, is_ptr) =>
        s"%$target = phi ${if is_ptr then "ptr" else "i32"} [%$val_one, %_$branch_one], [%$val_two, %_$branch_two]"
      case Label(num)   => s"_$num: "
      case Block(label) => s"block $$$label"
      case Loop(label)  => s"loop $$$label"
      case Br(label)    => s"br label %_$label"
      case Return(is_ptr, is_reg, reg) => {
        val retprefix = if (is_reg) "%" else ""
        val type_str = if (is_ptr) then "ptr" else "i32"

        if (
          is_ptr && !is_reg && reg == -1
        ) // A dirty hack to return null in absence of implementation
        then s"ret ptr null"
        else s"ret $type_str $retprefix$reg"
      }
      case End => "end"
      case Call(target, name, params, ret_is_ptr) =>
        s"%$target = call ${if ret_is_ptr then "ptr" else "i32"} @$name(${params
            .map(p => s"${if p._2 then "ptr" else "i32"} %${p._1}")
            .mkString(", ")})"
      case Unreachable => "unreachable"
      case GetLocal(target, index, is_ptr) =>
        if (is_ptr) then s"%$target = bitcast ptr %l$index to ptr"
        else s"%$target = add i32 %l$index, 0"
      case SetLocal(target, index, is_ptr) =>
        if (is_ptr) then s"%l$index = bitcast ptr %$target to ptr"
        else s"%l$index = add i32 %$target, 0"
      case GetGlobal(index) => s"global.get $index"
      case SetGlobal(index) => s"global.set $index"
      case Store            => "i32.store"
      case Load(target_reg, source_reg, is_ptr) => 
        if (is_ptr) s"%$target_reg = load i32, i32* %$source_reg, align 4"
        else s"%$target_reg = load ptr, ptr %$source_reg"
      case Store8           => "i32.store8"
      case Load8_u          => "i32.load8_u"
      // case Struct(id, fields) => s"${}"
      case Verbatim(s) => s
      case Comment(s) =>
        var first = true;
        Stacked(
          s.split('\n')
            .toList
            .map(s =>
              if (first) {
                first = false;
                Raw(s"; > $s")
              } else {
                Raw(s"; | $s")
              }
            )
        )
    }
  }

  def apply(mod: ModuleLLVM) = mkMod(mod).print
  def apply(fh: FunctionLLVM) = mkFun(fh).print
  def apply(instr: Instruction) = mkInstr(instr).print

}
