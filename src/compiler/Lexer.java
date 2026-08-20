import java.io.*;

public final class Lexer {

  public int line = 1;
  private char peek = ' ';

  private void readch(BufferedReader br) {
    try {
      peek = (char) br.read();
    } catch (IOException exc) {
      throw new UncheckedIOException(exc);
    }
  }

  private IllegalArgumentException lexicalError(String message) {
    return new IllegalArgumentException("Lexical error near line " + line + ": " + message);
  }

  public Token lexical_scan(BufferedReader br) {
    while (peek == ' ' || peek == '\t' || peek == '\n' || peek == '\r' || peek == '/') {
      if (peek == '\n') {
        line++;
      } else if (peek == '/') {
        readch(br);
        if (peek == '*') {

          boolean commentClosed = false;
          do {
            readch(br);
            if (peek == '\n') line++;
            if (peek == '*') {
              readch(br);
              while (peek == '*') readch(br);
              commentClosed = peek == '/';
            } else if (peek == (char) -1) {
              throw lexicalError("unterminated block comment");
            }
          } while (!commentClosed);
        } else if (peek == '/') {
          while (peek != '\n' && peek != (char) -1) {
            readch(br);
          }

        } else {
          return Token.div;
        }
      }
      readch(br);
    }

    switch (peek) {
      case '!':
        peek = ' ';
        return Token.not;

      case '(':
        peek = ' ';
        return Token.lpt;

      case ')':
        peek = ' ';
        return Token.rpt;

      case '[':
        peek = ' ';
        return Token.lpq;
      case ']':
        peek = ' ';
        return Token.rpq;
      case '{':
        peek = ' ';
        return Token.lpg;
      case '}':
        peek = ' ';
        return Token.rpg;
      case '+':
        peek = ' ';
        return Token.plus;
      case '-':
        peek = ' ';
        return Token.minus;
      case '*':
        peek = ' ';
        return Token.mult;

      case ';':
        peek = ' ';
        return Token.semicolon;
      case ',':
        peek = ' ';
        return Token.comma;

      case '&':
        readch(br);
        if (peek == '&') {
          peek = ' ';
          return Word.and;
        } else {
          throw lexicalError("expected '&' after '&'");
        }

      case ':':
        readch(br);
        if (peek == '=') {
          peek = ' ';
          return Word.init;
        } else {
          throw lexicalError("expected '=' after ':'");
        }

      case '|':
        readch(br);
        if (peek == '|') {
          peek = ' ';
          return Word.or;
        } else {
          throw lexicalError("expected '|' after '|'");
        }
      case '<':
        readch(br);
        if (peek == '=') {
          peek = ' ';
          return Word.le;
        } else if (peek == '>') {
          peek = ' ';
          return Word.ne;
        } else {
          return Word.lt;
        }
      case '>':
        readch(br);
        if (peek == '=') {
          peek = ' ';
          return Word.ge;
        } else {
          return Word.gt;
        }
      case '=':
        readch(br);
        if (peek == '=') {
          peek = ' ';
          return Word.eq;
        } else {
          throw lexicalError("expected '=' after '='");
        }

      case (char) -1:
        return new Token(Tag.EOF);

      default:
        if (Character.isLetter(peek) || peek == '_') {

          String lexeme = "";

          while (peek == '_') {
            lexeme = lexeme + peek;
            readch(br);
          }
          if (!Character.isLetterOrDigit(peek)) {
            throw lexicalError("an identifier cannot contain only underscores");
          }

          while (peek == '_'
              || peek != ' '
                  && (Character.isLetter(peek) || Character.isDigit(peek))
                  && peek != (char) -1) {
            lexeme = lexeme + peek;
            readch(br);
          }

          switch (lexeme) {
            case "to":
              return Word.to;
            case "if":
              return Word.iftok;
            case "else":
              return Word.elsetok;
            case "do":
              return Word.dotok;
            case "for":
              return Word.fortok;
            case "begin":
              return Word.begin;
            case "end":
              return Word.end;
            case "print":
              return Word.print;
            case "read":
              return Word.read;
            case "assign":
              return Word.assign;

            default:
              return new Word(Tag.ID, lexeme);
          }

        } else if (Character.isDigit(peek)) {

          int value = 0;
          if (peek == '0') {
            readch(br);
            if (Character.isDigit(peek)) {
              throw lexicalError("leading zeros are not allowed");
            }
            if (Character.isLetter(peek)) {
              throw lexicalError("an identifier cannot start with a digit");
            }
            return NumberTok.zero;
          }
          while (Character.isDigit(peek)) {
            value = ((value * 10) - 48) + peek;
            readch(br);
            if (Character.isLetter(peek) || peek == '_') {

              throw lexicalError("an identifier cannot start with a digit");
            }
          }
          return new NumberTok(Tag.NUM, value);

        } else {
          throw lexicalError("unexpected character '" + peek + "'");
        }
    }
  }

  public static void main(String[] args) {
    Lexer lex = new Lexer();
    String path = args.length > 0 ? args[0] : "examples/lexer-input.txt";
    try {
      BufferedReader br = new BufferedReader(new FileReader(path));
      Token tok;
      do {
        tok = lex.lexical_scan(br);
        System.out.println("Scan: " + tok);
      } while (tok.tag != Tag.EOF);
      br.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
