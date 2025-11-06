package ssw.mj.impl;

import ssw.mj.Errors;
import ssw.mj.scanner.Token;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import static ssw.mj.scanner.Token.Kind.*;

public class Scanner {

  // Scanner Skeleton - do not rename fields / methods !
  private static final char EOF = (char) -1;
  private static final char LF = '\n';
  private static final char CR = '\r';
  private static final char NULL = '\0';
  /**
   * Input data to read from.
   */
  private final Reader in;

  /**
   * Lookahead character. (= next (unhandled) character in the input stream)
   */
  private char ch;

  /**
   * Current line in input stream.
   */
  private int line;

  /**
   * Current column in input stream.
   */
  private int col;

  /**
   * According errors object.
   *
   */

  public final Errors errors;

  public Scanner(Reader r) {
    // store reader
    in = r;

    // initialize error handling support
    errors = new Errors();

    line = 1;
    col = 0;
    nextCh(); // read 1st char into ch, incr col to 1
  }

  /**
   * Adds error message to the list of errors.
   */
  public final void error(Token t, Errors.Message msg, Object... msgParams) {
    errors.error(t.line, t.col, msg, msgParams);

    // reset token content (consistent JUnit tests)
    t.numVal = 0;
    t.val = null;
  }


  // ================================================
  // TODO Exercise UE-P-1: Implement Scanner (next() + private helper methods)
  // ================================================

  // TODO Exercise UE-P-1: Keywords
  /**
   * Mapping from keyword names to appropriate token codes.
   */
  private static final Map<String, Token.Kind> keywords;

  static {
    keywords = new HashMap<>() {{
      put("new", new_);
      put("program", program);
      put("class", class_);
      put("if", if_);
      put("else", else_);
      put("while", while_);
      put("return", return_);
      put("read", read);
      put("print", print);
      put("break", break_);
      put("void", void_);
      put("final", final_);
    }};
  }

  /**
   * Returns next token. To be used by parser.
   */

  private boolean isWhiteLineOrEndOfFile() {
    return ch <= ' ' || ch == EOF;
  }

  private Token parsePlusRelatedOperators() {
    var t = new Token(plus, line, col);
    nextCh();
    switch (ch) {
      case '=' -> {
        nextCh();
        t.kind = plusas;
      }
      case '+' -> {
        nextCh();
        t.kind = pplus;
      }
    }
    return t;
  }

  private Token handleRemainderRelatedOperators() {
    var t = new Token(rem, line, col);
    nextCh();
    switch (ch) {
      case '=' -> {
        nextCh();
        t.kind = remas;
      }
    }
    return t;
  }


  private Token handleMinusSignRelatedOperators() {
    var t = new Token(minus, line, col);
    nextCh();
    switch (ch) {
      case '-' -> {
        nextCh();
        t.kind = mminus;
      }
      case '=' -> {
        nextCh();
        t.kind = minusas;
      }
    }
    return t;
  }

  private Token handleMultiplyRelatedOperators() {
    var t = new Token(times, line, col);
    nextCh();
    if (ch == '=') {
      nextCh();
      t.kind = timesas;
    }
    return t;
  }

 /* private Token handleOpenBracket(Token.Kind openBracket, Token.Kind closedBracket) {
        var t = new Token(openBracket,line,col);
        nextCh();
        while (ch != closedBracket.label().charAt(0)) {
          next();
          if (ch == EOF) {

          }
        }

  }*/

  // private Token handleOperatorsAndSpecialCharacters(Token.Kind kind, Set<Token.Kind> otherPossibleOperators, Set<Exception>) {}

  private Token simpleToken(Token.Kind kind) {
    var t = new Token(kind, line, col);
    nextCh();
    return t;
  }

  private Token tokensWithOptionalEqualSign(Token.Kind kind, Token.Kind kind2) {
    var t = new Token(kind, line, col);
    nextCh();
    if (ch == '=') {
      t.kind = kind2;
      nextCh();

    }
    return t;
  }

