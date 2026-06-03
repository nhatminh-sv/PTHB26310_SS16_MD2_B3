import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
public class Main {
    static List<Message> messages = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // Dữ liệu mẫu — tin nhắn nhiều ngày
        initSampleData();

        int choice;
        do {
            printMenu();
            choice = readInt("Nhập lựa chọn: ");
            System.out.println();
            switch (choice) {
                case 1 -> sendMessage();
                case 2 -> showHistory();
                case 3 -> filterBySender();
                case 4 -> filterByDate();
                case 0 -> System.out.println("Thoát chương trình. Tạm biệt!");
                default -> System.out.println("⚠ Lựa chọn không hợp lệ.");
            }
        } while (choice != 0);

        sc.close();
    }

    // ── DỮ LIỆU MẪU ───────────────────────────
    static void initSampleData() {
        LocalDateTime now = LocalDateTime.now();
        messages.add(new Message("An",    "Chào mọi người!",              now.minusDays(2).withHour(8).withMinute(0)));
        messages.add(new Message("Bình",  "Chào An! Hôm nay họp lúc mấy giờ?", now.minusDays(2).withHour(8).withMinute(5)));
        messages.add(new Message("An",    "9 giờ sáng nha mọi người.",    now.minusDays(2).withHour(8).withMinute(10)));
        messages.add(new Message("Cường", "Ok mình sẽ có mặt đúng giờ.", now.minusDays(1).withHour(9).withMinute(0)));
        messages.add(new Message("Bình",  "Project deadline tuần này đúng không?", now.minusDays(1).withHour(14).withMinute(30)));
        messages.add(new Message("An",    "Đúng rồi, thứ 6 này nộp.",    now.minusDays(1).withHour(14).withMinute(35)));
        messages.add(new Message("Cường", "Mình cần hỗ trợ phần API.",   now.withHour(9).withMinute(0)));
        messages.add(new Message("An",    "Mình giúp được, tí nói chuyện.", now.withHour(9).withMinute(5)));
    }

    // ── MENU ──────────────────────────────────
    static void printMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║          💬  ỨNG DỤNG CHAT  💬            ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Gửi tin nhắn                         ║");
        System.out.println("║  2. Xem lịch sử chat                     ║");
        System.out.println("║  3. Lọc tin nhắn theo người gửi          ║");
        System.out.println("║  4. Lọc tin nhắn theo ngày               ║");
        System.out.println("║  0. Thoát                                ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ── 1. GỬI TIN NHẮN ──────────────────────
    static void sendMessage() {
        System.out.println("=== GỬI TIN NHẮN ===");
        System.out.print("Tên của bạn : ");
        String sender = sc.nextLine().trim();

        if (sender.isEmpty()) {
            System.out.println("✘ Tên không được để trống!");
            return;
        }

        System.out.print("Nội dung    : ");
        String content = sc.nextLine().trim();

        if (content.isEmpty()) {
            System.out.println("✘ Nội dung không được để trống!");
            return;
        }

        // timestamp tự động gán = LocalDateTime.now()
        Message msg = new Message(sender, content);
        messages.add(msg);
        System.out.println("✔ Đã gửi: " + msg);
    }

    // ── 2. LỊCH SỬ CHAT ──────────────────────
    static void showHistory() {
        System.out.println("=== LỊCH SỬ CHAT ===");
        if (messages.isEmpty()) {
            System.out.println("Chưa có tin nhắn nào.");
            return;
        }

        printDivider();
        messages.stream()
                .forEach(System.out::println);      // Stream: forEach
        printDivider();

        // Thống kê nhanh
        long senderCount = messages.stream()
                .map(Message::getSender)            // Stream: map
                .distinct()                         // Stream: distinct
                .count();                           // Stream: count

        System.out.printf("Tổng: %d tin nhắn | %d người tham gia%n",
                messages.size(), senderCount);
    }

    // ── 3. LỌC THEO NGƯỜI GỬI ────────────────
    static void filterBySender() {
        System.out.println("=== LỌC TIN NHẮN THEO NGƯỜI GỬI ===");

        // Hiển thị danh sách người gửi
        System.out.print("Người dùng hiện có: ");
        messages.stream()
                .map(Message::getSender)            // Stream: map
                .distinct()                         // Stream: distinct
                .sorted()                           // Stream: sorted
                .forEach(s -> System.out.print(s + "  ")); // Stream: forEach
        System.out.println();

        System.out.print("Nhập tên người gửi: ");
        String sender = sc.nextLine().trim();

        List<Message> result = messages.stream()
                .filter(m -> m.getSender()          // Stream: filter
                        .equalsIgnoreCase(sender))
                .collect(Collectors.toList());      // Stream: collect

        if (result.isEmpty()) {
            System.out.println("✘ Không tìm thấy tin nhắn của: " + sender);
            return;
        }

        printDivider();
        System.out.printf("Tin nhắn của %s (%d tin):%n", sender, result.size());
        printDivider();
        result.stream().forEach(System.out::println); // Stream: forEach
        printDivider();
    }

    // ── 4. LỌC THEO NGÀY ─────────────────────
    static void filterByDate() {
        System.out.println("=== LỌC TIN NHẮN THEO NGÀY ===");
        System.out.print("Nhập ngày (dd/MM/yyyy): ");
        String input = sc.nextLine().trim();

        // try/catch bắt lỗi nhập sai định dạng ngày
        try {
            LocalDate filterDate = LocalDate.parse(input, Message.FMT_DATE);

            List<Message> result = messages.stream()
                    .filter(m -> m.getTimestamp()   // Stream: filter
                            .toLocalDate()
                            .equals(filterDate))
                    .collect(Collectors.toList());  // Stream: collect

            if (result.isEmpty()) {
                System.out.printf("✘ Không có tin nhắn nào vào ngày %s.%n", input);
                return;
            }

            printDivider();
            System.out.printf("Tin nhắn ngày %s (%d tin):%n",
                    input, result.size());
            printDivider();
            result.stream().forEach(System.out::println); // Stream: forEach
            printDivider();

        } catch (DateTimeParseException e) {
            // Bắt lỗi khi nhập sai định dạng
            System.out.println("✘ Lỗi: Sai định dạng ngày!");
            System.out.println("  Định dạng đúng: dd/MM/yyyy (VD: 25/12/2024)");
        }
    }

    // ── UTILITIES ─────────────────────────────
    static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Vui lòng nhập số nguyên.");
            }
        }
    }

    static void printDivider() {
        System.out.println("─".repeat(55));
    }
}