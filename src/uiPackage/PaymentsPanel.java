package uiPackage;

import model.*;
import service.*;
import dbAccessObjects.ScheduleDao.Entry;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static model.Validation.ZERO;

@SuppressWarnings("serial")
public class PaymentsPanel extends BasePanel {
    private JComboBox<UiChoice> lease, period;
    private JComboBox<String> type;
    private JTextField amount, date;
    private JLabel depositRequired, depositReceived, depositRemaining;
    private JLabel advanceRequired, advanceReceived, advanceRemaining;
    private JLabel credit;
    private JLabel paymentHint;
    private JButton receipt;
    private JButton record;
    private DefaultTableModel schedule;
    private DefaultTableModel history;
    private JTable scheduleTable, historyTable;
    private PaymentCalendar calendar;
    private boolean updating;

    private JPanel header, content;
    private JPanel summary;
    private JPanel selection;
    private JPanel funds;
    private JPanel breakdown;
    private JPanel scheduleCard;
    private JTabbedPane tabs;
    private JPanel form;
    private JPanel receiptDetails;
    private JPanel amountField;
    private JPanel dateField;
    private JPanel entry;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public PaymentsPanel() {
        initialize();
    }

    PaymentsPanel(AppContext context) {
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
        JLabel label1 = new JLabel("Payments & receipts");
        label1.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label1.setForeground(Theme.TEXT);
        header.add(label1, BorderLayout.NORTH);
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        lease = new JComboBox<>();
        lease.setModel(new DefaultComboBoxModel<>(new UiChoice[]{}));
        lease.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lease.setBackground(Color.WHITE);
        lease.setForeground(Theme.TEXT);
        lease.setPreferredSize(new Dimension(165, 35));
        period = new JComboBox<>();
        period.setModel(new DefaultComboBoxModel<>(new UiChoice[]{}));
        period.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        period.setBackground(Color.WHITE);
        period.setForeground(Theme.TEXT);
        period.setPreferredSize(new Dimension(165, 35));
        type = new JComboBox<>();
        type.setModel(new DefaultComboBoxModel<>(new String[]{"Rent","Advance payment","Security deposit","Late fee"}));
        type.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        type.setBackground(Color.WHITE);
        type.setForeground(Theme.TEXT);
        type.setPreferredSize(new Dimension(165, 35));
        amount = new JTextField(16);
        amount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        amount.setForeground(Theme.TEXT);
        amount.setBackground(Color.WHITE);
        amount.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        date = new JTextField(16);
        date.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        date.setForeground(Theme.TEXT);
        date.setBackground(Color.WHITE);
        date.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        depositRequired = new JLabel("—");
        depositRequired.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        depositRequired.setForeground(Theme.TEXT);
        depositReceived = new JLabel("—");
        depositReceived.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        depositReceived.setForeground(Theme.TEXT);
        depositRemaining = new JLabel("—");
        depositRemaining.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        depositRemaining.setForeground(Theme.TEXT);
        advanceRequired = new JLabel("—");
        advanceRequired.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        advanceRequired.setForeground(Theme.TEXT);
        advanceReceived = new JLabel("—");
        advanceReceived.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        advanceReceived.setForeground(Theme.TEXT);
        advanceRemaining = new JLabel("—");
        advanceRemaining.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        advanceRemaining.setForeground(Theme.TEXT);
        credit = new JLabel("Advance credit: PHP 0.00");
        credit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        credit.setForeground(Theme.MUTED);
        paymentHint = new JLabel("");
        paymentHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        paymentHint.setForeground(Theme.MUTED);
        receipt = new JButton("View selected receipt");
        receipt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        receipt.setBackground(Color.WHITE);
        receipt.setForeground(Theme.TEXT);
        receipt.setOpaque(true);
        receipt.setFocusPainted(false);
        receipt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        receipt.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        record = new JButton("Record payment");
        record.setFont(new Font("Segoe UI", Font.BOLD, 13));
        record.setBackground(Theme.ACCENT);
        record.setForeground(Color.WHITE);
        record.setOpaque(true);
        record.setFocusPainted(false);
        record.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        record.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        schedule = new DefaultTableModel(new Object[]{"ID","Period start","Due date","Rent","Late fee","Balance","Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                for (int row = 0; row < getRowCount(); row++)
                    if (getValueAt(row, column) != null) return getValueAt(row, column).getClass();
                return Object.class;
            }
        };
        history = new DefaultTableModel(new Object[]{"ID","Date","Type","Amount","Receipt"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                for (int row = 0; row < getRowCount(); row++)
                    if (getValueAt(row, column) != null) return getValueAt(row, column).getClass();
                return Object.class;
            }
        };
        scheduleTable = new JTable(schedule);
        scheduleTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        scheduleTable.setRowHeight(43);
        scheduleTable.setShowGrid(false);
        scheduleTable.setIntercellSpacing(new Dimension(0, 0));
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.setFillsViewportHeight(true);
        scheduleTable.setAutoCreateRowSorter(true);
        scheduleTable.setBackground(Color.WHITE);
        scheduleTable.setForeground(Theme.TEXT);
        scheduleTable.setSelectionBackground(Theme.PALE);
        scheduleTable.setSelectionForeground(Theme.TEXT);
        scheduleTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        scheduleTable.getTableHeader().setReorderingAllowed(false);
        scheduleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        scheduleTable.getTableHeader().setBackground(Theme.BACKGROUND);
        scheduleTable.getTableHeader().setForeground(Theme.MUTED);
        historyTable = new JTable(history);
        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyTable.setRowHeight(43);
        historyTable.setShowGrid(false);
        historyTable.setIntercellSpacing(new Dimension(0, 0));
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setFillsViewportHeight(true);
        historyTable.setAutoCreateRowSorter(true);
        historyTable.setBackground(Color.WHITE);
        historyTable.setForeground(Theme.TEXT);
        historyTable.setSelectionBackground(Theme.PALE);
        historyTable.setSelectionForeground(Theme.TEXT);
        historyTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        historyTable.getTableHeader().setReorderingAllowed(false);
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTable.getTableHeader().setBackground(Theme.BACKGROUND);
        historyTable.getTableHeader().setForeground(Theme.MUTED);
        summary = new JPanel();
        summary.setLayout(new BorderLayout());
        summary.setBackground(Color.WHITE);
        summary.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        selection = new JPanel();
        selection.setLayout(new BorderLayout(10,0));
        selection.setOpaque(false);
        JLabel label2 = new JLabel("Tenant / lease");
        label2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label2.setForeground(Theme.MUTED);
        selection.add(label2,BorderLayout.WEST);
        selection.add(lease);
        summary.add(selection);
        funds = new JPanel();
        funds.setLayout(new BorderLayout(0,8));
        funds.setOpaque(false);
        breakdown = new JPanel();
        breakdown.setLayout(new GridLayout(3,4,10,6));
        breakdown.setOpaque(false);
        JLabel label3 = new JLabel("MOVE-IN FUNDS");
        label3.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label3.setForeground(Theme.MUTED);
        breakdown.add(label3);
        JLabel label4 = new JLabel("Required");
        label4.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label4.setForeground(Theme.MUTED);
        breakdown.add(label4);
        JLabel label5 = new JLabel("Received");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label5.setForeground(Theme.MUTED);
        breakdown.add(label5);
        JLabel label6 = new JLabel("Remaining");
        label6.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label6.setForeground(Theme.MUTED);
        breakdown.add(label6);
        JLabel label7 = new JLabel("Security deposit");
        label7.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label7.setForeground(Theme.TEXT);
        breakdown.add(label7);
        breakdown.add(depositRequired);
        breakdown.add(depositReceived);
        breakdown.add(depositRemaining);
        JLabel label8 = new JLabel("Advance rent");
        label8.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label8.setForeground(Theme.TEXT);
        breakdown.add(label8);
        breakdown.add(advanceRequired);
        breakdown.add(advanceReceived);
        breakdown.add(advanceRemaining);
        funds.add(breakdown);
        funds.add(credit,BorderLayout.SOUTH);
        header.add(summary,BorderLayout.CENTER);
        scheduleCard = new JPanel();
        scheduleCard.setLayout(new BorderLayout(0,16));
        scheduleCard.setBackground(Color.WHITE);
        scheduleCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        scheduleCard.add(funds,BorderLayout.NORTH);
        scheduleTable.removeColumn(scheduleTable.getColumnModel().getColumn(0));
        historyTable.removeColumn(historyTable.getColumnModel().getColumn(0));
        tabs = new JTabbedPane();
        calendar = new PaymentCalendar();
        JScrollPane calendarScroll = new JScrollPane(calendar);
        calendarScroll.setBorder(BorderFactory.createEmptyBorder());
        calendarScroll.getViewport().setBackground(Color.WHITE);
        tabs.addTab("Calendar", calendarScroll);
        JScrollPane scrollPane9 = new JScrollPane();
        scrollPane9.setViewportView(scheduleTable);
        scrollPane9.setColumnHeaderView(scheduleTable.getTableHeader());
        scrollPane9.setBorder(BorderFactory.createEmptyBorder());
        scrollPane9.getViewport().setBackground(Color.WHITE);
        scrollPane9.getVerticalScrollBar().setUnitIncrement(20);
        tabs.addTab("Payment schedule",scrollPane9);
        JScrollPane scrollPane10 = new JScrollPane();
        scrollPane10.setViewportView(historyTable);
        scrollPane10.setColumnHeaderView(historyTable.getTableHeader());
        scrollPane10.setBorder(BorderFactory.createEmptyBorder());
        scrollPane10.getViewport().setBackground(Color.WHITE);
        scrollPane10.getVerticalScrollBar().setUnitIncrement(20);
        tabs.addTab("Receipt history",scrollPane10);
        scheduleCard.add(tabs);
        receipt.setEnabled(false);
        receipt.setToolTipText("Open Receipt history and select a receipt.");
        JPanel panel11 = new JPanel();
        panel11.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel11.setOpaque(false);
        panel11.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel11.add(receipt);
        scheduleCard.add(panel11,BorderLayout.SOUTH);
        content.add(scheduleCard);
        form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label12 = new JLabel("Record a collection");
        label12.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label12.setForeground(Theme.TEXT);
        label12.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(label12);
        form.add(Box.createVerticalStrut(18));
        JPanel panel13 = new JPanel();
        panel13.setLayout(new BorderLayout(0, 7));
        panel13.setOpaque(false);
        JLabel label14 = new JLabel("Payment type");
        label14.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label14.setForeground(Theme.MUTED);
        label14.setLabelFor(type);
        panel13.add(label14, BorderLayout.NORTH);
        panel13.add(type, BorderLayout.CENTER);
        panel13.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel13.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel13);
        form.add(Box.createVerticalStrut(12));
        JPanel panel15 = new JPanel();
        panel15.setLayout(new BorderLayout(0, 7));
        panel15.setOpaque(false);
        JLabel label16 = new JLabel("Rental period");
        label16.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label16.setForeground(Theme.MUTED);
        label16.setLabelFor(period);
        panel15.add(label16, BorderLayout.NORTH);
        panel15.add(period, BorderLayout.CENTER);
        panel15.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel15.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel15);
        form.add(Box.createVerticalStrut(12));
        receiptDetails = new JPanel();
        receiptDetails.setLayout(new GridLayout(1,2,10,0));
        receiptDetails.setOpaque(false);
        amountField = new JPanel();
        amountField.setLayout(new BoxLayout(amountField, BoxLayout.Y_AXIS));
        amountField.setOpaque(false);
        amountField.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateField = new JPanel();
        dateField.setLayout(new BoxLayout(dateField, BoxLayout.Y_AXIS));
        dateField.setOpaque(false);
        dateField.setAlignmentX(Component.LEFT_ALIGNMENT);
        amount.setColumns(8);
        date.setColumns(8);
        JPanel panel17 = new JPanel();
        panel17.setLayout(new BorderLayout(0, 7));
        panel17.setOpaque(false);
        JLabel label18 = new JLabel("Amount (PHP) *");
        label18.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label18.setForeground(Theme.MUTED);
        label18.setLabelFor(amount);
        panel17.add(label18, BorderLayout.NORTH);
        panel17.add(amount, BorderLayout.CENTER);
        panel17.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel17.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountField.add(panel17);
        amountField.add(Box.createVerticalStrut(12));
        JPanel panel19 = new JPanel();
        panel19.setLayout(new BorderLayout(0, 7));
        panel19.setOpaque(false);
        JLabel label20 = new JLabel("Payment date *");
        label20.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label20.setForeground(Theme.MUTED);
        label20.setLabelFor(date);
        panel19.add(label20, BorderLayout.NORTH);
        panel19.add(date, BorderLayout.CENTER);
        panel19.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel19.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateField.add(panel19);
        dateField.add(Box.createVerticalStrut(12));
        date.setToolTipText("Payment date in YYYY-MM-DD format");
        receiptDetails.add(amountField);
        receiptDetails.add(dateField);
        receiptDetails.setAlignmentX(Component.LEFT_ALIGNMENT);
        receiptDetails.setMaximumSize(new Dimension(Integer.MAX_VALUE,79));
        form.add(receiptDetails);
        paymentHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(paymentHint);
        form.add(Box.createVerticalStrut(8));
        JPanel panel21 = new JPanel();
        panel21.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel21.setOpaque(false);
        panel21.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel21.add(record);
        form.add(panel21);
        entry = new JPanel();
        entry.setLayout(new BorderLayout());
        entry.setBackground(Color.WHITE);
        entry.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        entry.setPreferredSize(new Dimension(320, 0));
        JPanel panel22 = new JPanel();
        panel22.setLayout(new BorderLayout());
        panel22.setOpaque(false);
        panel22.add(form, BorderLayout.NORTH);
        JScrollPane scrollPane23 = new JScrollPane();
        scrollPane23.setViewportView(panel22);
        scrollPane23.setBorder(BorderFactory.createEmptyBorder());
        scrollPane23.getViewport().setBackground(Color.WHITE);
        scrollPane23.getVerticalScrollBar().setUnitIncrement(20);
        entry.add(scrollPane23, BorderLayout.CENTER);
        content.add(entry,BorderLayout.EAST);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(scheduleTable);
        Ui.configureTable(historyTable);
