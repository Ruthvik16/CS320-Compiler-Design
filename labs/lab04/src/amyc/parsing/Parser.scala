// package amyc
// package parsing

// import scala.language.implicitConversions

// import amyc.ast.NominalTreeModule._
// import amyc.utils._
// import Tokens._
// import TokenKinds._

// import scallion._

// // The parser for Amy
// object Parser extends Pipeline[Iterator[Token], Program]
//   with Parsers {

//   type Token = amyc.parsing.Token
//   type Kind = amyc.parsing.TokenKind

//   import Implicits._

//   override def getKind(token: Token): TokenKind = TokenKind.of(token)

//   val eof: Syntax[Token] = elem(EOFKind)
//   def op(string: String): Syntax[Token] = elem(OperatorKind(string))
//   def kw(string: String): Syntax[Token] = elem(KeywordKind(string))

//   implicit def delimiter(string: String): Syntax[Token] = elem(DelimiterKind(string))

//   // An entire program (the starting rule for any Amy file).
//   lazy val program: Syntax[Program] = many1(many1(module) ~<~ eof).map(ms => Program(ms.flatten.toList).setPos(ms.head.head))

//   // A module (i.e., a collection of definitions and an initializer expression)
//   lazy val module: Syntax[ModuleDef] = (kw("object") ~ identifier ~ many(definition) ~ opt(expr) ~ kw("end") ~ identifier).map {
//     case obj ~ id ~ defs ~ body ~ _ ~ id1 =>
//       if (id == id1)
//         ModuleDef(id, defs.toList, body).setPos(obj)
//       else
//         throw new AmycFatalError("Begin and end module names do not match: " + id + " and " + id1)
//   }

//   // An identifier.
//   val identifier: Syntax[String] = accept(IdentifierKind) {
//     case IdentifierToken(name) => name
//   }

//   // An identifier along with its position.
//   val identifierPos: Syntax[(String, Position)] = accept(IdentifierKind) {
//     case id@IdentifierToken(name) => (name, id.position)
//   }

//   // A definition within a module.
//   lazy val definition: Syntax[ClassOrFunDef] =
//     functionDefinition | abstractClassDefinition | caseClassDefinition

//   lazy val functionDefinition: Syntax[ClassOrFunDef] =
//     (kw("def") ~ identifier ~ "("
//       ~ parameters ~ ")" ~ ":"
//       ~ typeTree ~ "=" ~ "{" ~ expr ~ "}" ).map{
//       case kkw ~ name ~ _ ~ params ~ _ ~ _ ~ retType ~ _ ~ _ ~ body ~ _ => 
//         FunDef(name, params, retType, body).setPos(kkw)
//     }

//   lazy val abstractClassDefinition: Syntax[ClassOrFunDef] =
//     (kw("abstract") ~ kw("class") ~ identifier).map {
//       case ab ~ _ ~ id => AbstractClassDef(id).setPos(ab)
//     }

//   lazy val caseClassDefinition: Syntax[ClassOrFunDef] =
//     (kw("case") ~ kw("class") ~ identifier
//       ~ "(" ~ parameters ~ ")"
//       ~ kw("extends") ~ identifier).map {
//       case cs ~ _ ~ name ~ _ ~ fields ~ _ ~ _ ~ parent => 
//         CaseClassDef(name, fields.map(_._2), parent).setPos(cs)
//     }


//   // A list of parameter definitions.
//   lazy val parameters: Syntax[List[ParamDef]] = repsep(parameter, ",").map(_.toList)

//   // A parameter definition, i.e., an identifier along with the expected type.
//   lazy val parameter : Syntax[ParamDef] =
//     (identifierPos ~ ":" ~ typeTree).map{
//       case (id, idPos) ~ _ ~ ttype => ParamDef(id, ttype).setPos(idPos) //why does thi error? TODO
//     }

//   // A type expression.
//   lazy val typeTree : Syntax[TypeTree] = primitiveType | identifierType

