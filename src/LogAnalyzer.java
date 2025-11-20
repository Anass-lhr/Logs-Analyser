import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogAnalyzer {
    public static void main(String[] args) throws IOException, InterruptedException {
        System.out.println("Traitement avec Threads simples... ");

        Path logDir = Paths.get("logs");

        List<Path> files;
        try (Stream<Path> paths = Files.list(logDir)) {
            files = paths.filter(Files::isRegularFile).collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Erreur accès dossier logs : " + e.getMessage());
            return;
        }


        List<Thread> threads = new ArrayList<>();
        List<LogEntry> logs = new CopyOnWriteArrayList<>();
        for (Path file : files) {
            ThreadLog task = new ThreadLog(file, logs);
            Thread t = new Thread(task);
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) {
            t.join();
        }
        stats(logs);

    System.out.println("\n#######################################################################################################################################################################");
    System.out.println("\nTraitement avec ExecutorService...");
    List<LogEntry> logs2 = new CopyOnWriteArrayList<>();
    ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    for (Path file : files) {
        executor.submit(new ThreadLog((Path) file, logs2));
    }
    executor.shutdown();
    executor.awaitTermination(1, TimeUnit.HOURS);
    System.out.println("Total log entries: " + logs.size());
    stats(logs2);




}

    private static void stats(List<LogEntry> logs) {
        // Nombre total d'entrées
        System.out.println("Nombre total d'entrées : " + logs.size());

        Map<String, Long> logsPerLevel = logs.stream().collect(Collectors.groupingBy(
                        LogEntry::getLevel,
                        Collectors.counting()
                ));

        System.out.println("Niveau ERROR : " + logsPerLevel.getOrDefault("ERROR", 0L));
        System.out.println("Niveau INFO : " + logsPerLevel.getOrDefault("INFO", 0L));
        System.out.println("Niveau WARN : " + logsPerLevel.getOrDefault("WARN", 0L));

        Map<String, Long> logsPerLogger = logs.stream()
                .collect(Collectors.groupingBy(
                        LogEntry::getLogger,
                        Collectors.counting()
                ));

        Optional<Map.Entry<String, Long>> mostActiveLogger = logsPerLogger.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        if (mostActiveLogger.isPresent()) {
            System.out.println("Logger le plus actif : " + mostActiveLogger.get().getKey() +
                    " avec " + mostActiveLogger.get().getValue() + " logs");
        }

        System.out.println("Nombre de logs ERROR : " + logsPerLevel.getOrDefault("ERROR", 0L));
    }
}
