package amyc
package interpreter

import utils._
import ast.SymbolicTreeModule._
import ast.Identifier
import analyzer.SymbolTable

// An interpreter for Amy programs, implemented in Scala
object Interpreter extends Pipeline[(Program, SymbolTable), Unit] {

  // A class that represents a value computed by interpreting an expression
  abstract class Value {
    def asInt: Int = this.asInstanceOf[IntValue].i

    def asBoolean: Boolean = this.asInstanceOf[BooleanValue].b

    def asString: String = this.asInstanceOf[StringValue].s

    override def toString: String = this match {
      case IntValue(i) => i.toString
      case BooleanValue(b) => b.toString
      case StringValue(s) => s
      case UnitValue => "()"
      case CaseClassValue(constructor, args) =>
        constructor.name + "(" + args.map(_.toString).mkString(", ") + ")"
    }
  }

  case class IntValue(i: Int) extends Value

  case class BooleanValue(b: Boolean) extends Value

  case class StringValue(s: String) extends Value

  case object UnitValue extends Value

  case class CaseClassValue(constructor: Identifier, args: List[Value]) extends Value

  def run(ctx: Context)(v: (Program, SymbolTable)): Unit = {
    val (program, table) = v

    // These built-in functions do not have an Amy implementation in the program,
    // instead their implementation is encoded in this map
    val builtIns: Map[(String, String), (List[Value]) => Value] = Map(
      ("Std", "printInt") -> { args => println(args.head.asInt); UnitValue },
      ("Std", "printString") -> { args => println(args.head.asString); UnitValue },
      ("Std", "readString") -> { args => StringValue(scala.io.StdIn.readLine()) },
      ("Std", "readInt") -> { args =>
        val input = scala.io.StdIn.readLine()
        try {
          IntValue(input.toInt)
        } catch {
          case ne: NumberFormatException =>
            ctx.reporter.fatal(s"""Could not parse "$input" to Int""")
        }
      },
      ("Std", "intToString") -> { args => StringValue(args.head.asInt.toString) },
      ("Std", "digitToString") -> { args => StringValue(args.head.asInt.toString) }
    )

    // Utility functions to interface with the symbol table.
    def isConstructor(name: Identifier) = table.getConstructor(name).isDefined

    def findFunctionOwner(functionName: Identifier) = table.getFunction(functionName).get.owner.name

    def findFunction(owner: String, name: String) = {
      program.modules.find(_.name.name == owner).get.defs.collectFirst {
        case fd@FunDef(fn, _, _, _) if fn.name == name => fd
      }.get
    }

    // Interprets a function, using evaluations for local variables contained in 'locals'
    // ADDED: I.e. no need to handle variables defined in other modules?

    // TODO: Complete all missing cases. Look at the given ones for guidance. 
    def interpret(expr: Expr)(implicit locals: Map[Identifier, Value]): Value = {
      expr match {
        case Variable(name) =>
          // get for a map returns an option type wrapping the value.
          // GetOrElse returns the original value, and an alternative if the key does not point anywhere.
          locals.getOrElse(name, ctx.reporter.fatal(s"Could not find variable by name $name")) //???
        case IntLiteral(i) =>
          IntValue(i) //???
        case BooleanLiteral(b) =>
          BooleanValue(b) //???
        case StringLiteral(s) =>
          StringValue(s) //???
        case UnitLiteral() =>
          UnitValue //???
        case Plus(lhs, rhs) =>
          IntValue(interpret(lhs).asInt + interpret(rhs).asInt)
        case Minus(lhs, rhs) =>
          IntValue(interpret(lhs).asInt - interpret(rhs).asInt) //???
        case Times(lhs, rhs) =>
          IntValue(interpret(lhs).asInt * interpret(rhs).asInt) //???
        case Div(lhs, rhs) =>
          if (interpret(rhs).asInt == 0) then ctx.reporter.fatal("div by zero error") else
            IntValue(interpret(lhs).asInt / interpret(rhs).asInt) //???
        case Mod(lhs, rhs) =>
          IntValue(interpret(lhs).asInt % interpret(rhs).asInt) //???
        case LessThan(lhs, rhs) =>
          BooleanValue(interpret(lhs).asInt < interpret(rhs).asInt) //???
        case LessEquals(lhs, rhs) =>
          BooleanValue(interpret(lhs).asInt <= interpret(rhs).asInt) //???
        case And(lhs, rhs) =>
          BooleanValue(interpret(lhs).asBoolean && interpret(rhs).asBoolean) //???
        case Or(lhs, rhs) =>
          BooleanValue(interpret(lhs).asBoolean || interpret(rhs).asBoolean) //???
        case Equals(lhs, rhs) =>
          (interpret(lhs), interpret(rhs)) match
            case (BooleanValue(a), BooleanValue(b)) => BooleanValue(b == a)
            case (IntValue(a), IntValue(b)) => BooleanValue(b == a)
            case (UnitValue, UnitValue) => BooleanValue(true)
            //case (Variable(a), Variable(b)) => BooleanValue(a==b)//i think might need to handle this before interpret? You may be right
            case (a: StringValue, b: StringValue) => BooleanValue(a eq b) // See the assignment, gave a tip for this
            // Case classes are compared by values with ==. Need to use obj.eq instead.
            case (a: CaseClassValue, b: CaseClassValue) => BooleanValue(a eq b)   // Same for this // i think this should be false? - Alexa
            // No, two variables can point to the same object.
            case default => BooleanValue(false)
        // interpret(a) will never return Variable, always some Value.
        // Hint: Take care to implement Amy equality semantics
        case Concat(lhs, rhs) =>
          StringValue(interpret(lhs).asString + "" + interpret(rhs).asString)
        case Not(e) =>
          BooleanValue(!interpret(e).asBoolean)
        case Neg(e) =>
          IntValue(-interpret(e).asInt)
        case Call(qname, args) =>
          // modify locals.
          // Evaluating a function call means evaluating its body in a new context,
          // containing the function’s formal arguments mapped to the values of the real arguments provided at the function call
          val oldlocal = locals // Copy of the old environment.
          val evalArgs = args.map(interpret)
          if (isConstructor(qname)) then
            CaseClassValue(qname, evalArgs) // As per amy definition, this is just a "literal"
          else
            val ownr = findFunctionOwner(qname)
            val nqnm = qname.name // non-qualified name
            //val fn = findFunction(ownr, qname)
            // Very much non-idiomatic, but this should be easier to read at a glance
            val bfnret = builtIns.get((ownr, nqnm)).map(f => f(evalArgs))
            bfnret.getOrElse({
              val fn = findFunction(ownr, nqnm)

              val fnparams = fn.params.map(_.name).zip(evalArgs)

              // Pass the new environment as the "implicit" parameter.
              interpret(fn.body)(locals ++ fnparams)
            }
            )
        // ???
        // Hint: Check if it is a call to a constructor first,
        //       then if it is a built-in function (otherwise it is a normal function).
        //       Use the helper methods provided above to retrieve information from the symbol table.
        //       Think how locals should be modified.
        case Sequence(e1, e2) =>
          // First interpret e1 for side effects, discard its return value,
          // then interpret e2 for the return value.
          interpret(e1)
          interpret(e2)
        case Let(df, value, body) =>
          val mapping = (df.name -> interpret(value))
          // Interpret what comes with the new environment?
          interpret(body)(locals + mapping)
        //???
        case Ite(cond, thenn, elze) =>
          //???
          if (interpret(cond).asBoolean) then interpret(thenn) else interpret(elze)
        case Match(scrut, cases) =>
          //???
          // Hint: We give you a skeleton to implement pattern matching
          //       and the main body of the implementation
          val evS = interpret(scrut)

          // None = pattern does not match
          // Returns a list of pairs id -> value,
          // where id has been bound to value within the pattern.
          // Returns None when the pattern fails to match.
          // Note: Only works on well typed patterns (which have been ensured by the type checker).
          def matchesPattern(v: Value, pat: Pattern): Option[List[(Identifier, Value)]] = {
            ((v, pat): @unchecked) match {
              case (_, WildcardPattern()) =>
                Some(List())
              case (_, IdPattern(name)) =>
                Some(List((name -> v)))
              case (IntValue(i1), LiteralPattern(IntLiteral(i2))) =>
                if (i1 == i2) then
                  Some(List())
                else
                  None
              case (BooleanValue(b1), LiteralPattern(BooleanLiteral(b2))) =>
                if (b1 == b2) then
                  Some(List())
                else
                  None
              case (StringValue(_), LiteralPattern(StringLiteral(_))) =>
                None // String literals should not match with any other object.
              case (UnitValue, LiteralPattern(UnitLiteral())) =>
                Some(List()) // Units will always match
              case (CaseClassValue(con1, realArgs), CaseClassPattern(con2, formalArgs)) =>
                // Check if identifiers for classes, and every subpattern matches
                val subpatterns = realArgs.zip(formalArgs).map(a => matchesPattern(a._1, a._2))
                //val subpatterns = Option(realArgs.zip(formalArgs).flatMap(a => matchesPattern(a._1, a._2)).flatten)
                //val subpattern = matchesPattern(realArgs.map(interpret), formalArgs)
                if (con1 == con2 && !subpatterns.exists(_.isEmpty)) 
                //TODO what if subpatterns is NONE? i'm confused how this works haha -Alexa
                // return bindings given by subpatterns
                  Option(subpatterns.flatten.flatten)
                else
                  None
              case _ => None // ADDED: takes care of any missing cases
            }
          }
          // Main "loop" of the implementation: Go through every case,
          // check if the pattern matches, and if so return the evaluation of the case expression
          cases.to(LazyList).map(matchCase =>
            val MatchCase(pat, rhs) = matchCase
            (rhs, matchesPattern(evS, pat))
          ).find(_._2.isDefined) match {
            case Some((rhs, Some(moreLocals))) =>
              interpret(rhs)(locals ++ moreLocals)
            case _ =>
              // No case matched
              ctx.reporter.fatal(s"Match error: ${evS.toString}@${scrut.position}")
          }

        case Error(msg) =>
          ctx.reporter.fatal(s"Error: $msg")
        //???
      }
    }

    for {
      m <- program.modules
      e <- m.optExpr
    } {
      interpret(e)(Map())
    }
  }
}