historyTable.getSelectionModel().addListSelectionListener(e -> receipt.setEnabled(tabs.getSelectedIndex()==2 && historyTable.getSelectedRow()>=0));
        tabs.addChangeListener(e -> receipt.setEnabled(tabs.getSelectedIndex()==2 && historyTable.getSelectedRow()>=0));
        receipt.addActionListener(e -> action(() -> {
            long id=Ui.selectedId(historyTable);
            Payment p=data.getPayments().stream().filter(x -> x.getId()==id).findFirst().orElseThrow();
            Documents.show(this,"Payment receipt",ExportService.receipt(p,data.lease(p.getLeaseId())));
        }));
        date.setText(today().toString());
        lease.addActionListener(e -> { if (!updating) renderAccount(); });
        period.addActionListener(e -> { if (!updating) suggestAmount(); });
        type.addActionListener(e -> { refreshPeriods(); suggestAmount(); });
        Ui.onChange(date,() -> {
            try { Ui.date(date); refreshPeriods(); suggestAmount(); }
            catch (IllegalArgumentException ignored) { /* Wait for a complete date. */ }
        });
        record.addActionListener(e -> action(() -> {
            long leaseId=Ui.choice(lease);
            String paymentType=(String)type.getSelectedItem();
            Long billId=("Rent".equals(paymentType) || "Late fee".equals(paymentType)) ? Ui.choice(period) : null;
            BigDecimal value=Ui.amount(amount,"Payment amount"); LocalDate paid=Ui.date(date);
            context.mutate(() -> context.service().recordPayment(leaseId,billId,paymentType,value,paid),p ->
                    Documents.show(this,"Payment receipt",ExportService.receipt(p,context.data().lease(p.getLeaseId()))));
        }));
        scheduleTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || scheduleTable.getSelectedRow()<0 || !period.isEnabled()) return;
            long bill=Ui.selectedId(scheduleTable); Ui.select(period,bill);
            if (period.getSelectedItem()==null || Ui.choice(period)!=bill) {
                period.setSelectedIndex(-1); record.setEnabled(false);
                paymentHint.setText("No unpaid amount for this period and date.");
            }
        });
        calendar.onSelection(entry -> {
            tabs.setSelectedIndex(1);
            for (int row=0; row<schedule.getRowCount(); row++)
                if (((Number)schedule.getValueAt(row,0)).longValue()==entry.id()) {
                    scheduleTable.setRowSelectionInterval(row,row);
                    scheduleTable.scrollRectToVisible(scheduleTable.getCellRect(row,0,true));
                    break;
                }
        });
    }

    void selectLease(long id) { Ui.select(lease,id); }
    @Override void refresh(RentalData data) {
        this.data=data; updating=true;
        Ui.choices(lease,data.getLeases().stream().map(l -> new UiChoice(l.getId(),
                l.getTenant().getFullName()+" · Unit "+l.getUnit().getNumber()+" · #"+l.getId()+" ("+l.getStatus()+")")).toList());
        updating=false; renderAccount();
    }
    private void renderAccount() {
        schedule.setRowCount(0); history.setRowCount(0);
        if (lease.getSelectedItem()==null) {
            updating=true; period.removeAllItems(); updating=false; record.setEnabled(false);
            for (JLabel label:new JLabel[]{depositRequired,depositReceived,depositRemaining,advanceRequired,advanceReceived,advanceRemaining}) label.setText(Ui.money(ZERO));
            credit.setText(""); paymentHint.setText("");
            calendar.setEntries(List.of(), today());
            amount.setText(""); return;
        }
        long id=Ui.choice(lease); Lease selected=data.lease(id);
        calendar.setEntries(data.schedule(id), today());
        refreshPeriods();
        DepositSettlement settlement=data.settlement(id);
        // Use payment_schedule view status (same as calendar) so table matches calendar exactly
        Map<LocalDate, String> viewStatus = data.schedule(id).stream()
                .collect(Collectors.toMap(Entry::dueDate, Entry::status, (a, b) -> a));
        for (Bill bill:data.bills(id)) {
            Billing.Balance b=data.balance(bill,today());
            String status = viewStatus.getOrDefault(bill.getDueDate(), b.status());
            if (settlement!=null) status=bill.getPeriodStart().isAfter(settlement.getMoveOutDate()) ? "Cancelled" : "Settled";
            schedule.addRow(new Object[]{bill.getId(),bill.getPeriodStart(),bill.getDueDate(),bill.getRent(),b.lateFee(),
                    settlement==null ? b.total() : ZERO,status});
        }
        ArrayList<Payment> payments=new ArrayList<>(data.payments(id)); Collections.reverse(payments);
        for (Payment p:payments) history.addRow(new Object[]{p.getId(),p.getDate(),p.getType(),p.getAmount(),p.getReceiptNumber()});
        depositRequired.setText(Ui.money(selected.getDepositRequired())); depositReceived.setText(Ui.money(data.deposit(id)));
        depositRemaining.setText(selected.isActive() ? Ui.money(selected.getDepositRequired().subtract(data.deposit(id)).max(ZERO)) : "Lease closed");
        advanceRequired.setText(Ui.money(selected.getAdvanceRequired())); advanceReceived.setText(Ui.money(data.advanceReceived(id)));
        advanceRemaining.setText(selected.isActive() ? Ui.money(selected.getAdvanceRequired().subtract(data.advanceReceived(id)).max(ZERO)) : "Lease closed");
        credit.setText(selected.isActive() ? "Advance credit: "+Ui.money(data.unusedAdvance(id)) : "Lease closed");
        record.setEnabled(selected.isActive()); suggestAmount();
    }
    private void refreshPeriods() {
        if (updating || lease.getSelectedItem()==null) return;
        LocalDate paid;
        try { paid=Ui.date(date); } catch (IllegalArgumentException ignored) { paid=today(); }
        LocalDate cutoff=paid;
        boolean fees="Late fee".equals(type.getSelectedItem());
        updating=true;
        Ui.choices(period,data.bills(Ui.choice(lease)).stream().filter(b -> !b.getDueDate().isAfter(cutoff))
                .filter(b -> {
                    Billing.Balance balance=data.balance(b,cutoff);
                    return (fees ? balance.feeBalance() : balance.rentBalance()).signum()>0;
                }).map(b -> new UiChoice(b.getId(),b.getPeriodStart()+" – "+b.getPeriodEnd())).toList());
        updating=false;
    }
    private void suggestAmount() {
        if (updating) return;
        boolean billRequired="Rent".equals(type.getSelectedItem()) || "Late fee".equals(type.getSelectedItem());
        period.setEnabled(billRequired);
        if (lease.getSelectedItem()==null) return;
        long leaseId=Ui.choice(lease); Lease l=data.lease(leaseId);
        String hint=switch ((String)type.getSelectedItem()) {
            case "Security deposit" -> "<html>Held for move-out deductions and refund.<br>It does not pay monthly rent.</html>";
            case "Advance payment" -> "<html>Applies to the earliest unpaid rent first.<br>It may cover overdue rent before future months.</html>";
            case "Late fee" -> "<html>Pays accrued fees for the selected period.<br>Rent is recorded separately.</html>";
            default -> "<html>Pays rent for the selected due period.<br>Use Advance payment for future rent.</html>";
        };
        type.setToolTipText(hint);
        paymentHint.setText(l.isActive() ? "" : "Lease closed. See Settlements.");
        record.setEnabled(l.isActive() && (!billRequired || period.getSelectedItem()!=null));
        if (l.isActive() && billRequired && period.getSelectedItem()==null)
            paymentHint.setText("No unpaid "+("Late fee".equals(type.getSelectedItem()) ? "late fees" : "rent")+" for this date.");
        BigDecimal suggested=ZERO;
        if ("Security deposit".equals(type.getSelectedItem())) {
            suggested=l.getDepositRequired().subtract(data.deposit(leaseId)).max(ZERO);
            if (suggested.signum()==0) {
                record.setEnabled(false);
                paymentHint.setText("Deposit already received.");
            }
        }
        else if ("Advance payment".equals(type.getSelectedItem())) {
            BigDecimal remaining=l.getAdvanceRequired().subtract(data.advanceReceived(leaseId)).max(ZERO);
            suggested=remaining.signum()>0 ? remaining : l.getMonthlyRent();
        }
        else if (period.getSelectedItem()!=null) {
            LocalDate asOf=today();
            try { asOf=Ui.date(date); } catch (IllegalArgumentException ignored) { /* Keep the current-day suggestion while typing. */ }
            Billing.Balance b=data.balance(data.bill(Ui.choice(period)),asOf);
            suggested="Rent".equals(type.getSelectedItem()) ? b.rentBalance() : b.feeBalance();
        }
        amount.setText(suggested.toPlainString());
    }
}
