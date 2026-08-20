public final class NumberTok extends Token {
  private final int lexeme;

  public NumberTok(int tag, int value) {
    super(tag);
    lexeme = value;
  }

  public String toString() {
    return "<" + tag + "," + lexeme + ">";
  }

  public static final NumberTok zero = new NumberTok(Tag.NUM, 0);

  public int value() {
    return lexeme;
  }
}
