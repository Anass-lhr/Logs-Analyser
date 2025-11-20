import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ThreadLog implements Runnable {
    Path file;
    List<LogEntry> sharedList;
    public ThreadLog(Path file,  List<LogEntry> sharedList) throws IOException {
        this.file = file;
        this.sharedList = sharedList;
    }

    public void run() {

        try( Stream<String> ll = Files.lines(file)) {
            List<LogEntry> local = ll.map(LogParsser::parse).filter(e -> e != null).collect(Collectors.toList());
            sharedList.addAll(local);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
