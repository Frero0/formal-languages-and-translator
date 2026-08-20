public class Es1_3 {

  public static boolean scan(String s) {
    int state = 0;
    int i = 0;

    while (state >= 0 && i < s.length()) {
      final char ch = s.charAt(i++);

      switch (state) {
        case 0:
          if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') state = 1;
          else if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') state = 4;
          else state = -1;
          break;

        case 1:
          if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') state = 1;
          else if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') state = 4;
          else if ((ch >= 'n' && ch <= 'z') || (ch >= 'N' && ch <= 'Z')) {
            state = 3;
          } else state = -1;
          break;

        case 2:
          if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')) state = 2;
          else state = -1;
          break;

        case 3:
          if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')) state = 3;
          else state = -1;
          break;

        case 4:
          if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') state = 1;
          else if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') state = 4;
          else if ((ch >= 'a' && ch <= 'm') || (ch >= 'A' && ch <= 'M')) {
            state = 2;
          } else state = -1;
      }
    }
    return state == 3 || state == 2;
  }

  public static void main(String[] args) {
    System.out.println(scan(args[0]) ? "OK" : "NOPE");
  }
}
