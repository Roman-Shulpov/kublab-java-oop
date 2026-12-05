package kublab.lesson23;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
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
        try {
            submit();
        } catch (java.io.IOException error) {
            System.out.println("Не удалось связаться с KubLab или прочитать Main.java. Проверь интернет и запусти TaskTests ещё раз.");
        }
    }

    private static void submit() throws Exception {
        Path source = Path.of("src/main/java/kublab/lesson23/Main.java");
        if (!Files.isRegularFile(source)) source = Path.of("lesson-23").resolve(source);
        if (!Files.isRegularFile(source)) {
            System.out.println("Не найден Main.java. В конфигурации запуска выбери рабочую папку репозитория или задания.");
            return;
        }
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
        var request = HttpRequest.newBuilder(URI.create("https://kubteam.ru/KubLab/api/java/check/23"))
            .timeout(Duration.ofSeconds(90))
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
        System.out.println("Введи код в соответствующем уроке или проекте. Код можно использовать один раз.");
    }

    private static void check(String input, String expected) throws Exception {
        var java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var program = new ProcessBuilder(java, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
            "-cp", System.getProperty("java.class.path"), Main.class.getName()).redirectErrorStream(true).start();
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
