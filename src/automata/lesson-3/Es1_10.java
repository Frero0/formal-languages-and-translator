public class Es1_10 {
  public static boolean scan(String s) {
    int state = 0;
    int i = 0;
    while (state != -1 && i < s.length()) {
      final char ch = s.charAt(i++);
      switch (state) {
        case 0:
          if (ch == 'f') {
            state = 1;
          } else state = 2;
          break;

        case 1:
          if (ch == 'e') {
            state = 5;
          } else state = 4;
          break;

        case 2:
          if (ch == 'e') {
            state = 4;
          } else state = -1;
          break;

        case 9:
          if (ch == 'e') {
            state = 8;
          } else state = -1;
          break;

        case 4:
          if (ch == 'd') {
            state = 6;
          } else state = -1;
          break;

        case 5:
          if (ch == 'd') {
            state = 7;
          } else state = -1;
          break;

        case 6:
          if (ch == 'e') {
            state = 8;
          } else state = -1;
          break;

        case 7:
          if (ch == 'e') {
            state = 8;
          } else state = 9;
          break;

        case 8:
          if (ch >= 0 && ch <= 256) state = -1;
          break;
      }
    }
    return state == 8 || state == 9;
  }

  public static void main(String[] args) {
    System.out.println(scan(args[0]) ? "OK" : "NOPE");
  }
}
