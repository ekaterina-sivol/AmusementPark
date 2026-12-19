package amusementpark.service;

import amusementpark.model.Attraction;
import amusementpark.model.Visitor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Взаимодействие Java с программными модулями Python
public class PythonService {

    // Поиск связующего модуля Python
    private Path findScript() throws IOException {

        Path current = Paths.get("").toAbsolutePath();

        while (current != null) {

            Path script = current.resolve("python")
                                 .resolve("bridge.py");

            if (Files.isRegularFile(script)) {
                return script;
            }

            current = current.getParent();
        }

        throw new IOException(
            "Файл bridge.py не найден."
        );
    }

    // Запуск Python и получение результата
    private List<String> execute(List<String> arguments)
            throws IOException, InterruptedException {

        List<String> command = new ArrayList<>();

        command.add("py");
        command.add("-X");
        command.add("utf8");
        command.add(findScript().toString());
        command.addAll(arguments);

        ProcessBuilder builder = new ProcessBuilder(command);

        builder.redirectErrorStream(true);

        Process process = builder.start();

        List<String> output = new ArrayList<>();

        try (
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    process.getInputStream(),
                    StandardCharsets.UTF_8
                )
            )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {
                output.add(line);
            }
        }

        int exitCode = process.waitFor();

        if (exitCode != 0 || output.isEmpty()) {

            throw new IOException(
                "Ошибка выполнения Python: "
                + String.join("\n", output)
            );
        }

        return output;
    }

    // Проверка посетителей и расчёт стоимости
    public List<String> checkSale(
        Attraction attraction,
        List<Visitor> visitors
    ) throws IOException, InterruptedException {

        List<String> arguments = new ArrayList<>();

        arguments.add("check_sale");

        arguments.add(
            String.valueOf(attraction.getPrice())
        );

        arguments.add(
            String.valueOf(attraction.getMinAge())
        );

        arguments.add(
            String.valueOf(attraction.getMinHeight())
        );

        arguments.add(
            attraction.isAvailable() ? "1" : "0"
        );

        for (Visitor visitor : visitors) {

            arguments.add(
                String.valueOf(visitor.getAge())
            );

            arguments.add(
                String.valueOf(visitor.getHeight())
            );
        }

        return execute(arguments);
    }

    // Получение статистики за выбранный период
    public String getStatistics(
        LocalDate startDate,
        LocalDate endDate
    ) throws IOException, InterruptedException {

        List<String> arguments = new ArrayList<>();

        arguments.add("statistics");
        arguments.add(startDate.toString());
        arguments.add(endDate.toString());

        List<String> result = execute(arguments);

        if (!result.get(0).equals("OK")) {
            throw new IOException(
                String.join("\n", result)
            );
        }

        return String.join(
            "\n",
            result.subList(1, result.size())
        );
    }
}