//   // A built-in type (such as `Int`).
//   val primitiveType: Syntax[TypeTree] = (accept(PrimTypeKind) {
//     case tk@PrimTypeToken(name) => TypeTree(name match {
//       case "Unit" => UnitType
//       case "Boolean" => BooleanType
//       case "Int" => IntType
//       case "String" => StringType
//       case _ => throw new java.lang.Error("Unexpected primitive type name: " + name)
//     }).setPos(tk)
//   } ~ opt("(" ~ literal ~ ")")).map {
//     case (prim@TypeTree(IntType)) ~ Some(_ ~ IntLiteral(32) ~ _) => prim
//     case TypeTree(IntType) ~ Some(_ ~ IntLiteral(width) ~ _) =>
//       throw new AmycFatalError("Int type can only be used with a width of 32 bits, found : " + width)
//     case TypeTree(IntType) ~ Some(_ ~ lit ~ _) =>
//       throw new AmycFatalError("Int type should have an integer width (only 32 bits is supported)")
//     case TypeTree(IntType) ~ None =>
//       throw new AmycFatalError("Int type should have a specific width (only 32 bits is supported)")
//     case prim ~ Some(_) =>
//       throw new AmycFatalError("Only Int type can have a specific width")
//     case prim ~ None => prim
//   }

//   // A user-defined type (such as `List`).
//   lazy val identifierType: Syntax[TypeTree] =
//     (identifierPos ~ opt("." ~ identifier)).map{
//       case (q, qPos) ~ Some(_ ~ nq) => TypeTree(ClassType(QualifiedName(Some(q), nq))).setPos(qPos)
//       case (nq, nqPos) ~ None => TypeTree(ClassType(QualifiedName(None, nq))).setPos(nqPos)
//     }

//   // An expression.
//   // TODO: Add the other flavours of expression.
//   // HINT: You can use `operators` to take care of associativity and precedence
//   // Takes care of val, ;
//   // TODO: make e.g val a = 5; val b = 3; 2 possible.
//   lazy val expr: Syntax[Expr] = recursive{
//     operators(topHelper)(
//       seq.is(RightAssociative)
//     ){
//       case (a , o , b) =>
//         a match {
//           // val ... matchmaybe on left
//           case Let(vdef,l,_) =>
//             b match {
//               // case Let => throw AmycFatalError("Invalid val definition: another val definition found as left-hand operand")
//               case lb => Let(vdef, l, lb).setPos(vdef)
//             }
//           // just matchmaybe on left
//           case l =>
//             b match {
//               // case Let => throw AmycFatalError("Construct of the form \"val _ matchMaybe ; (matchMaybe ; val ...)\" : right-hand val on the right should already have been evaluated, we shouldn't be here")
//               case lb => Sequence(l, lb).setPos(l)
//             }
//         }
//     }
//   }

//   // Contains ; operator, wouldn't call this simple.
//   lazy val valExpr: Syntax[Expr] = recursive {
//     (kw("val") ~ parameter ~ "=" ~ subExpr ~ ";" ~ subExpr).map{
//       case kvl ~ prmdef ~ _ ~ vl ~ _ ~ bd => Let(prmdef, vl, bd).setPos(kvl)
//     }
//   }

//   lazy val topHelper: Syntax[Expr] = recursive {
//     (opt(valDef) ~ matchMaybe).map{
//       case Some(vd) ~ mm => Let(vd, mm,mm)   // Duplicating mm, just a hack for returning an expression
//       case None ~ mm => mm
//     }
//   }

//   lazy val valDef : Syntax[ParamDef] = 
//     (kw("val") ~ parameter ~ "=").map{
//       case kkw ~ param ~ _ => param.setPos(kkw)
//   }

//   // lazy val valDef : Syntax[ParamDef] = {
//   //   kw("val").skip ~ parameter ~ "=".skip
//   // }


//   // takes care of match, if.
//   // Repeated matches handled through expansion
//   /*
//   lazy val matchChain: Syntax[Expr] = recursive {
//   }
//    */

//   lazy val matchR: Syntax[List[MatchCase]] = recursive {
//     (kw("match") ~ "{" ~ many1(matchCase) ~ "}").map{
//       case _ ~ _ ~ cases ~ _ => cases.toList
//     }
//   }