  private Token twoSignsToken(Token.Kind kind) {
    var t = new Token(kind, line, col);
    var symbol = kind.label().charAt(0);
    nextCh();
    if (ch != kind.label().charAt(0)) {
      t.kind = none;
      errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, symbol);
    } else {
      t.kind = kind;
      nextCh();
    }

    return t;
  }


  public Token next() {
    // TODO Exercise UE-P-1: implementation of next method
    while (ch <= ' ') {
      nextCh();
    }
    var t = new Token(none, line, col);

    switch (ch) {
      case NULL:
        nextCh();
        errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, ch);
        t.kind = none;
        return t;
      case '.':
        return simpleToken(period);
      case '~':
        return simpleToken(tilde);
      case ';':
        return simpleToken(semicolon);
      case ',':
        return simpleToken(comma);
      case '{':
        return simpleToken(lbrace);
      case '}':

        return simpleToken(rbrace);
      case '[':
        return simpleToken(lbrack);
      case ']':
        return simpleToken(rbrack);
      case '(':
        return simpleToken(lpar);
      case ')':
        return simpleToken(rpar);
      case '>':
        return tokensWithOptionalEqualSign(gtr, geq);
      case '<':
        return tokensWithOptionalEqualSign(lss, leq);

      case '!':
        t = new Token(none, line, col);
        nextCh();
        if (ch == '=') {
          nextCh();
          t.kind = neq;
        } else {
          errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, '!');
        }
        return t;
      case '|':
        return twoSignsToken(or);
      case '&':
        return twoSignsToken(and);
      case '/':
        int startCol = col;
        nextCh(); 
        if (ch == '=') {
          nextCh();
          return new Token(slashas, line, startCol);
        }

        if (ch == '/' && col == 1) {
          while (ch != LF && ch != EOF) nextCh();
          nextCh(); 
          return next(); 
        }

        if (ch == '*') {
          nextCh();
          int nesting = 1; 
          while (nesting > 0) {
            if (ch == EOF) {
              errors.error(t.line, t.col, Errors.Message.EOF_IN_COMMENT);
              break;
            }
            if (ch == '/') {
              nextCh();
              if (ch == '*') {
                nesting++;
                nextCh();
              }
            } else if (ch == '*') {
              nextCh();
              if (ch == '/') {
                nesting--;
                nextCh();
              }
            } else {
              nextCh();
            }
          }
          return next();         }

        
        return new Token(slash, line, startCol);
      case '%':
        return handleRemainderRelatedOperators();
      case '=':
        t = new Token(assign, line, col);
        nextCh();
        if (ch == '=') {
          t.kind = eql;
        }
        nextCh();
        return t;


      case '+':
        return parsePlusRelatedOperators();

      case '-':
        return handleMinusSignRelatedOperators();


      case '*':
        return handleMultiplyRelatedOperators();


      case '\'':
        return handleCharConst();

      case '\\':
        errors.error(line, col, Errors.Message.INVALID_CHAR, ch);
        nextCh();
        return t;
      case EOF:
        t = new Token(eof, line, col);
        nextCh();
        return t;
      default:
        if (isDigit(ch)) {
          t = scanNumbers(false);
          ;
          return t;
        }
        if (isLetter(ch)) {
          t = scanNames();
          return t;
        }
        if (ch < 32 || ch > 127) {
          errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, ch);
          nextCh();
          return new Token(none, t.line, t.col);
        }


    }
    return t;
  }

  private char handleCharConstEscape(Token t) {
    nextCh();
    char value = '\0';
    switch (ch) {
      case '\\' -> value = '\\';
      case 'n' -> value = '\n';
      case 'r' -> value = '\r';
      case '\'' -> value = '\'';
      default -> errors.error(t.line, t.col, Errors.Message.UNDEFINED_ESCAPE, String.format("%c", ch));
    }

    return value;
  }

  private Token handleCharConst() {
    var t = new Token(charConst, line, col);
    var result = new StringBuilder();

    nextCh();
    t.val = '\0' + "";

    switch (ch) {
      case LF -> {
        errors.error(t.line, t.col, Errors.Message.ILLEGAL_LINE_END);
        nextCh();
        return t;
      }
      case EOF -> {
        errors.error(line, t.col, Errors.Message.EOF_IN_CHAR);
        return t;
      }
      case CR -> {
        errors.error(line, t.col, Errors.Message.ILLEGAL_LINE_END);
        return t;
      }
      case '\'' -> {
        errors.error(t.line, t.col, Errors.Message.EMPTY_CHARCONST);
        nextCh();
        return t;
      }
    }


    while (ch != '\'') {

      if (!isDigit(ch) && !isLetter(ch) && !result.isEmpty() || ch == EOF) {
        errors.error(t.line, t.col, Errors.Message.MISSING_QUOTE);
        return t;
      }
      if (result.length() == 1) {

        while (ch != '\'' && ch != EOF) nextCh();
        nextCh();
        errors.error(t.line, t.col, Errors.Message.MISSING_QUOTE);
        return t;
      }

      switch (ch) {
        case '\\':
          char escaped = handleCharConstEscape(t);
          if (escaped == '\0') {
            t.numVal = 0;
            t.val = '\0' + "";
            nextCh();
            if (ch != '\'') {
              errors.error(t.line, t.col, Errors.Message.MISSING_QUOTE);
            }
            do {
              nextCh();
            } while (ch == '\'');
            return t;
          }
          result.append(escaped);
          nextCh();
          continue;

      }

      result.append(ch);
      nextCh();
    }

    nextCh();
    t.val = result.toString();
    t.numVal = (result.toString().charAt(0));
    return t;
  }

  private Token scanNumbers(boolean hasMinus) {
    var t = new Token(number, line, col);
    var result = new StringBuilder(hasMinus ? "-" : "");
    if (hasMinus) nextCh();
    while (!isWhiteLineOrEndOfFile()) {
      if (!isDigit(ch)) {
        break;
      }
      result.append(ch);
      nextCh();
    }

    try {
      t.numVal = Integer.parseInt(result.toString());
      t.val = result.toString();
    } catch (NumberFormatException e) {
      t.val = null;
      errors.error(t.line, t.col, Errors.Message.BIG_NUM, result.toString());

    }
    return t;
  }


  private boolean isInNameGrammer() {
    return isDigit(ch) || isLetter(ch) || ch == '_';
  }

  private Token scanNames() {
    var t = new Token(ident, line, col);
    var result = new StringBuilder();
    while (!isWhiteLineOrEndOfFile()) {

      if (!isDigit(ch) && !isLetter(ch) && ch != '_') {
        break;
      }
      if (ch == LF) {
        errors.error(t.line, t.col, Errors.Message.ILLEGAL_LINE_END);
        return t;
      }
      result.append(ch);
      nextCh();


    }

    if (keywords.keySet().contains(result.toString())) {
      t.kind = keywords.get(result.toString());
    }
    t.val = result.toString();
    return t;

  }

  private void nextCh() {
    try {
      ch = (char) in.read();

      this.col++;
      if (ch == LF) {
        this.line++;
        this.col = 0;
      }
    } catch (IOException e) {
      ch = EOF;
    }
    // TODO Exercise UE-P-1: implementation of nextCh method and other private helper methods
  }

// TODO Exercise UE-P-1: private helper methods used by next(), as discussed in the exercise

// -----------------------------------------------

  private String readLetters() {
    return "";
  }

  private String readDigit() {
    return "";

  }

  private boolean isLetter(char c) {
    return 'a' <= c && c <= 'z' || 'A' <= c && c <= 'Z';
  }

  private boolean isDigit(char c) {
    return '0' <= c && c <= '9';
  }

// ================================================
// ================================================
}
