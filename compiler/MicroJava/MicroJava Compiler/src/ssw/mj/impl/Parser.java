package ssw.mj.impl;

import ssw.mj.Errors;
import ssw.mj.Errors.Message;
import ssw.mj.scanner.Token;

import java.util.BitSet;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static ssw.mj.Errors.Message.*;
import static ssw.mj.scanner.Token.Kind.*;

public final class Parser {

  /**
   * Maximum number of global variables per program
   */
  private static final int MAX_GLOBALS = 32767;

  /**
   * Maximum number of fields per class
   */
  private static final int MAX_FIELDS = 32767;

  /**
   * Maximum number of local variables per method
   */
  private static final int MAX_LOCALS = 127;

  /**
   * Last recognized token;
   */
  private Token t;

  /**
   * Lookahead token (not recognized).)
   */
  private Token la;

  /**
   * Shortcut to kind attribute of lookahead token (la).
   */
  private Token.Kind sym;

  /**
   * According scanner
   */
  public final Scanner scanner;

  /**
   * According code buffer
   */
  public final Code code;

  /**
   * According symbol table
   */
  public final Tab tab;

  public Parser(Scanner scanner) {
    this.scanner = scanner;
    tab = new Tab(this);
    code = new Code(this);
    // Pseudo token to avoid crash when 1st symbol has scanner error.
    la = new Token(none, 1, 1);
  }


  /**
   * Reads ahead one symbol.
   */
  private void scan() {
    t = la;
    la = scanner.next();
    sym = la.kind;
  }

  /**
   * Verifies symbol and reads ahead.
   */
  private void check(Token.Kind expected) {
    if (sym == expected) {
      scan();
    } else {
      error(TOKEN_EXPECTED, expected);
    }
  }

  /**
   * Adds error message to the list of errors.
   */
  public void error(Message msg, Object... msgParams) {
    // TODO Exercise UE-P-3: Replace panic mode with error recovery (i.e., keep track of error distance)
    // TODO Exercise UE-P-3: Hint: Replacing panic mode also affects scan() method
    scanner.errors.error(la.line, la.col, msg, msgParams);
    throw new Errors.PanicMode();
  }

  /**
   * Starts the analysis.
   */
  public void parse() {
    scan(); // scan first symbol, initializes look-ahead
    Program(); // start analysis
    check(eof);
  }


  // ===============================================
  // TODO Exercise UE-P-2: Implementation of parser
  // TODO Exercise UE-P-3: Error recovery methods
  // TODO Exercise UE-P-4: Symbol table handling
  // TODO Exercise UE-P-5-6: Code generation
  // ===============================================

  // TODO Exercise UE-P-3: Error distance

  // TODO Exercise UE-P-2 + Exercise 3: Sets to handle certain first, follow, and recover sets
  private static final Set<Token.Kind> firstAssignOp;
  private static final Set<Token.Kind> firstRelOp;
  private static final Set<Token.Kind> firstFactor;
  private static final Set<Token.Kind> firstExpr;
  private static final Set<Token.Kind> firstMulOP;
  private static final Set<Token.Kind> followDesignator;

  static {
    firstAssignOp = EnumSet.of(
            assign,
            plusas,
            minusas,
            timesas,
            slashas,
            remas);
    firstRelOp = EnumSet.of(
            eql,
            neq,
            lss,
            leq,
            gtr,
            geq
    );
    firstFactor = EnumSet.of(
            ident,
            number,
            charConst,
            new_,
            lpar
    );

    firstExpr = EnumSet.of(minus);
    firstExpr.addAll(firstFactor);

    firstMulOP = EnumSet.of(times, slash, rem);

    followDesignator = EnumSet.of(
            lpar,
            pplus,
            mminus
    );

    followDesignator.addAll(firstAssignOp);

    // Initialize first and follow sets.

  }

  // ---------------------------------

  // TODO Exercise UE-P-2: One top-down parsing method per production

  /**
   * Program = <br>
   * "program" ident <br>
   * { ConstDecl | VarDecl | ClassDecl } <br>
   * "{" { MethodDecl } "}" .
   */

  private void Type() {
    check(ident);
    if (sym == lbrack) {
      scan();
      check(rbrack);
    }
  }

  private void ConstDecl() {
    check(final_);
    Type();
    check(ident);
    check(assign);
    switch (sym) {
      case number, charConst -> scan();
      default -> error(INVALID_CONST_TYPE);
    }
    check(semicolon);
  }

  private void VarDecl() {
    Type();
    check(ident);
    while (sym == comma) {
      scan();
      check(ident);
    }
    check(semicolon);
  }

  private void ClassDecl() {
    check(class_);
    check(ident);
    check(lbrace);
    do VarDecl(); while (sym == ident);
    check(rbrace);
  }

