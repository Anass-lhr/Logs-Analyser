import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogParsser {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    public static LogEntry parse (String line){
        if (line.length()<50) return null;
        String[] parts = line.split(" ", 4);

        LocalDateTime dateTime= LocalDateTime.parse(parts[0]+" "+parts[1], formatter);
        String level = parts[2];
        level = level.substring(1,level.length()-1);
        String[] rest = parts[3].split("-",2);
        String logger = rest[0].trim();
        String message = rest[1].trim();
        return new LogEntry(dateTime,level, logger, message);

    }
}
