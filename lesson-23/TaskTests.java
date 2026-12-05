import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class TaskTests {
    public static void main(String[] args) throws Exception {
        check("Луна 7", "Луна,Луна,Луна,Луна,Луна,Луна,Луна");
        check("Юг 0", "");
        System.out.println("Открытые примеры пройдены.");
        submit();
    }

    private static void submit() throws Exception {
        var console = System.console();
        System.out.println("Вставь ключ KubLab из модуля 0 или нажми Enter для выхода:");
        char[] secret = console == null ? null : console.readPassword();
        String key = console == null ? new BufferedReader(new InputStreamReader(System.in)).readLine()
            : secret == null ? null : new String(secret);
        if (secret != null) java.util.Arrays.fill(secret, (char)0);
        if (key == null || key.isBlank()) return;
        key = key.trim();
        if (!key.matches("[a-f0-9]{64}")) throw new IllegalArgumentException("Проверь формат ключа.");
        Path source = Path.of("Main.java");
        if (!Files.isRegularFile(source)) source = Path.of("lesson-23", "Main.java");
        if (!Files.isRegularFile(source)) throw new IllegalStateException("Запусти проверку из репозитория или папки задания.");
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
        var request = HttpRequest.newBuilder(URI.create("https://kubteam.ru/KubLab/api/java/check/23"))
            .timeout(Duration.ofSeconds(90))
            .header("Authorization", "Bearer " + key)
            .header("Content-Type", "text/plain; charset=UTF-8")
            .POST(HttpRequest.BodyPublishers.ofFile(source)).build();
        var response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        String code = response.body().trim();
        if (response.statusCode() != 200 || !code.matches("[A-F0-9]{4}(-[A-F0-9]{4}){2}")) {
            System.out.println("Проверка KubLab: " + response.statusCode() + " " + code);
            return;
        }
        System.out.println("\n" + (char)27 + "[1;92m  KUBLAB  |  КОД ЗАЧЁТА");
        System.out.println("  ╔════════════════════╗");
        System.out.println("  ║  " + code + "  ║");
        System.out.println("  ╚════════════════════╝" + (char)27 + "[0m");
        System.out.println("Введи код в соответствующем уроке или проекте. Он действует 30 минут.");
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
