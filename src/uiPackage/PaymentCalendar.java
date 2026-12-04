package uiPackage;

import dbAccessObjects.ScheduleDao.Entry;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;

/** A true month-grid view of the tenant's payment schedule (persisted payment_schedule rows). */
@SuppressWarnings("serial")
public final class PaymentCalendar extends JPanel {

    /** Notifies the host panel when a due date is clicked. */
    @FunctionalInterface public interface SelectionListener { void selected(Entry entry); }

    /** Notifies the host panel when multiple entries exist for a date. */
    @FunctionalInterface public interface MultiSelectionListener { void selected(List<Entry> entries, LocalDate date); }

    private static final Color PAID = new Color(46, 125, 50);
    private static final Color ADVANCE = new Color(21, 101, 192);
    private static final Color PARTIAL = new Color(230, 81, 0);
    private static final Color OVERDUE = new Color(198, 40, 40);
    private static final Color CANCELLED = new Color(120, 120, 120);
    private static final Color TODAY_BORDER = new Color(42, 111, 168);

    private final JLabel title = new JLabel("", SwingConstants.CENTER);
    private final JButton previous = new JButton("‹");
    private final JButton next = new JButton("›");
    private final JPanel grid = new JPanel(new GridLayout(0, 7, 3, 3));
    private final List<Entry> entries = new ArrayList<>();
    private YearMonth month = YearMonth.now();
    private LocalDate today = LocalDate.now();
    private SelectionListener listener;
    private MultiSelectionListener multiListener;

    public PaymentCalendar() { initialize(); }

    private void initialize() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.TEXT);
        for (JButton b : new JButton[]{previous, next}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 20));
            b.setForeground(Theme.ACCENT);
            b.setBackground(Color.WHITE);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        previous.addActionListener(e -> { month = month.minusMonths(1); render(); });
        next.addActionListener(e -> { month = month.plusMonths(1); render(); });
        header.add(previous, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        grid.setBackground(Color.WHITE);
        add(grid, BorderLayout.CENTER);
        add(legend(), BorderLayout.SOUTH);
        render();
    }

    private JPanel legend() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        panel.add(item(PAID, "Paid"));
        panel.add(item(ADVANCE, "Advance-covered"));
        panel.add(item(PARTIAL, "Partial"));
        panel.add(item(OVERDUE, "Overdue"));
        panel.add(item(new Color(21, 101, 192), "Upcoming"));
        return panel;
    }

    private JPanel item(Color color, String label) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panel.setOpaque(false);
        JPanel swatch = new JPanel();
        swatch.setPreferredSize(new Dimension(11, 11));
        swatch.setBackground(color);
        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        text.setForeground(Theme.MUTED);
        panel.add(swatch);
        panel.add(text);
        return panel;
    }

    /** Replaces the displayed schedule and jumps to the first due month. */
    public void setEntries(List<Entry> schedule, LocalDate asOf) {
        entries.clear();
        if (schedule != null) entries.addAll(schedule);
        today = asOf == null ? LocalDate.now() : asOf;
        month = entries.stream().map(Entry::dueDate).findFirst()
                .map(YearMonth::from).orElse(YearMonth.from(today));
        render();
    }

    public void onSelection(SelectionListener callback) { this.listener = callback; }

    public void onMultiSelection(MultiSelectionListener callback) { this.multiListener = callback; }

    private void render() {
        grid.removeAll();
        title.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear());
        for (DayOfWeek day : DayOfWeek.values())
            grid.add(heading(day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).substring(0, 3)));
        LocalDate first = month.atDay(1);
        int offset = first.getDayOfWeek().getValue() % 7; // Sunday-first grid
        LocalDate start = first.minusDays(offset);
        for (int i = 0; i < 42; i++) cell(start.plusDays(i));
        grid.revalidate();
        grid.repaint();
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Theme.MUTED);
        return label;
    }

    private void cell(LocalDate date) {
        JPanel panel = new JPanel(new BorderLayout(2, 2));
        panel.setBorder(BorderFactory.createLineBorder(new Color(238, 242, 246)));
        boolean inMonth = YearMonth.from(date).equals(month);
        JLabel number = new JLabel(Integer.toString(date.getDayOfMonth()), SwingConstants.CENTER);
        number.setFont(new Font("Segoe UI", inMonth ? Font.BOLD : Font.PLAIN, 12));
        number.setForeground(inMonth ? Theme.TEXT : new Color(180, 185, 190));
        panel.add(number, BorderLayout.CENTER);

        List<Entry> due = entries.stream().filter(e -> e.dueDate().equals(date)).toList();
        if (inMonth && !due.isEmpty()) {
            Entry entry = due.get(0);
            Color accent = color(entry.status());
            panel.setBackground(tint(accent));
            panel.setBorder(BorderFactory.createLineBorder(accent, 2));
            StringBuilder tip = new StringBuilder("<html><b>" + date + "</b><br/>");
            for (Entry e : due) tip.append(e.status()).append(" — PHP ").append(e.amountDue()).append("<br/>");
            if (due.size() > 1) {
                tip.append("<i>Click to select from ").append(due.size()).append(" entries</i>");
            }
            panel.setToolTipText(tip.append("</html>").toString());
            panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (due.size() == 1) {
                        if (listener != null) listener.selected(due.get(0));
                    } else if (multiListener != null) {
                        multiListener.selected(due, date);
                    } else if (listener != null) {
                        // Fallback: show a dialog to let user choose
                        String[] options = due.stream()
                                .map(d -> d.status() + " — PHP " + d.amountDue() + " (Bill #" + d.id() + ")")
                                .toArray(String[]::new);
                        int choice = JOptionPane.showOptionDialog(
                                panel, "Multiple entries for " + date + ". Select one:",
                                "Multiple Payments Due", JOptionPane.DEFAULT_OPTION,
                                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                        if (choice >= 0) listener.selected(due.get(choice));
                    }
                }
            });
        } else {
            panel.setBackground(inMonth ? Color.WHITE : new Color(250, 250, 250));
        }
        if (date.equals(today)) panel.setBorder(BorderFactory.createLineBorder(TODAY_BORDER, 2));
        grid.add(panel);
    }

    private static Color color(String status) {
        if (status == null) return CANCELLED;
        return switch (status) {
            case "Paid", "Settled" -> PAID;
            case "Advance-covered" -> ADVANCE;
            case "Partial" -> PARTIAL;
            case "Overdue" -> OVERDUE;
            case "Cancelled" -> CANCELLED;
            default -> new Color(21, 101, 192); // Upcoming
        };
    }

    private static Color tint(Color c) {
        return new Color(Math.min(255, c.getRed() + 200), Math.min(255, c.getGreen() + 200), Math.min(255, c.getBlue() + 200));
    }
}
