public class Es1_8 {
  public static boolean scan(String s) {
    int state = 0;
    int i = 0;
    while (state != -1 && i < s.length()) {
      final char ch = s.charAt(i++);
      switch (state) {
        case 0:
          if (ch >= 'A' && ch <= 'K') {
            state = 2;
          } else if (ch >= 'L' && ch <= 'Z') {
            state = 3;
          } else state = -1;
          break;

        case 1:
          if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 4;
          } else state = -1;
          break;

        case 2:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 4;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else if (ch == ' ') {
            state = 8;
          } else if (ch >= 'a' && ch <= 'z') {
            state = 2;
          } else {
            state = -1;
          }
          break;

        case 3:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 5;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 6;
          } else if (ch == ' ') {
            state = 7;
          } else if (ch >= 'a' && ch <= 'z') {
            state = 3;
          } else {
            state = -1;
          }
          break;

        case 4:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 4;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else {
            state = -1;
          }
          break;

        case 5:
          if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 6;
          } else if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 5;
          } else state = -1;
          break;

        case 6:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 5;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 6;
          } else {
            state = -1;
          }
          break;

        case 7:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 5;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 6;
          } else if (ch == ' ') {
            state = 7;
          } else {
            state = -1;
          }
          break;

        case 8:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 4;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else if (ch == ' ') {
            state = 8;
          } else {
            state = -1;
          }
          break;
      }
    }
    return state == 4 || state == 6;
  }

  public static void main(String[] args) {
    System.out.println("Expected accepted strings:");
    System.out.println(scan("Rossi 654321"));

    System.out.println("Expected rejected strings:");
    System.out.println(scan("Rossi 654322"));
    System.out.println("Expected accepted strings:");
    System.out.println(scan("Bianchi 654322"));
  }
}