//   lazy val matchMaybe: Syntax[Expr] = recursive {
//     ((ifExpr | binExpr) ~ many(matchR)).map{
//       case scrut ~ ls =>
//         ls.foldLeft(scrut){
//           (scr, cl) => Match(scr, cl).setPos(scr).setPos(scrut)
//         }
//     }
//   }

//   lazy val ifExpr: Syntax[Expr] = recursive {
//     (kw("if") ~ "(" ~ expr ~ ")" ~ "{" ~ expr ~ "}" ~ kw("else") ~ "{" ~ expr ~ "}").map{
//       case ff ~ _ ~ cond ~ _ ~ _ ~ thn ~ _ ~ _ ~ _ ~ els ~ _ => Ite(cond, thn, els).setPos(ff)
//     }
//   }

//   val plus: Syntax[Token] = op("+")
//   val minus: Syntax[Token]  = op("-")
//   val times: Syntax[Token]  = op("*")
//   val div: Syntax[Token]  = op("/")
//   val mod: Syntax[Token]  = op("%")
//   val lt: Syntax[Token]  = op("<")
//   val le: Syntax[Token]  = op("<=")
//   val and: Syntax[Token]  = op("&&")
//   val or: Syntax[Token]  = op("||")
//   val eq : Syntax[Token] = op("==")
//   val concat: Syntax[Token]  = op("++")
//   val seq: Syntax[Token]  = delimiter(";")
//   val not : Syntax[Token] = op("!")

//   // NEW
//   lazy val binExpr : Syntax[Expr] = recursive{
//     operators(subExpr)( //https://epfl-lara.github.io/scallion/scallion/Operators.html
//       (times | div | mod).is(LeftAssociative),
//       (plus | minus | concat).is(LeftAssociative),
//       (le | lt).is(LeftAssociative),
//       eq.is(LeftAssociative),
//       and.is(LeftAssociative),
//       or.is(LeftAssociative),
//     ){
//       case (a , o , b) =>
//         o match {
//         case OperatorToken(tk) =>
//           b match {
//             // Does not work with how parenthases are handled
//             // case l:Let => throw new AmycFatalError("Error: Let expression cannot be used as right-hand of binary operator.")
//             case _ => ()
//           }
//           tk match {
//             case "+" => Plus(a, b).setPos(a)
//             case "-" => Minus(a, b).setPos(a)
//             case "*" => Times(a, b).setPos(a)
//             case "/" => Div(a, b).setPos(a)
//             case "%" => Mod(a, b).setPos(a)
//             case "<" => LessThan(a, b).setPos(a)
//             case "<=" => LessEquals(a, b).setPos(a)
//             case "&&" => And(a, b).setPos(a)
//             case "||" => Or(a, b).setPos(a)
//             case "==" => Equals(a, b).setPos(a)
//             case "++" => Concat(a, b).setPos(a)
//           }
//         case _ => Error(StringLiteral("Illegal binary operator. Compiler should have caught this.")).setPos(a)
//       }
//     }
//   }

//   lazy val subExpr: Syntax[Expr] = recursive {
//     simpleExpr | unExpr
//   }

//   // NEW
//   lazy val unExpr : Syntax[Expr] = recursive {
//      ((minus | not) ~ simpleExpr).map{
//       case o ~ a => o match {
//         case OperatorToken("-") => Neg(a).setPos(o)
//         case OperatorToken("!") => Not(a).setPos(o)
//         case _ => throw AmycFatalError("Illegal unary operator. Compiler should have caught this.")
//       }
//     }
//   }

//   // HINT: It is useful to have a restricted set of expressions that don't include any more operators on the outer level.
//   lazy val simpleExpr: Syntax[Expr] =
//     literal.up[Expr] | variableOrCall | errExpr | parOrUnitExpr

