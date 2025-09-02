package amyc
package analyzer

import amyc.utils._
import amyc.ast.SymbolicTreeModule._
import amyc.ast.Identifier

// The type checker for Amy
// Takes a symbolic program and rejects it if it does not follow the Amy typing rules.
object TypeChecker
    extends Pipeline[(Program, SymbolTable), (Program, SymbolTable)] {

  def run(ctx: Context)(v: (Program, SymbolTable)): (Program, SymbolTable) = {
    import ctx.reporter._

    val (program, table) = v

    case class Constraint(found: Type, expected: Type, pos: Position)

    // Represents a type variable.
    // It extends Type, but it is meant only for internal type checker use,
    //  since no Amy value can have such type.
    case class TypeVariable private (id: Int) extends Type
    object TypeVariable {
      private val c = new UniqueCounter[Unit]
      def fresh(): TypeVariable = TypeVariable(c.next(()))
    }

    // Generates typing constraints for an expression `e` with a given expected type.
    // The environment `env` contains all currently available bindings (you will have to
    //  extend these, e.g., to account for local variables).
    // Returns a list of constraints among types. These will later be solved via unification.
    def genConstraints(e: Expr, expected: Type)(implicit
        env: Map[Identifier, Type]
    ): List[Constraint] = {

      // This helper returns a list of a single constraint recording the type
      //  that we found (or generated) for the current expression `e`
      def topLevelConstraint(found: Type): List[Constraint] =
        List(Constraint(found, expected, e.position))

      e match {
        // they only gave Int, added the other 3, noting this down for debugging later
        case IntLiteral(_) =>
          topLevelConstraint(IntType)
        case BooleanLiteral(_) =>
          topLevelConstraint(BooleanType)
        case StringLiteral(_) =>
          topLevelConstraint(StringType)
        case UnitLiteral() =>
          topLevelConstraint(UnitType)

        // ~ruthvik: wrote this but not sure itll work for Amy Equality (we had some sort of map before)
        case Equals(lhs, rhs) =>
          // HINT: Take care to implement the specified Amy semantics
          // adding constraints for the lhs and rhs expressions
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          // adding a constraint for the equality of the two expressions
          val equalityConstraint = Constraint(tv_lhs, tv_rhs, lhs.position)
          val topLevelConstraintis = topLevelConstraint(BooleanType)
          lhsConstraints ++ rhsConstraints ++ List(
            equalityConstraint
          ) ++ topLevelConstraintis

        case Plus(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(IntType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Minus(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(IntType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Times(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(IntType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Div(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(IntType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Mod(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(IntType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case LessThan(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(BooleanType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case LessEquals(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, IntType, lhs.position)
          val rhs_int = Constraint(tv_rhs, IntType, rhs.position)
          // adding a constraint for the equality of the two expressions
          val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(BooleanType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case And(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, BooleanType, lhs.position)
          val rhs_int = Constraint(tv_rhs, BooleanType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(BooleanType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Or(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, BooleanType, lhs.position)
          val rhs_int = Constraint(tv_rhs, BooleanType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(BooleanType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Concat(lhs, rhs) =>
          val tv_lhs = TypeVariable.fresh()
          val tv_rhs = TypeVariable.fresh()
          val lhsConstraints = genConstraints(lhs, tv_lhs)(env)
          val rhsConstraints = genConstraints(rhs, tv_rhs)(env)
          val lhs_int = Constraint(tv_lhs, StringType, lhs.position)
          val rhs_int = Constraint(tv_rhs, StringType, rhs.position)
          // adding a constraint for the equality of the two expressions
          // val equalityConstraint = Constraint(tv_lhs, tv_rhs, e.position)
          val topLevelConstraintis = topLevelConstraint(StringType)
          lhsConstraints ++ rhsConstraints ++ List(lhs_int) ++ List(
            rhs_int
          ) ++ topLevelConstraintis

        case Not(e) =>
          val tv = TypeVariable.fresh()
          val constraints = genConstraints(e, tv)(env)
          val equalityConstraint = Constraint(tv, BooleanType, e.position)
          val topLevelConstraintis = topLevelConstraint(BooleanType)
          constraints ++ List(equalityConstraint) ++ topLevelConstraintis

        case Neg(e) =>
          val tv = TypeVariable.fresh()
          val constraints = genConstraints(e, tv)(env)
          val equalityConstraint = Constraint(tv, IntType, e.position)
          val topLevelConstraintis = topLevelConstraint(IntType)
          constraints ++ List(equalityConstraint) ++ topLevelConstraintis

        case Call(qname, args) =>
          // check if the function is defined in the symbol table
          table.getFunction(qname) match {
            case Some(sig) =>
              val argTypes = sig.argTypes
              val retType = sig.retType
              if (args.length != argTypes.length) {
                ctx.reporter.fatal(
                  s"Wrong number of arguments for function $qname",
                  e.position
                )
              }
              val argConstraints =
                args.zip(argTypes).flatMap { case (arg, argType) =>
                  genConstraints(arg, argType)(env)
                }
              topLevelConstraint(retType) ++ argConstraints
            case None =>
              val sig = table
                .getConstructor(qname)
                .getOrElse(
                  ctx.reporter
                    .fatal(s"Function BUG HERE $qname not found", e.position)
                )
              val argTypes = sig.argTypes
              val retType = sig.retType
              if (args.length != argTypes.length) {
                ctx.reporter.fatal(
                  s"Wrong number of arguments for function $qname",
                  e.position
                )
              }
              val argConstraints =
                args.zip(argTypes).flatMap { case (arg, argType) =>
                  genConstraints(arg, argType)(env)
                }
              topLevelConstraint(retType) ++ argConstraints
          }

        case Ite(cond, thenn, elze) =>
          val tv_then = TypeVariable.fresh()
          val tv_else = TypeVariable.fresh()
          val condConstraints = genConstraints(cond, BooleanType)(env)
          val thennConstraints = genConstraints(thenn, tv_then)(env)
          val elzeConstraints = genConstraints(elze, tv_else)(env)
          // return type of if and else must be the same
          val equalityConstraint = Constraint(tv_then, tv_else, thenn.position)
          val topLevelConstraintis = topLevelConstraint(tv_then)
          condConstraints ++ thennConstraints ++ elzeConstraints ++ List(
            equalityConstraint
          ) ++ topLevelConstraintis

        // case Match(scrut, cases) =>
        //   // Returns additional constraints from within the pattern with all bindings
        //   // from identifiers to types for names bound in the pattern.
        //   // (This is analogous to `transformPattern` in NameAnalyzer.)
        //   def patternBindings(pat: Pattern, expected: Type): (List[Constraint], Map[Identifier, Type]) = {
        //     ???  // TODO
        //   }

        //   def handleCase(cse: MatchCase, scrutExpected: Type): List[Constraint] = {
        //     val (patConstraints, moreEnv) = patternBindings(cse.pat, scrutExpected)
        //     ???  // TODO
        //   }

        //   val st = TypeVariable.fresh()
        //   genConstraints(scrut, st) ++
        //   cases.flatMap(cse => handleCase(cse, st))
        //   ???  // TODO: Implement the remaining cases

        case Match(scrut, cases) =>
          // Returns additional constraints from within the pattern with all bindings
          // from identifiers to types for names bound in the pattern.
          // (This is analogous to `transformPattern` in NameAnalyzer.)
          def patternBindings(
              pat: Pattern,
              expected: Type
          ): (List[Constraint], Map[Identifier, Type]) = {
            pat match {
              case WildcardPattern() =>
                (List(), Map())

              case IdPattern(name) =>
                (List(), Map(name -> expected))

              case LiteralPattern(lit) => {
                val litType = lit match {
                  case IntLiteral(_)     => IntType
                  case BooleanLiteral(_) => BooleanType
                  case StringLiteral(_)  => StringType
                  case UnitLiteral()     => UnitType
                };
                (List(Constraint(litType, expected, pat.position)), Map())
              }
              case CaseClassPattern(constr, args) => {

                val sig = table
                  .getConstructor(constr)
                  .getOrElse(
                    {
                      print("DEBUGGGG BUG HERE");
                      ctx.reporter
                        .fatal(s"Constructor $constr not found", pat.position)
                    }
                  )
                val argTypes = sig.argTypes
                val retType = sig.retType

                val retConstraint = Constraint(retType, expected, pat.position)

                val (argConstraints, argEnv) = args
                  .zip(argTypes)
                  .map { case (arg, argType) =>
                    patternBindings(arg, argType)
                  }
                  .unzip

                (retConstraint :: argConstraints.flatten, argEnv.flatten.toMap)
              }
            }
          }

          def handleCase(
              cse: MatchCase,
              scrutExpected: Type
          ): List[Constraint] = {
            val (patConstraints, moreEnv) =
              patternBindings(cse.pat, scrutExpected)
            val exprConstraints =
              genConstraints(cse.expr, expected)(env ++ moreEnv)
            patConstraints ++ exprConstraints
          }

          val st = TypeVariable.fresh()
          val scrutConstraints = genConstraints(scrut, st)
          val caseConstraints = cases.flatMap(cse => handleCase(cse, st))

          scrutConstraints ++ caseConstraints

        case Variable(name) =>
          env.get(name) match {
            case Some(tpe) => topLevelConstraint(tpe)
            case None =>
              ctx.reporter.fatal(s"Variable $name not found", e.position)
          }

        case Let(param_def, value, body) =>
          val tv = TypeVariable.fresh()
          val paramType = param_def.tt.tpe
          val equalityConstraint = Constraint(paramType, tv, value.position)
          val constraints1 = genConstraints(value, tv)(env)
          val val_constraint = Constraint(tv, paramType, value.position)
          val constraints2 =
            genConstraints(body, expected)(env + (param_def.name -> paramType))
          constraints1 ++ constraints2 ++ List(val_constraint) ++ List(
            equalityConstraint
          )

        case Sequence(e1, e2) =>
          val tv1 = TypeVariable.fresh()
          val tv2 = TypeVariable.fresh()
          val constraints1 = genConstraints(e1, tv1)(env)
          val constraints2 = genConstraints(e2, tv2)(env)
          val topLevelConstraintis = topLevelConstraint(tv2)
          topLevelConstraintis ++ constraints1 ++ constraints2

        case Error(msg) =>
          // error is always of type Unit
          // error should have any type
          val tv = TypeVariable.fresh()
          val tv_msg = genConstraints(msg, tv)(env)

          val str_con = Constraint(tv, StringType, msg.position)

          topLevelConstraint(expected) ++ tv_msg ++ List(str_con)
      }
    }

    // Given a list of constraints `constraints`, replace every occurence of type variable
    //  with id `from` by type `to`.
    def subst_*(
        constraints: List[Constraint],
        from: Int,
        to: Type
    ): List[Constraint] = {
      constraints map { case Constraint(found, expected, pos) =>
        Constraint(subst(found, from, to), subst(expected, from, to), pos)
      }
    }

    // Do a single substitution.
    def subst(tpe: Type, from: Int, to: Type): Type = {
      tpe match {
        case TypeVariable(`from`) => to
        case other                => other
      }
    }

    // Solve the given set of typing constraints and report errors
    //  using `ctx.reporter.error` if they are not satisfiable.
    // We consider a set of constraints to be satisfiable exactly if they unify.
    def solveConstraints(constraints: List[Constraint]): Unit = {
      constraints match {
        case Nil => () // No constraints to solve

        case Constraint(found, expected, pos) :: more =>
          (found, expected) match {
            // Case 1: Both types are the same, no further action needed
            case (t1, t2) if t1 == t2 =>
              solveConstraints(more)

            // Case 2: `found` is a type variable, substitute it in the remaining constraints
            case (TypeVariable(id), tpe) =>
              solveConstraints(subst_*(more, id, tpe))

            // Case 3: `expected` is a type variable, substitute it in the remaining constraints
            case (tpe, TypeVariable(id)) =>
              solveConstraints(subst_*(more, id, tpe))

            // Case 4: Both are concrete types but do not match, report an error
            case (t1, t2) =>
              ctx.reporter.error(
                s"Type mismatch: expected $t2 but found $t1",
                pos
              )
          }
      }
    }

    // Putting it all together to type-check each module's functions and main expression.
    program.modules.foreach { mod =>
      mod.defs.collect { case FunDef(_, params, retType, body) =>
        val env = params.map { case ParamDef(name, tt) => name -> tt.tpe }.toMap
        solveConstraints(genConstraints(body, retType.tpe)(env))
      }

      val tv = TypeVariable.fresh()
      mod.optExpr.foreach(e => solveConstraints(genConstraints(e, tv)(Map())))
    }

    v

  }
}
