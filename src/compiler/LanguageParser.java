import java.io.*;

public final class LanguageParser {

  private Lexer lex;
  private BufferedReader pbr;
  private Token look;

  public LanguageParser(Lexer l, BufferedReader br) {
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
    } else {
      error("Syntax error: Expected " + t + ", but found " + look.tag);
    }
  }

  public void prog() {
    boolean valid =
        look.tag == '{'
            || look.tag == Tag.IF
            || look.tag == Tag.FOR
            || look.tag == Tag.READ
            || look.tag == Tag.PRINT
            || look.tag == Tag.ASSIGN;
    if (!valid)
      error(
          "Syntax error in prog: Expected if, assign, print, read, for, or '{' at the beginning.");
    statlist();
    match(Tag.EOF);
  }

  private void statlist() {
    switch (look.tag) {
      case '{':
      case Tag.IF:
      case Tag.FOR:
      case Tag.READ:
      case Tag.PRINT:
      case Tag.ASSIGN:
        stat();
        statlistp();
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void statlistp() {
    switch (look.tag) {
      case ';':
        match(';');
        stat();
        statlistp();
        break;
      case Tag.EOF:
      case '}':
        break;
      default:
        error("Syntax error in statlistp");
    }
  }

  private void stat() {
    switch (look.tag) {
      case Tag.ASSIGN:
        match(Tag.ASSIGN);
        assignlist();
        break;

      case Tag.PRINT:
        match(Tag.PRINT);
        match('(');
        exprlist();
        match(')');
        break;

      case Tag.READ:
        match(Tag.READ);
        match('(');
        idlist();
        match(')');
        break;

      case Tag.FOR:
        match(Tag.FOR);
        match('(');
        for1();
        match(')');
        match(Tag.DO);
        stat();
        break;

      case Tag.IF:
        match(Tag.IF);
        match('(');
        bexpr();
        match(')');
        stat();
        if1();
        break;

      case '{':
        match('{');
        statlist();
        match('}');
        break;

      default:
        error("Syntax error in stat");
    }
  }

  private void for1() {
    switch (look.tag) {
      case Tag.ID:
        match(Tag.ID);
        match(Tag.INIT);
        expr();
        match(';');
        bexpr();
        break;
      case Tag.RELOP:
        bexpr();
        break;
      default:
        error("Syntax error in for1");
    }
  }

  private void if1() {
    switch (look.tag) {
      case Tag.ELSE:
        match(Tag.ELSE);
        stat();
        match(Tag.END);
        break;
      case Tag.END:
        match(Tag.END);
        break;
      default:
        error("Syntax error in if1");
    }
  }

  private void assignlist() {
    match('[');
    expr();
    match(Tag.TO);
    idlist();
    match(']');
    assignlistp();
  }

  private void assignlistp() {
    switch (look.tag) {
      case '[':
        match('[');
        expr();
        match(Tag.TO);
        idlist();
        match(']');
        assignlistp();
        break;
      case ';':
      case Tag.EOF:
      case Tag.END:
      case '}':
      case Tag.ELSE:
        break;
      default:
        error("Syntax error in assignlistp");
    }
  }

  private void idlist() {
    if (look.tag == Tag.ID) {
      match(Tag.ID);
      idlistp();
    } else error("syntax error in idlist");
  }

  private void idlistp() {
    switch (look.tag) {
      case ',':
        match(',');
        match(Tag.ID);
        idlistp();
        break;
      case ']':
      case ')':
        break;
      default:
        error("Syntax error in idlistp");
    }
  }

  private void bexpr() {
    switch (look.tag) {
      case Tag.RELOP:
        match(Tag.RELOP);
        expr();
        expr();
        break;

      default:
        error("\n GUI(bexpr) ----> {==,<,>,>=,<=,<>} but look:" + look + " different than that\n ");
    }
  }

  private void expr() {
    switch (look.tag) {
      case '+':
        match('+');
        match('(');
        exprlist();
        match(')');
        break;
      case '-':
        match('-');
        expr();
        expr();
        break;
      case '*':
        match('*');
        match('(');
        exprlist();
        match(')');
        break;
      case '/':
        match('/');
        expr();
        expr();
        break;
      case Tag.NUM:
        match(Tag.NUM);
        break;
      case Tag.ID:
        match(Tag.ID);
        break;

      default:
        error("Syntax error in expr");
    }
  }

  private void exprlist() {
    switch (look.tag) {
      case '+':
      case '-':
      case '*':
      case '/':
      case Tag.NUM:
      case Tag.ID:
        {
          expr();
          exprlistp();
          break;
        }
      default:
        error(
            "\n GUI(exprlist) ----> {+,-,*,/,NUM,ID} but look:" + look + " different than that\n");
    }
  }

  private void exprlistp() {
    switch (look.tag) {
      case ',':
        match(',');
        expr();
        exprlistp();
        break;
      case ')':
        break;
      default:
        error("Syntax error in exprlistp");
    }
  }

  public static void main(String[] args) {
    Lexer lex = new Lexer();
    String path = args.length > 0 ? args[0] : "examples/program.lft";
    try {
      BufferedReader br = new BufferedReader(new FileReader(path));
      LanguageParser parser = new LanguageParser(lex, br);
      parser.prog();
      System.out.println("Input OK");
      br.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
