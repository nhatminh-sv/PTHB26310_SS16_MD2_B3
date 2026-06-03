
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Lớp Message
// =============================================
class Message {
    private String        sender;
    private String        content;
    private LocalDateTime timestamp;

    static final DateTimeFormatter FMT_DATETIME =
            DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
    static final DateTimeFormatter FMT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Constructor — timestamp tự động gán thời điểm hiện tại
    public Message(String sender, String content) {
        this.sender    = sender;
        this.content   = content;
        this.timestamp = LocalDateTime.now();
    }

    // Constructor có timestamp (dùng cho dữ liệu mẫu)
    public Message(String sender, String content, LocalDateTime timestamp) {
        this.sender    = sender;
        this.content   = content;
        this.timestamp = timestamp;
    }

    public String        getSender()    { return sender; }
    public String        getContent()   { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s",
                timestamp.format(FMT_DATETIME), sender, content);
    }
}