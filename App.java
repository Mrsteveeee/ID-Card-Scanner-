import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import javax.smartcardio.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class App {
    // Demo employee (change these as you like)
    static final String NAME = "Juan Dela Cruz";
    static final String EMPLOYEE_NO = "EMP-001";
    static final String DEPARTMENT = "IT Department";

    // Kept in memory only, so it all resets when the app closes
    static String cardUid;
    static LocalDate day;
    static LocalDateTime timeIn, timeOut;

    static final JLabel status = new JLabel("Starting...", SwingConstants.CENTER);
    static final DefaultTableModel log = new DefaultTableModel(
            new String[] {"Date", "Time", "Employee No", "Name", "Action"}, 0);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Attendance Demo");
            status.setFont(status.getFont().deriveFont(Font.BOLD, 22f));
            status.setPreferredSize(new Dimension(700, 130));
            frame.add(status, BorderLayout.NORTH);
            frame.add(new JScrollPane(new JTable(log)));
            frame.setSize(700, 450);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);

            Thread reader = new Thread(App::readCards);
            reader.setDaemon(true);
            reader.start();
        });
    }

    static void show(String text) {
        SwingUtilities.invokeLater(() -> status.setText(text));
    }

    /** Waits for cards on the ACR122U and reads each card's UID. */
    static void readCards() {
        while (true) {
            try {
                List<CardTerminal> readers = TerminalFactory.getDefault().terminals().list();
                if (readers.isEmpty()) {
                    show("Reader not found. Plug it in, then restart the app.");
                    Thread.sleep(2000);
                    continue;
                }
                CardTerminal reader = readers.stream()
                        .filter(r -> r.getName().contains("ACR122"))
                        .findFirst().orElse(readers.get(0));
                show("Tap your ID card");
                reader.waitForCardAbsent(0);
                reader.waitForCardPresent(0);

                Card card = reader.connect("*");
                // Standard "get UID" command: FF CA 00 00 00
                ResponseAPDU response = card.getBasicChannel().transmit(
                        new CommandAPDU(new byte[] {(byte) 0xFF, (byte) 0xCA, 0, 0, 0}));
                card.disconnect(false);

                if (response.getSW() == 0x9000) {
                    String uid = HexFormat.of().withUpperCase().formatHex(response.getData());
                    SwingUtilities.invokeLater(() -> tap(uid));
                } else {
                    show("Could not read the card. Try again.");
                }
                Thread.sleep(2000); // keep the message on screen
            } catch (Exception e) {
                show("Reader error: " + e.getMessage());
                try { Thread.sleep(2000); } catch (InterruptedException ex) { return; }
            }
        }
    }

    static void tap(String uid) {
        // The first card tapped is assigned to the demo employee
        if (cardUid == null) cardUid = uid;
        if (!cardUid.equals(uid)) {
            status.setText("Unknown card: " + uid);
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        if (!now.toLocalDate().equals(day)) {
            day = now.toLocalDate();
            timeIn = timeOut = null;
        }
        String action;
        if (timeIn == null) {
            timeIn = now;
            action = "TIME IN";
        } else if (timeOut == null && Duration.between(timeIn, now).getSeconds() >= 10) {
            timeOut = now;
            action = "TIME OUT";
        } else {
            status.setText(timeOut == null ? "Already timed in" : "Already timed out today");
            return;
        }
        String time = now.format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
        status.setText("<html><center>" + action + " at " + time + "<br>" + NAME
                + "<br>" + EMPLOYEE_NO + " - " + DEPARTMENT + "</center></html>");
        log.insertRow(0, new Object[] {day, time, EMPLOYEE_NO, NAME, action});
    }
}