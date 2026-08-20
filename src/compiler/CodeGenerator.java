import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;

public final class CodeGenerator {

  private final LinkedList<Instruction> instructions = new LinkedList<Instruction>();
  private final Path outputFile;

  private int label = 0;

  public CodeGenerator() {
    this(Path.of("build", "generated", "Output.j"));
  }

  public CodeGenerator(Path outputFile) {
    this.outputFile = outputFile;
  }

  public void emit(OpCode opCode) {
    instructions.add(new Instruction(opCode));
  }

  public void emit(OpCode opCode, int operand) {
    instructions.add(new Instruction(opCode, operand));
  }

  public void emitLabel(int operand) {
    emit(OpCode.label, operand);
  }

  public int newLabel() {
    return label++;
  }

  public void toJasmin() throws IOException {
    Path parent = outputFile.toAbsolutePath().getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }

    try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(outputFile))) {
      out.print(header);
      for (Instruction instruction : instructions) {
        out.print(instruction.toJasmin());
      }
      out.print(footer);
    }
  }

  private static final String header =
      ".class public Output \n"
          + ".super java/lang/Object\n"
          + ".field private static scanner Ljava/util/Scanner;\n"
          + "\n"
          + ".method public <init>()V\n"
          + " aload_0\n"
          + " invokenonvirtual java/lang/Object/<init>()V\n"
          + " return\n"
          + ".end method\n"
          + "\n"
          + ".method public static print(I)V\n"
          + " .limit stack 2\n"
          + " getstatic java/lang/System/out Ljava/io/PrintStream;\n"
          + " iload_0 \n"
          + " invokestatic java/lang/Integer/toString(I)Ljava/lang/String;\n"
          + " invokevirtual java/io/PrintStream/println(Ljava/lang/String;)V\n"
          + " return\n"
          + ".end method\n"
          + "\n"
          + ".method static <clinit>()V\n"
          + " .limit stack 3\n"
          + " new java/util/Scanner\n"
          + " dup\n"
          + " getstatic java/lang/System/in Ljava/io/InputStream;\n"
          + " invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V\n"
          + " putstatic Output/scanner Ljava/util/Scanner;\n"
          + " return\n"
          + ".end method\n"
          + "\n"
          + ".method public static read()I\n"
          + " .limit stack 1\n"
          + " getstatic Output/scanner Ljava/util/Scanner;\n"
          + " invokevirtual java/util/Scanner/nextInt()I\n"
          + " ireturn\n"
          + ".end method\n"
          + "\n"
          + ".method public static run()V\n"
          + " .limit stack 1024\n"
          + " .limit locals 256\n";

  private static final String footer =
      " return\n"
          + ".end method\n"
          + "\n"
          + ".method public static main([Ljava/lang/String;)V\n"
          + " invokestatic Output/run()V\n"
          + " return\n"
          + ".end method\n";
}