  private void FormPars() {
    Type();
    check(ident);
    while (sym == comma) {
      scan();
      Type();
      check(ident);
    }
  }

  private void MethodDecl() {
    switch (sym) {
      case ident -> Type();
      case void_ -> scan();
      default -> error(INVALID_METHOD_DECL);
    }
    check(ident);
    check(lpar);
    while (sym != rpar) FormPars();
    check(rpar);
    while (sym != lbrace) VarDecl();
    Block();
  }

  private void Block() {
    check(lbrace);
    while (sym != rbrace && sym != eof) Statement();
    check(rbrace);
  }

  private void Designator() {
    check(ident);
    while (sym == period || sym == lbrack) {
      if (sym == lbrack) {
        scan();
        if (sym == tilde) scan();
        Expr();
        check(rbrack);
      } else {
        check(period);
        check(ident);
      }
    }
  }

  private void Expr() {
    if (sym == minus) scan();
    Term();
    while (sym == plus || sym == minus) {
      AddOp();
      Term();
    }
  }

  private void Term() {
    if (!firstFactor.contains(sym)) error(INVALID_FACTOR);
    Factor();
    while (firstMulOP.contains(sym)) {
      MulOp(); // check the method
      Factor();
    }
  }

  private void MulOp() {
    if (!firstMulOP.contains(sym)) error(INVALID_MUL_OP);
    scan();
  }

  private void AddOp() {
    if (sym != plus && sym != minus) {
      error(INVALID_ADD_OP);
    } else {
      scan();
    }
  }

  private void Factor() {
    if (!firstFactor.contains(sym)) {
      error(INVALID_FACTOR);
    }
    switch (sym) {
      case ident -> {
        Designator();
        if (sym == lpar) ActPars();
      }
      case number, charConst -> scan();
      case new_ -> {
        scan();
        check(ident);
        if (sym == lbrack) {
          scan();
          Expr();
          check(rbrack);
        }
      }
      case lpar -> {
        scan();
        Expr();
        check(rpar);
      }
    }
  }

  private void ActPars() {
    check(lpar);
    if (firstExpr.contains(sym)) {
      Expr();
      while (sym == comma) {
        scan();
        Expr();
      }
    }
    check(rpar);
  }

  private void Statement() {
    switch (sym) {
      case ident -> {
        Designator();
        if (!followDesignator.contains(sym)) error(INVALID_DESIGNATOR_STATEMENT);
        if (firstAssignOp.contains(sym)) {
          AssignOp();
          Expr();
          check(semicolon);
          return;
        }
        switch (sym) {
          case lpar -> {
            ActPars();
            check(semicolon);
          }
          case pplus, mminus -> {
            scan();
            check(semicolon);
          }

          default -> error(INVALID_STATEMENT, sym);
        }
      }
      case if_ -> {
        scan();
        check(lpar);
        Condition();
        check(rpar);
        Statement();
        if (sym == else_) {
          check(else_);
          Statement();
        }
      }
      case while_ -> {
        scan();
        check(lpar);
        Condition();
        check(rpar);
        Statement();
      }
      case break_ -> {
        scan();
        check(semicolon);
      }
      case return_ -> {
        scan();
        if (firstExpr.contains(sym)) Expr();
        check(semicolon);
      }
      case read -> {
        scan();
        check(lpar);
        Designator();
        check(rpar);
        check(semicolon);
      }
      case print -> {
        scan();
        check(lpar);
        Expr();
        if (sym == comma) {
          scan();
          check(number);
        }
        check(rpar);
        check(semicolon);
      }
      case lbrace -> Block();
      case semicolon -> scan();
    }
  }

  private void AssignOp() {
    if (!firstAssignOp.contains(sym)) error(INVALID_ASSIGN_OP);
    scan();

  }

  private void Condition() {
    CondTerm();
    while (sym == or) {
      scan();
      CondTerm();
    }
  }

  private void CondTerm() {
    CondFact();
    while (sym == and) {
      scan();
      CondFact();
    }
  }

  private void CondFact() {
    Expr();
    Relop();
    Expr();
  }

  private void Relop() {
    if (!firstRelOp.contains(sym)) {
      error(INVALID_REL_OP);
    }
    scan();
  }


  private void Program() {
    // TODO Exercise UE-P-2
    check(program);
    check(ident);
    while (sym != lbrace) {
      switch (sym) {
        case final_ -> ConstDecl();
        case class_ -> ClassDecl();
        case ident -> VarDecl();
      }
    }
    scan();
    while (sym != rbrace) MethodDecl();
    scan();


  }

  // ...

  // ------------------------------------

  // TODO Exercise UE-P-3: Error recovery methods: recoverDecl, recoverMethodDecl and recoverStat (+ TODO Exercise UE-P-5: Check idents for Type kind)

  // ====================================
  // ====================================
}