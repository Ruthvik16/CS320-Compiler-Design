package amyc
package llvm

import scala.language.implicitConversions

// TODO: A subset of instructions defined by the LLVM standard
object InstructionsLLVM {
  abstract class Instruction

  // Load an int32 constant to the stack
  case class Const(target: Int, value: Int) extends Instruction

  // Numeric/logical instructions (all take i32 operands)
  case class Add(target: Int, lhs: Int, rhs: Int) extends Instruction
  case class Sub(target: Int, lhs: Int, rhs: Int) extends Instruction
  case class Mul(target: Int, lhs: Int, rhs: Int) extends Instruction
  case class Div(target: Int, lhs: Int, rhs: Int) extends Instruction
  case class Mod(target: Int, lhs: Int, rhs: Int) extends Instruction
  case object Rem extends Instruction
  case class And(target: Int, lhs: Int, rhs: Int) extends Instruction
  case class Or(target: Int, lhs: Int, rhs: Int) extends Instruction
  case class Eqz(target: Int, reg: Int)
      extends Instruction // Return 1 if operand is 0, 0 otherwise
  case class Lt_s(target: Int, lhs: Int, rhs: Int)
      extends Instruction // Signed less-than
  case class Le_s(target: Int, lhs: Int, rhs: Int)
      extends Instruction // Signed less-equals
  case class Zext(target: Int, src: Int)
      extends Instruction // Signed less-equals
  case object Lt_u extends Instruction // Unsigned less-than
  case object Le_u extends Instruction // Unsigned less-equals
  case class Eq(target: Int, lhs: Int, rhs: Int, is_ptr: Boolean)
      extends Instruction // Return 1 if operands are equal, 0 otherwise
  case class Eq_one(target: Int, reg: Int) extends Instruction
  // Represents a struct definition :) This has a list of fields, pointers (true) or i32s (false).
  // Can't be declared within a function in LLVM. Will probably not be used.
  // case class Struct(id: Int, fs: List[Boolean]) extends Instruction
  case class Verbatim(s: String) extends Instruction
  case object Drop extends Instruction // Drops the top value of the stack

  // Control instructions
  case object If_void
      extends Instruction // Marks the beginning of an if-block (with implicit 'then').
  case class If_i32(comp_reg: Int, label_then: Int, label_else: Int)
      extends Instruction // Marks the beginning of an if-block (with implicit 'then'). Must leave an i32 on the stack
  case class Phi(
      target: Int,
      val_one: Int,
      branch_one: Int,
      val_two: Int,
      branch_two: Int,
      is_ptr: Boolean
  ) extends Instruction // Merges two branches of a control flow graph. The first argument is the target register, the second and third are the registers to merge
  case class Label(num: Int)
      extends Instruction // Marks the beginning of a block of instructions. The label is used to identify the block
  case object End
      extends Instruction // Marks the end of an if-then-else or block
  case class Loop(label: String)
      extends Instruction // A block of instructions with a label at the beginning
  case class Block(label: String)
      extends Instruction // A block of instructions with a label at the end
  case class Br(label: Int)
      extends Instruction // Jump to "label", which MUST be the label of an enclosing structure
  case class Call(
      target: Int,
      name: String,
      params: List[(Int, Boolean)], // (Register number, is pointer?)
      ret_is_ptr: Boolean // Is the reaturn value a pointer?
  ) extends Instruction
  // Is_ptr: Is the returned value of pointer type?
  // Is_reg: Is the returned value literal, not a reference to a variable?
  case class Return(is_ptr: Boolean, is_reg: Boolean, res_reg: Int)
      extends Instruction
  case object Unreachable extends Instruction // Always fails the program

  // Locals (parameters, local variables)
  case class GetLocal(target: Int, index: Int, is_ptr: Boolean)
      extends Instruction
  case class SetLocal(source: Int, index: Int, is_ptr: Boolean)
      extends Instruction

  // Global variables
  case class GetGlobal(index: Int) extends Instruction
  case class SetGlobal(index: Int) extends Instruction

  // Memory
  // Stores an i32 to memory. Expects memory address, then stored value as operands
  case object Store extends Instruction
  // Loads an i32 to memory. Expects memory address as operand
  case class Load(target_reg: Int, source_reg: Int, is_ptr: Boolean) extends Instruction
  // Stores a single byte to memory (the least significant byte of the operand)
  // Operands expected are like Store
  case object Store8 extends Instruction
  // Load a byte from memory, then zero-extend it to fill an i32
  case object Load8_u extends Instruction

  // Comment
  case class Comment(msg: String) extends Instruction

  // Represents a sequence of instructions
  case class Code(instructions: List[Instruction]) {
    def <:>(i: Instruction) = Code(instructions :+ i)
    def <:>(other: Code) = Code(this.instructions ++ other.instructions)
  }

  // Useful implicit conversions to construct Code objects
  implicit def i2c(i: Instruction): Code = Code(List(i))
  implicit def is2c(is: List[Instruction]): Code = Code(is)
  implicit def cs2c(cs: List[Code]): Code = Code(cs flatMap (_.instructions))
}
