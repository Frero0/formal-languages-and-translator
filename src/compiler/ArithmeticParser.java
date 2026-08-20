import java.io.*;

public final class ArithmeticParser {
  private Lexer lex;
  private BufferedReader pbr;
  private Token look;

  public ArithmeticParser(Lexer l, BufferedReader br) {
    lex = l;
    pbr = br;
    move();
  }

  void move() {
    look = lex.lexical_scan(pbr);
  }

  void error(String s) {
    throw new IllegalArgumentException("Near line " + lex.line + ": " + s);
  }

  void match(int t) {
    if (look.tag == t) {
      if (look.tag != Tag.EOF) move();
    } else error("syntax error");
  }

  public void start() {

    if (look.tag == '(' || look.tag == Tag.NUM) {
      expr();
      match(Tag.EOF);
    } else {

      error("Expected '(' or a number at the beginning of the expression.");
    }
  }

  private void expr() {
    switch (look.tag) {
      case '(':
      case Tag.NUM:
        term();
        exprp();
        break;

      default:
        error("expr");
    }
  }

  private void exprp() {
    switch (look.tag) {
      case '+':
        match('+');
        term();
        exprp();
        break;
      case '-':
        match('-');
        term();
        exprp();
        break;
      case Tag.EOF:
      case ')':
        break;
      default:
        error("exprp");
    }
  }

  private void term() {
    switch (look.tag) {
      case '(':
      case Tag.NUM:
        fact();
        termp();
        break;

      default:
        error("term");
    }
  }

  private void termp() {
    switch (look.tag) {
      case '*':
        match('*');
        fact();
        termp();
        break;
      case '/':
        match('/');
        fact();
        termp();
        break;
      case Tag.EOF:
      case ')':
      case '+':
      case '-':
        break;
      default:
        error("termp");
    }
  }

  private void fact() {
    switch (look.tag) {
      case '(':
        match('(');
        expr();
        match(')');
        break;
      case Tag.NUM:
        match(Tag.NUM);
        break;
      default:
        error("syntax error : in Fact");
    }
  }

  public static void main(String[] args) {
    Lexer lex = new Lexer();
    String path = args.length > 0 ? args[0] : "examples/arithmetic-expression.txt";
    try {
      BufferedReader br = new BufferedReader(new FileReader(path));

      ArithmeticParser parser = new ArithmeticParser(lex, br);

      parser.start();

      System.out.println("Input OK");
      br.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