//   lazy val variableOrCall: Syntax[Expr] =
//     (identifierPos ~ opt(opt("." ~ identifier) ~ "(" ~ args ~ ")")).map{
//       case (id, idPos) ~ None => Variable(id).setPos(idPos)
//       case (q, qPos) ~ Some(Some(_ ~ nq) ~ _ ~ aargs ~ _) => Call(QualifiedName(Some(q), nq), aargs.toList).setPos(qPos)
//       case (nq, nqPos) ~ Some(None ~ _ ~ aargs ~ _) => Call(QualifiedName(None, nq), aargs.toList).setPos(nqPos)
//     }

//   lazy val errExpr: Syntax[Expr] = recursive {
//     (kw("error") ~ "(" ~ expr ~ ")").map{
//       case e ~ _ ~ xpr ~ _ => Error(xpr).setPos(e)
//     }
//   }

//   lazy val parOrUnitExpr: Syntax[Expr] = recursive {
//     // expr is not nullable
//     ("(" ~ opt(expr) ~ ")").map{
//       case a ~ None ~ _ => UnitLiteral().setPos(a)
//       case a ~ Some(xpr) ~ _ => xpr.setPos(a)
//     }
//   }

//   // A (NOTE: non-unit) literal expression.
//   lazy val literal: Syntax[Literal[?]] =
//     accept(LiteralKind) {
//       case o@IntLitToken(i) => IntLiteral(i).setPos(o)
//       case o@BoolLitToken(b) => BooleanLiteral(b).setPos(o)
//       case o@StringLitToken(s) => StringLiteral(s).setPos(o)
//     }
//   // ???

//   // NEW
//   lazy val matchCase: Syntax[MatchCase] = {
//     (kw("case") ~ pattern ~ "=>" ~ expr).map{
//       case ps ~ ptrn ~ _ ~ xpr => MatchCase(ptrn, xpr).setPos(ps)
//     }
//   }

//   // A pattern as part of a mach case.
//   lazy val pattern: Syntax[Pattern] = recursive {
//     caseClassOrIdPattern | literalPattern | wildPattern 
//   }
//   // ???

//   lazy val literalPattern: Syntax[Pattern] =
//     (("(" ~ ")").map{
//       case a ~ _ => UnitLiteral().setPos(a)
//     } | literal).map (a => LiteralPattern(a).setPos(a))

//   lazy val wildPattern: Syntax[Pattern] =
//     kw("_").map(a => WildcardPattern().setPos(a))

//   lazy val caseClassOrIdPattern: Syntax[Pattern] = recursive {
//     (identifierPos ~ opt(opt("." ~ identifier) ~ "(" ~ patterns ~ ")")).map{
//       case (qual, qualPos) ~ Some(Some(_ ~ nq) ~ _ ~ ptrn ~ _) => CaseClassPattern(QualifiedName(Some(qual), nq), ptrn.toList).setPos(qualPos)
//       case (nq, nqPos) ~ Some(None ~ _ ~ ptrn ~ _) => CaseClassPattern(QualifiedName(None, nq), ptrn.toList).setPos(nqPos)
//       case (id, pos) ~ None => IdPattern(id).setPos(pos)
//     }
//   }

//   // NEW
//   lazy val patterns: Syntax[Seq[Pattern]] =
//     recursive {
//       repsep(pattern, ",")
//     }

//   lazy val args: Syntax[Seq[Expr]] = repsep(expr, ",")


//   // Ensures the grammar is in LL(1)
//   lazy val checkLL1: Boolean = {
//     if (program.isLL1) {
//       true
//     } else {
//       // Set `showTrails` to true to make Scallion generate some counterexamples for you.
//       // Depending on your grammar, this may be very slow.
//       //val showTrails = false
//       val showTrails = true
//       debug(program, showTrails)
//       false
//     }
//   }

//   override def run(ctx: Context)(tokens: Iterator[Token]): Program = {
//     import ctx.reporter._
//     if (!checkLL1) {
//       ctx.reporter.fatal("Program grammar is not LL1!")
//     }

//     val parser = Parser(program)

//     parser(tokens) match {
//       case Parsed(result, rest) => result
//       case UnexpectedEnd(rest) => fatal("Unexpected end of input.")
//       case UnexpectedToken(token, rest) => fatal("Unexpected token: " + token + ", possible kinds: " + rest.first.map(_.toString).mkString(", "))
//     }
//   }
// }