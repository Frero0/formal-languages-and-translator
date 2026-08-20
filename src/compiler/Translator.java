import java.io.*;

public final class Translator {
  private static final int READ_MODE = 0;
  private static final int ASSIGN_MODE = 1;

  private final Lexer lex;
  private final BufferedReader pbr;
  private Token look;

  private final SymbolTable symbolTable = new SymbolTable();
  private final CodeGenerator code = new CodeGenerator();
  private int nextAddress = 0;

  public Translator(Lexer l, BufferedReader br) {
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

  public void prog() {
    boolean valid =
        look.tag == '{'
            || look.tag == Tag.IF
            || look.tag == Tag.FOR
            || look.tag == Tag.READ
            || look.tag == Tag.PRINT
            || look.tag == Tag.ASSIGN;
    if (!valid) error("Expected a statement at the beginning of the program.");
    int programEnd = code.newLabel();
    statlist(programEnd);
    code.emitLabel(programEnd);
    match(Tag.EOF);
    try {
      code.toJasmin();
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }

  private void emitIdentifierStore(int mode, int address) {
    if (mode == READ_MODE) {
      code.emit(OpCode.invokestatic, 0);
      code.emit(OpCode.istore, address);
    } else if (mode == ASSIGN_MODE) {
      code.emit(OpCode.dup);
      code.emit(OpCode.istore, address);
    }
  }

  private void statlist(int next) {

    switch (look.tag) {
      case '{':
      case Tag.IF:
      case Tag.FOR:
      case Tag.READ:
      case Tag.PRINT:
      case Tag.ASSIGN:
        int statementEnd = code.newLabel();
        stat(statementEnd);
        code.emitLabel(statementEnd);
        statlistp(next);
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void statlistp(int v) {

    switch (look.tag) {
      case ';':
        match(';');
        int label = code.newLabel();
        stat(label);

        code.emitLabel(label);
        statlistp(v);
        break;
      case Tag.EOF:
      case '}':
        code.emit(OpCode.goTo, v);
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void stat(int next) {

    switch (look.tag) {
      case Tag.READ:
        match(Tag.READ);
        match('(');
        idlist(READ_MODE);
        match(')');
        code.emit(OpCode.goTo, next);
        break;
      case Tag.ASSIGN:
        match(Tag.ASSIGN);
        assignlist();
        code.emit(OpCode.goTo, next);
        break;
      case Tag.PRINT:
        match(Tag.PRINT);
        match('(');
        exprlist(2);
        match(')');
        code.emit(OpCode.goTo, next);
        break;
      case Tag.FOR:
        match(Tag.FOR);
        match('(');
        int loopStart = parseForHeader(next);
        match(')');
        match(Tag.DO);
        stat(loopStart);
        break;
      case Tag.IF:
        match(Tag.IF);
        match('(');
        int btrue = code.newLabel();
        int bfalse = code.newLabel();

        bexpr(btrue, bfalse);
        match(')');

        code.emitLabel(btrue);
        stat(next);
        parseIfTail(bfalse, next);
        break;

      case '{':
        match('{');
        statlist(next);
        match('}');
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void assignlist() {
    switch (look.tag) {
      case '[':
        match('[');
        expr();
        match(Tag.TO);
        idlist(ASSIGN_MODE);
        match(']');
        assignlistp();
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void assignlistp() {
    switch (look.tag) {
      case '[':
        match('[');
        expr();
        match(Tag.TO);
        idlist(ASSIGN_MODE);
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
        error("Unexpected input " + look);
        break;
    }
  }

  private void idlist(int mode) {
    switch (look.tag) {
      case Tag.ID:
        int address = symbolTable.lookupAddress(((Word) look).lexeme);
        if (address == -1) {
          address = nextAddress;
          symbolTable.insert(((Word) look).lexeme, nextAddress++);
        }
        match(Tag.ID);
        emitIdentifierStore(mode, address);
        idlistp(mode);
        break;
      default:
        error("Unexpected input " + look);
    }
  }

  private void idlistp(int mode) {
    switch (look.tag) {
      case ',':
        match(',');
        int address = symbolTable.lookupAddress(((Word) look).lexeme);
        if (address == -1) {
          address = nextAddress;
          symbolTable.insert(((Word) look).lexeme, nextAddress++);
        }
        match(Tag.ID);

        emitIdentifierStore(mode, address);
        idlistp(mode);
        break;
      case ')':
      case ']':
        if (mode == ASSIGN_MODE) code.emit(OpCode.pop);
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void bexpr(int btrue, int bfalse) {
    switch (look.tag) {
      case Tag.RELOP:
        String relop = new String(((Word) look).lexeme);
        match(Tag.RELOP);
        expr();
        expr();

        switch (relop) {
          case ">":
            code.emit(OpCode.if_icmpgt, btrue);
            break;
          case "<":
            code.emit(OpCode.if_icmplt, btrue);
            break;
          case "<=":
            code.emit(OpCode.if_icmple, btrue);
            break;
          case ">=":
            code.emit(OpCode.if_icmpge, btrue);
            break;
          case "==":
            code.emit(OpCode.if_icmpeq, btrue);
            break;
          case "<>":
            code.emit(OpCode.if_icmpne, btrue);
            break;
        }
        code.emit(OpCode.goTo, bfalse);
        break;

      case Tag.AND:
        match(Tag.AND);
        int ba1true = code.newLabel();
        int ba1false = bfalse;
        int ba2true = btrue;
        int ba2false = bfalse;
        bexpr(ba1true, ba1false);
        code.emitLabel(ba1true);
        bexpr(ba2true, ba2false);
        break;

      case Tag.OR:
        match(Tag.OR);
        int bo1true = btrue;
        int bo1false = code.newLabel();
        int bo2true = btrue;
        int bo2false = bfalse;
        bexpr(bo1true, bo1false);
        code.emitLabel(bo1false);
        bexpr(bo2true, bo2false);

        break;

      case '!':
        match('!');
        bexpr(bfalse, btrue);

        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  @SuppressWarnings("fallthrough")
  private int parseForHeader(int next) {
    switch (look.tag) {
      case Tag.ID:
        int address = symbolTable.lookupAddress(((Word) look).lexeme);
        if (address == -1) {
          address = nextAddress;
          symbolTable.insert(((Word) look).lexeme, nextAddress++);
        }

        match(Tag.ID);

        match(Tag.INIT);
        expr();

        code.emit(OpCode.istore, address);

        match(';');

      case Tag.RELOP:
        int btrue = code.newLabel();
        int bfalse = next;

        int s1_next = code.newLabel();

        code.emitLabel(s1_next);
        bexpr(btrue, bfalse);

        code.emitLabel(btrue);
        return s1_next;

      default:
        error("Unexpected input " + look);
        break;
    }

    return -1;
  }

  private void parseIfTail(int bfalse, int next) {
    switch (look.tag) {
      case Tag.END:
        code.emitLabel(bfalse);

        match(Tag.END);
        break;
      case Tag.ELSE:
        match(Tag.ELSE);

        code.emitLabel(bfalse);
        stat(next);
        match(Tag.END);
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void expr() {
    switch (look.tag) {
      case '+':
        {
          match('+');
          match('(');
          exprlist(0);
          match(')');
          break;
        }
      case '-':
        match('-');
        expr();
        expr();
        code.emit(OpCode.isub);
        break;
      case '*':
        {
          match('*');
          match('(');
          exprlist(1);
          match(')');
          break;
        }
      case '/':
        match('/');
        expr();
        expr();
        code.emit(OpCode.idiv);
        break;
      case Tag.NUM:
        code.emit(OpCode.ldc, ((NumberTok) look).value());
        match(Tag.NUM);
        break;
      case Tag.ID:
        {
          String variableName = ((Word) look).lexeme;
          int address = symbolTable.lookupAddress(variableName);
          if (address == -1) error("Variable " + variableName + " has not been initialized.");

          match(Tag.ID);
          code.emit(OpCode.iload, address);
          break;
        }
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void exprlist(int reduce_op) {
    switch (look.tag) {
      case Tag.ID:
      case Tag.NUM:
      case '/':
      case '*':
      case '-':
      case '+':
        expr();
        exprlistp(reduce_op);
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  private void exprlistp(int reduce_op) {
    switch (look.tag) {
      case ',':
        if (reduce_op == 2) code.emit(OpCode.invokestatic, 1);
        match(',');
        expr();
        if (reduce_op == 0) code.emit(OpCode.iadd);
        else if (reduce_op == 1) code.emit(OpCode.imul);
        exprlistp(reduce_op);
        break;
      case ')':
        if (reduce_op == 2) code.emit(OpCode.invokestatic, 1);
        break;
      default:
        error("Unexpected input " + look);
        break;
    }
  }

  public static void main(String[] args) {
    Lexer lex = new Lexer();
    String path = args.length > 0 ? args[0] : "examples/program.lft";
    try {
      BufferedReader br = new BufferedReader(new FileReader(path));
      Translator translator = new Translator(lex, br);
      translator.prog();
      System.out.println("Input OK");
      br.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
