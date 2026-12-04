package uiPackage;

import model.*;
import service.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static model.Validation.ZERO;

@SuppressWarnings("serial")
public class DashboardPanel extends BasePanel {
    private JLabel occupied;
    private JLabel collected;
    private JLabel overdue;
    private JLabel vacant;
    private JTextField search;
    private JComboBox<String> status;
    private DefaultTableModel model;
    private JTable table;

    private JPanel header, content;
    private JButton openUnits;
    private JButton openTenants;
    private JButton openLeases;
    private JButton openPayments;
    private JPanel titleBar;
    private JPanel cards;
    private JPanel quick;
    private JPanel roll;
    private JPanel tools;
    private JPanel filters;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public DashboardPanel() {
        initialize();
    }

    DashboardPanel(AppContext context) {
        this();
        connect(context);
    }

    /** Layout, icons and colors: edit this method in WindowBuilder Design view. */
    private void initialize() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        header = new JPanel();
        header.setLayout(new BorderLayout(0, 12));
        header.setOpaque(false);
        content = new JPanel();
        content.setLayout(new BorderLayout(18, 18));
        content.setOpaque(false);
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        occupied = new JLabel("0 / 0");
        occupied.setFont(new Font("Segoe UI", Font.BOLD, 24));
        occupied.setForeground(Theme.TEXT);
        collected = new JLabel(Ui.money(ZERO));
        collected.setFont(new Font("Segoe UI", Font.BOLD, 22));
        collected.setForeground(Theme.TEXT);
        overdue = new JLabel("0");
        overdue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        overdue.setForeground(Theme.DANGER);
        vacant = new JLabel("0");
        vacant.setFont(new Font("Segoe UI", Font.BOLD, 24));
        vacant.setForeground(Theme.ACCENT);
        search = new JTextField(16);
        search.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        search.setForeground(Theme.TEXT);
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        search.setToolTipText("Search tenant or unit");
        status = new JComboBox<>();
        status.setModel(new DefaultComboBoxModel<>(new String[]{"All statuses","Paid","Advance-covered","Partial","Overdue","Upcoming"}));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        status.setBackground(Color.WHITE);
        status.setForeground(Theme.TEXT);
        status.setPreferredSize(new Dimension(165, 35));
        model = new DefaultTableModel(new Object[]{"ID","Unit","Tenant","Due date","Rent","Late fee","Balance","Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                for (int row = 0; row < getRowCount(); row++)
                    if (getValueAt(row, column) != null) return getValueAt(row, column).getClass();
                return Object.class;
            }
        };
        titleBar = new JPanel();
        titleBar.setLayout(new BorderLayout(12,0));
        titleBar.setOpaque(false);
        JLabel label1 = new JLabel("Property overview");
        label1.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label1.setForeground(Theme.TEXT);
        titleBar.add(label1,BorderLayout.WEST);
        cards = new JPanel();
        cards.setLayout(new GridLayout(1,4,10,0));
        cards.setOpaque(false);
        JPanel panel2 = new JPanel();
        panel2.setLayout(new BorderLayout(0, 4));
        panel2.setBackground(Color.WHITE);
        panel2.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel label3 = new JLabel("OCCUPIED UNITS");
        label3.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label3.setForeground(Theme.MUTED);
        panel2.add(label3, BorderLayout.NORTH);
        panel2.add(occupied, BorderLayout.CENTER);
        cards.add(panel2);
        JPanel panel4 = new JPanel();
        panel4.setLayout(new BorderLayout(0, 4));
        panel4.setBackground(Color.WHITE);
        panel4.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel label5 = new JLabel("RENT & ADVANCES");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label5.setForeground(Theme.MUTED);
        panel4.add(label5, BorderLayout.NORTH);
        panel4.add(collected, BorderLayout.CENTER);
        cards.add(panel4);
        collected.setToolTipText("Rent and advance payments received this month");
        JPanel panel6 = new JPanel();
        panel6.setLayout(new BorderLayout(0, 4));
        panel6.setBackground(Color.WHITE);
        panel6.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel label7 = new JLabel("OVERDUE TENANTS");
        label7.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label7.setForeground(Theme.MUTED);
        panel6.add(label7, BorderLayout.NORTH);
        panel6.add(overdue, BorderLayout.CENTER);
        cards.add(panel6);
        JPanel panel8 = new JPanel();
        panel8.setLayout(new BorderLayout(0, 4));
        panel8.setBackground(Color.WHITE);
        panel8.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel label9 = new JLabel("AVAILABLE UNITS");
        label9.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label9.setForeground(Theme.MUTED);
        panel8.add(label9, BorderLayout.NORTH);
        panel8.add(vacant, BorderLayout.CENTER);
        cards.add(panel8);
        quick = new JPanel();
        quick.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        quick.setOpaque(false);
        quick.setAlignmentX(Component.LEFT_ALIGNMENT);
        openUnits = new JButton("Add unit");
        openUnits.setFont(new Font("Segoe UI", Font.BOLD, 13));
        openUnits.setBackground(Color.WHITE);
        openUnits.setForeground(Theme.TEXT);
        openUnits.setOpaque(true);
        openUnits.setFocusPainted(false);
        openUnits.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        openUnits.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        quick.add(openUnits);
        openTenants = new JButton("Add tenant");
        openTenants.setFont(new Font("Segoe UI", Font.BOLD, 13));
        openTenants.setBackground(Color.WHITE);
        openTenants.setForeground(Theme.TEXT);
        openTenants.setOpaque(true);
        openTenants.setFocusPainted(false);
        openTenants.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        openTenants.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        quick.add(openTenants);
        openLeases = new JButton("Create lease");
        openLeases.setFont(new Font("Segoe UI", Font.BOLD, 13));
        openLeases.setBackground(Color.WHITE);
        openLeases.setForeground(Theme.TEXT);
        openLeases.setOpaque(true);
        openLeases.setFocusPainted(false);
        openLeases.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        openLeases.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        quick.add(openLeases);
        openPayments = new JButton("Record payment");
        openPayments.setFont(new Font("Segoe UI", Font.BOLD, 13));
        openPayments.setBackground(Theme.ACCENT);
        openPayments.setForeground(Color.WHITE);
        openPayments.setOpaque(true);
        openPayments.setFocusPainted(false);
        openPayments.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        openPayments.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        quick.add(openPayments);
        titleBar.add(quick,BorderLayout.EAST);
        header.add(titleBar,BorderLayout.NORTH);
        header.add(cards);
        roll = new JPanel();
        roll.setLayout(new BorderLayout(0,12));
        roll.setBackground(Color.WHITE);
        roll.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        roll.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(12,12,12,12)));
        tools = new JPanel();
        tools.setLayout(new BorderLayout(12,0));
        tools.setOpaque(false);
        JLabel label10 = new JLabel("Rent schedule");
        label10.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label10.setForeground(Theme.TEXT);
        tools.add(label10,BorderLayout.WEST);
        search.setToolTipText("Search tenant name or unit number");
        filters = new JPanel();
        filters.setLayout(new FlowLayout(FlowLayout.RIGHT,8,0));
        filters.setOpaque(false);
        filters.add(search);
        filters.add(status);
        tools.add(filters,BorderLayout.EAST);
        roll.add(tools,BorderLayout.NORTH);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(43);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(Theme.PALE);
        table.setSelectionForeground(Theme.TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(Theme.BACKGROUND);
        table.getTableHeader().setForeground(Theme.MUTED);
        table.removeColumn(table.getColumnModel().getColumn(0));
        JScrollPane scrollPane12 = new JScrollPane();
        scrollPane12.setViewportView(table);
        scrollPane12.setColumnHeaderView(table.getTableHeader());
        scrollPane12.setBorder(BorderFactory.createEmptyBorder());
        scrollPane12.getViewport().setBackground(Color.WHITE);
        scrollPane12.getVerticalScrollBar().setUnitIncrement(20);
        roll.add(scrollPane12,BorderLayout.CENTER);
        content.add(roll);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(table);
        openUnits.setVisible(context.service().getUser().can(Permission.UNITS));
        openUnits.addActionListener(e -> go("Units"));
        openTenants.setVisible(context.service().getUser().can(Permission.TENANTS));
        openTenants.addActionListener(e -> go("Tenants"));
        openLeases.setVisible(context.service().getUser().can(Permission.LEASES));
        openLeases.addActionListener(e -> go("Leases"));
        openPayments.setVisible(context.service().getUser().can(Permission.PAYMENTS));
        openPayments.addActionListener(e -> go("Payments"));
        Ui.onChange(search,this::render); status.addActionListener(e -> render());
    }

    @Override void refresh(RentalData data) { this.data=data; render(); }
    private void render() {
        long occupiedCount = data.getUnits().stream().filter(u -> "Occupied".equals(u.getStatus())).count();
        occupied.setText(occupiedCount+" / "+data.getUnits().size());
        vacant.setText(Long.toString(data.getUnits().stream().filter(u -> "Vacant".equals(u.getStatus())).count()));
        BigDecimal total = data.getPayments().stream()
                .filter(p -> p instanceof RentPayment || p instanceof AdvancePayment)
                .filter(p -> YearMonth.from(p.getDate()).equals(YearMonth.from(today())))
                .map(Payment::getAmount).reduce(ZERO,BigDecimal::add);
        collected.setText(Ui.money(total));
        Set<Long> overdueTenants = new HashSet<>();
        String query=search.getText().trim().toLowerCase(Locale.ROOT);
        String filter=(String)status.getSelectedItem();
        model.setRowCount(0);
        for (Bill bill : data.getBills()) {
            Lease lease=data.lease(bill.getLeaseId());
            if (!lease.isActive()) continue;
            Billing.Balance balance=data.balance(bill,today());
            if ("Overdue".equals(balance.status())) overdueTenants.add(lease.getTenant().getId());
            String text=(lease.getUnit().getNumber()+" "+lease.getTenant().getFullName()).toLowerCase(Locale.ROOT);
            if (!text.contains(query) || (!"All statuses".equals(filter) && !balance.status().equals(filter))) continue;
            model.addRow(new Object[]{bill.getId(),lease.getUnit().getNumber(),lease.getTenant().getFullName(),
                    bill.getDueDate(),bill.getRent(),balance.lateFee(),balance.total(),balance.status()});
        }
        overdue.setText(Integer.toString(overdueTenants.size()));
    }
}
