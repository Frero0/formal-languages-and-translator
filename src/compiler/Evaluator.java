import java.io.*;

public final class Evaluator {
  private Lexer lex;
  private BufferedReader pbr;
  private Token look;

  public Evaluator(Lexer l, BufferedReader br) {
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
    int expr_val = 0;

    if (look.tag == '(' || look.tag == Tag.NUM) {
      expr_val = expr();
      match(Tag.EOF);
      System.out.println(expr_val);
    } else {

      error("Expected '(' or a number at the beginning of the expression.");
    }
  }

  private int expr() {
    int term_val, exprp_val = 0;

    switch (look.tag) {
      case '(':
      case Tag.NUM:
        term_val = term();
        exprp_val = exprp(term_val);
        break;

      default:
        error("err in expr");
    }
    return exprp_val;
  }

  private int exprp(int exprp_i) {
    int term_val = 0, exprp_val = 0;
    switch (look.tag) {
      case '+':
        match('+');
        term_val = term();
        exprp_val = exprp(exprp_i + term_val);

        break;

      case '-':
        match('-');
        term_val = term();
        exprp_val = exprp(exprp_i - term_val);
        break;

      case Tag.EOF:
      case ')':
        exprp_val = exprp_i;
        break;
      default:
        error("err in exprp");
    }
    return exprp_val;
  }

  private int term() {
    int fact_val = 0;
    int term_val = 0;
    switch (look.tag) {
      case '(':
      case Tag.NUM:
        fact_val = fact();
        term_val = termp(fact_val);

        break;

      default:
        error("term");
    }
    return term_val;
  }

  private int termp(int termp_i) {
    int fact_val = 0;
    int termp_val = 0;
    switch (look.tag) {
      case '*':
        match('*');
        fact_val = fact();
        termp_val = termp(termp_i * fact_val);
        break;
      case '/':
        match('/');
        fact_val = fact();
        termp_val = termp(termp_i / fact_val);
        break;
      case Tag.EOF:
      case ')':
      case '+':
      case '-':
        termp_val = termp_i;
        break;
      default:
        error("termp");
    }
    return termp_val;
  }

  private int fact() {
    int fact_val = 0;
    switch (look.tag) {
      case '(':
        match('(');
        fact_val = expr();
        match(')');
        break;
      case Tag.NUM:
        fact_val = ((NumberTok) look).value();

        match(Tag.NUM);
        break;
      default:
        error("syntax error : in Fact");
    }
    return fact_val;
  }

  public static void main(String[] args) {
    Lexer lex = new Lexer();
    String path = args.length > 0 ? args[0] : "examples/evaluator-input.txt";
    try {
      BufferedReader br = new BufferedReader(new FileReader(path));
      Evaluator evaluator = new Evaluator(lex, br);
      evaluator.start();
      br.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
