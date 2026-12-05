import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class TaskTests {
    public static void main(String[] args) throws Exception {
        check("Луна 7", "Луна,Луна,Луна,Луна,Луна,Луна,Луна");
        check("Юг 0", "");
        System.out.println("Открытые примеры пройдены.");
    }

    private static void check(String input, String expected) throws Exception {
        var java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var program = new ProcessBuilder(java, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
            "-cp", System.getProperty("java.class.path"), "Main").redirectErrorStream(true).start();
        try (var stdin = program.getOutputStream()) {
            stdin.write((input + "\n").getBytes(StandardCharsets.UTF_8));
        }
        if (!program.waitFor(4, TimeUnit.SECONDS)) {
            program.destroyForcibly();
            throw new AssertionError("Программа не завершилась за 4 секунды.");
        }
        String output = new String(program.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        if (program.exitValue() != 0 || !output.replace("\r\n", "\n").equals(expected.strip())) {
            throw new AssertionError("Ввод: " + input + "\nОжидалось: " + expected + "\nПолучено: " + output);
        }
    }
}
