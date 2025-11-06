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



  public Token next() {
    // TODO Exercise UE-P-1: implementation of next method
    while (Character.isWhitespace(ch)) nextCh();
    var t = new Token(none, line, col);
    if (isDigit(ch)) return scanNumbers();
    if (isLetter(ch)) return scanNames();


    switch (ch) {
      case '.' -> {
        nextCh();
        t.kind = period;
      }

      case '~' -> {
        nextCh();
        t.kind = tilde;
      }
      case ';' -> {
        nextCh();
        t.kind = semicolon;
      }
      case ',' -> {
        nextCh();
        t.kind = comma;
      }
      case '{' -> {
        nextCh();
        t.kind = lbrace;
      }
      case '}' -> {
        nextCh();
        t.kind = rbrace;
      }
      case '[' -> {
        nextCh();
        t.kind = lbrack;
      }
      case ']' -> {
        nextCh();
        t.kind = rbrack;
      }
      case '(' -> {
        nextCh();
        t.kind = lpar;
      }
      case ')' -> {
        nextCh();
        t.kind = rpar;
      }
      case '>' -> {
        nextCh();
        t.kind = gtr;
        if (ch == '=') {
          t.kind = geq;
          nextCh();
        }

      }
      case '<' -> {
        nextCh();
        t.kind = lss;
        if (ch == '=') {
          t.kind = leq;
          nextCh();
        }
      }
      case '!' -> {
        nextCh();
        if (ch == '=') {
          t.kind = neq;
          nextCh();
        }
        else errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, '!');
      }
      case '|' -> {
        nextCh();
        if (ch == '|') {
          t.kind = or;
          nextCh();
        }
        else errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, '|');
      }
      case '&' -> {
        nextCh();
        if (ch == '&') {
          t.kind = and;
          nextCh();
        }
        else errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, '&');
      }
      case '/' -> {
        t.kind = slash;
        nextCh();
        if (ch == '=') {

          t.kind = slashas;
          nextCh();
        }

        if (ch == '/' && col == 2) {
          while (ch != LF && ch != EOF) nextCh();
          nextCh();
//          return next(); // continue scanning the next token
        }

        if (ch == '*') {
          nextCh();
          int nesting = 1;
          while (nesting > 0) {
            if (ch == EOF) {
              errors.error(t.line, t.col, Errors.Message.EOF_IN_COMMENT);
              break;
            }

            switch (ch) {
              case '/' -> {
                nextCh();
                if (ch == '*') {
                  nesting++;
                  nextCh();
                }
              }
              case '*' -> {
                nextCh();
                if (ch == '/') {
                  nesting--;
                  nextCh();
                }
              }
              default -> nextCh();
            }


          }
          return next();
        }
      }
      case '%' -> {
        t.kind = rem;
        nextCh();
        if (ch == '=') {
          t.kind = remas;
          nextCh();
        }
      }
      case '=' -> {
        nextCh();
        t.kind = assign;
        if (ch == '=') {
          t.kind = eql;
          nextCh();
        }
        nextCh();
      }

      case '+' -> {
        nextCh();
        t.kind = plus;
        switch (ch) {
          case '=' -> {
            t.kind = plusas;
            nextCh();
          }
          case '+' -> {
            t.kind = pplus;
            nextCh();
          }
        }
      }

      case '-' -> {
        nextCh();
        t.kind = minus;
        switch (ch) {
          case '=' -> {
            t.kind = minusas;
            nextCh();
          }
          case '-' -> {
            t.kind = mminus;
            nextCh();
          }
        }
      }

      case '*' -> {
        nextCh();
        t.kind = times;
        if (ch == '=') {
          t.kind = timesas;
          nextCh();
        }
      }

      case '\'' ->  t = handleCharConst();
      case '\\' -> {
        errors.error(line, col, Errors.Message.INVALID_CHAR, ch);
        nextCh();

        return t;
      }
      case EOF -> {
        t.kind = eof;
        nextCh();
      }

      default -> {

        if (ch < 32 || ch > 127) {
          errors.error(t.line, t.col, Errors.Message.INVALID_CHAR, ch);
          nextCh();
          return new Token(none, t.line, t.col);
        }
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
    t.numVal = 0;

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
      case '\\' -> {
        char escaped = handleCharConstEscape(t);
        if (escaped == '\0') {
          while (ch != EOF && ch != '\'') nextCh();
          if (ch == EOF) errors.error(t.line, t.col, Errors.Message.MISSING_QUOTE);
          else nextCh();
          return t;
        }
        ch = escaped;

      }
    }
    result.append(ch);
    nextCh();
    if (ch != '\'') {
      errors.error(t.line, t.col, Errors.Message.MISSING_QUOTE);
      return t;
    }
    nextCh();
    t.val = result.toString();
    t.numVal = (result.toString().charAt(0));
    return t;
  }

  private Token scanNumbers() {
    var t = new Token(number, line, col);
    var result = new StringBuilder();
    while (isDigit(ch)) {
      result.append(ch);
      nextCh();
    }


    try {
      t.numVal = Integer.parseInt(result.toString());
      t.val = result.toString();
    } catch (NumberFormatException e) {
      error(t, Errors.Message.BIG_NUM, result.toString());
    }
    return t;
  }


  private Token scanNames() {
    var t = new Token(ident, line, col);
    var result = new StringBuilder();

    do {
      result.append(ch);
      nextCh();
    } while (isLetter(ch) || isDigit(ch) || ch == '_');

    if (keywords.containsKey(result.toString())) {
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


  private boolean isLetter(char c) {
    return 'a' <= c && c <= 'z' || 'A' <= c && c <= 'Z';
  }

  private boolean isDigit(char c) {
    return '0' <= c && c <= '9';
  }

// ================================================
// ================================================
}
