public class Es1_7 {
  public static boolean scan(String s) {
    int state = 0;
    int i = 0;
    while (state != -1 && i < s.length()) {
      final char ch = s.charAt(i++);
      switch (state) {
        case 0:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 2;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else if (ch == ' ') {
            state = 0;
          } else state = -1;
          break;

        case 1:
          if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 2;
          } else if (ch == ' ') {
            state = 6;
          } else if (ch >= 'L' && ch <= 'Z') {
            state = 5;
          } else state = -1;
          break;

        case 2:
          if (ch == '0' || ch == '2' || ch == '4' || ch == '6' || ch == '8') {
            state = 2;
          } else if (ch == '1' || ch == '3' || ch == '5' || ch == '7' || ch == '9') {
            state = 1;
          } else if (ch == ' ') {
            state = 4;
          } else if (ch >= 'A' && ch <= 'K') {
            state = 5;
          } else {
            state = -1;
          }
          break;

        case 4:
          if (ch >= 'A' && ch <= 'K') {
            state = 5;
          } else if (ch == ' ') {
            state = 4;
          } else {
            state = -1;
          }
          break;

        case 5:
          if (ch >= 'a' && ch <= 'z') {
            state = 5;
          } else if (ch == ' ') {
            state = 7;
          } else {
            state = -1;
          }
          break;

        case 6:
          if (ch >= 'L' && ch <= 'Z') {
            state = 5;
          } else if (ch == ' ') {
            state = 6;
          } else {
            state = -1;
          }
          break;

        case 7:
          if (ch >= 'A' && ch <= 'Z') {
            state = 5;
          } else if (ch == ' ') {
            state = 7;
          } else {
            state = -1;
          }
          break;
      }
    }
    return state == 5 || state == 7;
  }

  public static void main(String[] args) {

    System.out.println("Expected accepted strings:");
    System.out.println(scan("654321 Rossi"));
    System.out.println(scan("123456 Bianchi"));
    System.out.println(scan("123456 Bia Nchi"));
    System.out.println(scan("123456 B  "));
    System.out.println("Expected rejected strings:");
    System.out.println(scan("1234 56Bianchi"));
    System.out.println(scan("123456Bia nchi"));
  }
}
