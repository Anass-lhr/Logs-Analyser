import java.time.LocalDateTime;

public class LogEntry {

    private LocalDateTime dateTime;
    private String level,logger,msg;

    public LogEntry(LocalDateTime dateTime, String level, String logger, String msg) {
        this.dateTime = dateTime;
        this.level = level;
        this.logger = logger;
        this.msg = msg;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getLevel() {
        return level;
    }

    public String getLogger() {
        return logger;
    }

    public String getMsg() {
        return msg;
    }

    @Override
    public String toString() {
        return "date and time= "+getDateTime()+" level= "+getLevel()+" logger= "+getLogger()+" msg= "+getMsg();
    }

}
