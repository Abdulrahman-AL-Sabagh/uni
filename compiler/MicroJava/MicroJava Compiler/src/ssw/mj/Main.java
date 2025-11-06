package ssw.mj;

import ssw.mj.impl.Parser;
import ssw.mj.impl.Scanner;
import ssw.mj.scanner.Token;

import java.io.Reader;

public class Main {
  private static final char invalidChar = (char) 65533;

  static void main() {
    var LF = '\n';
    Scanner scanner = new Scanner(Reader.of(" {i I i1 i_ i1I_i} "));
    var t = scanner.next();
    while (t.kind != Token.Kind.eof) {
        System.out.println(t);
        t = scanner.next();
      }

    //    Parser parser = new Parser(scanner);
    /*parser.parse();*/
    System.out.println(scanner.errors);


  }
}
