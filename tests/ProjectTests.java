import java.io.BufferedReader;
import java.io.StringReader;

public final class ProjectTests {
  private static int checks;

  private static void expect(boolean condition, String description) {
    checks++;
    if (!condition) {
      throw new AssertionError(description);
    }
  }

  private static void expectTag(Lexer lexer, BufferedReader input, int tag) {
    Token token = lexer.lexical_scan(input);
    expect(token.tag == tag, "Expected token " + tag + ", found " + token);
  }

  private static void testAutomata() {
    expect(ThreeConsecutiveZeros.scan("110001"), "three consecutive zeros should be accepted");
    expect(!ThreeConsecutiveZeros.scan("10101"), "a binary word without 000 should be rejected");

    expect(Es1_2.scan("__id22"), "valid identifier");
    expect(Es1_2.scan("_1"), "identifier beginning with underscores and then a digit");
    expect(!Es1_2.scan("_"), "underscores-only identifier");
    expect(!Es1_2.scan("[name"), "ASCII punctuation is not a letter");

    expect(Es1_3.scan("24Federico"), "even ID and A-M surname");
    expect(Es1_3.scan("25Rossi"), "odd ID and N-Z surname");
    expect(!Es1_3.scan("24Rossi"), "turn mismatch");

    expect(Es1_4.scan("-12.5e+3"), "valid numeric literal");
    expect(!Es1_4.scan("12e"), "incomplete exponent");

    expect(Es1_5.scan("/*a**/"), "valid comment over the exercise alphabet");
    expect(!Es1_5.scan("/*z*/"), "character outside the exercise alphabet");

    expect(Es1_7.scan("654321 Rossi"), "ID followed by matching surname");
    expect(Es1_7.scan("123456 Bia Nchi"), "multiple surname words");
    expect(!Es1_7.scan("123456Rossi"), "turn mismatch without separator");

    expect(Es1_8.scan("Rossi 654321"), "surname followed by matching ID");
    expect(!Es1_8.scan("Rossi 654322"), "surname/ID turn mismatch");

    expect(Es1_9.scan("abb"), "accepted suffix class");
    expect(!Es1_9.scan("abbb"), "rejected suffix class");
    expect(Es1_10.scan("fede"), "reference word");
    expect(!Es1_10.scan("federico"), "extra suffix is rejected");
  }

  private static void testLexer() {
    Lexer lexer = new Lexer();
    BufferedReader input = new BufferedReader(new StringReader("assign[10/2 to _1]"));
    expectTag(lexer, input, Tag.ASSIGN);
    expectTag(lexer, input, '[');
    expectTag(lexer, input, Tag.NUM);
    expectTag(lexer, input, '/');
    expectTag(lexer, input, Tag.NUM);
    expectTag(lexer, input, Tag.TO);
    expectTag(lexer, input, Tag.ID);
    expectTag(lexer, input, ']');
    expectTag(lexer, input, Tag.EOF);

    Lexer commentLexer = new Lexer();
    BufferedReader comments = new BufferedReader(new StringReader("/* first\nsecond */ read"));
    expectTag(commentLexer, comments, Tag.READ);
    expect(commentLexer.line == 2, "newlines in block comments must be counted");
  }

  public static void main(String[] args) {
    testAutomata();
    testLexer();
    System.out.println("All " + checks + " checks passed.");
  }
}
