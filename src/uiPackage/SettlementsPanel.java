package uiPackage;

import model.*;
import service.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class SettlementsPanel extends BasePanel {
    private JComboBox<UiChoice> lease;
    private JTextField moveOut, damages, description;
    private JLabel depositValue, creditValue;
    private JLabel rentValue, feeValue;
    private JLabel refundValue, owedValue;
    private JLabel overviewTitle;
    private DefaultTableModel model;
    private JTable table;
    private JButton approve;
    private JButton save;
    private JButton slip, paid, collect;
    private JLabel stepStatus;
    private DepositSettlement preview;
    private boolean updating;
    private Long selectSettlementIdAfterRefresh;

    private JPanel header, content;
    private JPanel guide;
    private JPanel steps;
    private JPanel left;
    private JPanel overviewCard;
    private JPanel overview;
    private JPanel history;
    private JPanel form;
    private JButton calculate;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public SettlementsPanel() {
        initialize();
    }

    SettlementsPanel(AppContext context) {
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
        JLabel label1 = new JLabel("Move-out settlement");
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
        moveOut = new JTextField(16);
        moveOut.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        moveOut.setForeground(Theme.TEXT);
        moveOut.setBackground(Color.WHITE);
        moveOut.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        damages = new JTextField(16);
        damages.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        damages.setForeground(Theme.TEXT);
        damages.setBackground(Color.WHITE);
        damages.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        description = new JTextField(16);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(Theme.TEXT);
        description.setBackground(Color.WHITE);
        description.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        depositValue = new JLabel("—");
        depositValue.setFont(new Font("Segoe UI", Font.BOLD, 19));
        depositValue.setForeground(Theme.TEXT);
        creditValue = new JLabel("—");
        creditValue.setFont(new Font("Segoe UI", Font.BOLD, 19));
        creditValue.setForeground(Theme.TEXT);
        rentValue = new JLabel("—");
        rentValue.setFont(new Font("Segoe UI", Font.BOLD, 19));
        rentValue.setForeground(Theme.TEXT);
        feeValue = new JLabel("—");
        feeValue.setFont(new Font("Segoe UI", Font.BOLD, 19));
        feeValue.setForeground(Theme.TEXT);
        refundValue = new JLabel("—");
        refundValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        refundValue.setForeground(Theme.ACCENT);
        owedValue = new JLabel("—");
        owedValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        owedValue.setForeground(Theme.DANGER);
        overviewTitle = new JLabel("Settlement overview");
        overviewTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        overviewTitle.setForeground(Theme.MUTED);
        model = new DefaultTableModel(new Object[]{"ID","Tenant","Unit","Move-out","Refund","Still owed","Refund status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                for (int row = 0; row < getRowCount(); row++)
                    if (getValueAt(row, column) != null) return getValueAt(row, column).getClass();
                return Object.class;
            }
        };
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
        approve = new JButton("2. Close lease");
        approve.setFont(new Font("Segoe UI", Font.BOLD, 13));
        approve.setBackground(Theme.ACCENT);
        approve.setForeground(Color.WHITE);
        approve.setOpaque(true);
        approve.setFocusPainted(false);
        approve.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        approve.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        save = new JButton("2. Save calculation (lease stays active)");
        save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        save.setBackground(new Color(21, 101, 192));
        save.setForeground(Color.WHITE);
        save.setOpaque(true);
        save.setFocusPainted(false);
        save.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        slip = new JButton("View settlement slip");
        slip.setFont(new Font("Segoe UI", Font.BOLD, 13));
        slip.setBackground(Color.WHITE);
        slip.setForeground(Theme.TEXT);
        slip.setOpaque(true);
        slip.setFocusPainted(false);
        slip.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        slip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        paid = new JButton("3. Confirm refund paid");
        paid.setFont(new Font("Segoe UI", Font.BOLD, 13));
        paid.setBackground(Color.WHITE);
        paid.setForeground(Theme.TEXT);
        paid.setOpaque(true);
        paid.setFocusPainted(false);
        paid.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        paid.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        collect = new JButton("Record collection against owed");
        collect.setFont(new Font("Segoe UI", Font.BOLD, 13));
        collect.setBackground(new Color(22, 163, 74));
        collect.setForeground(Color.WHITE);
        collect.setOpaque(true);
        collect.setFocusPainted(false);
        collect.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        collect.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        stepStatus = new JLabel("");
        stepStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stepStatus.setForeground(Theme.TEXT);
        guide = new JPanel();
        guide.setLayout(new BorderLayout(0,8));
        guide.setOpaque(false);
        steps = new JPanel();
        steps.setLayout(new GridLayout(1,5,12,0));
        steps.setOpaque(false);
        JLabel label2 = new JLabel("1. Calculate");
        label2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label2.setForeground(Theme.MUTED);
        steps.add(label2);
        JLabel label3 = new JLabel("2. Save (lease active)");
        label3.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label3.setForeground(Theme.MUTED);
        steps.add(label3);
        JLabel label4 = new JLabel("3. Collect owed");
        label4.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label4.setForeground(Theme.MUTED);
        steps.add(label4);
        JLabel label5 = new JLabel("4. Close lease");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label5.setForeground(Theme.MUTED);
        steps.add(label5);
        JLabel label6 = new JLabel("5. Confirm refund");
        label6.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label6.setForeground(Theme.MUTED);
        steps.add(label6);
        guide.add(steps);
        guide.add(stepStatus,BorderLayout.SOUTH);
        header.add(guide,BorderLayout.CENTER);
        left = new JPanel();
        left.setLayout(new BorderLayout(0,18));
        left.setOpaque(false);
        overviewCard = new JPanel();
        overviewCard.setLayout(new BorderLayout(0,8));
        overviewCard.setBackground(Color.WHITE);
        overviewCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        overviewCard.add(overviewTitle,BorderLayout.NORTH);
        overview = new JPanel();
        overview.setLayout(new GridLayout(2,3,18,12));
        overview.setOpaque(false);
        JPanel panel5 = new JPanel();
        panel5.setLayout(new BorderLayout(0, 6));
        panel5.setOpaque(false);
        JLabel label6b = new JLabel("SECURITY DEPOSIT RECEIVED");
        label6b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label6b.setForeground(Theme.MUTED);
        panel5.add(label6b, BorderLayout.NORTH);
        panel5.add(depositValue, BorderLayout.CENTER);
        overview.add(panel5);
        JPanel panel7 = new JPanel();
        panel7.setLayout(new BorderLayout(0, 6));
        panel7.setOpaque(false);
        JLabel label8 = new JLabel("UNUSED ADVANCE CREDIT");
        label8.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label8.setForeground(Theme.MUTED);
        panel7.add(label8, BorderLayout.NORTH);
        panel7.add(creditValue, BorderLayout.CENTER);
        overview.add(panel7);
        JPanel panel9 = new JPanel();
        panel9.setLayout(new BorderLayout(0, 6));
        panel9.setOpaque(false);
        JLabel label10 = new JLabel("UNPAID RENT");
        label10.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label10.setForeground(Theme.MUTED);
        panel9.add(label10, BorderLayout.NORTH);
        panel9.add(rentValue, BorderLayout.CENTER);
        overview.add(panel9);
        JPanel panel11 = new JPanel();
        panel11.setLayout(new BorderLayout(0, 6));
        panel11.setOpaque(false);
        JLabel label12 = new JLabel("UNPAID LATE FEES");
        label12.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label12.setForeground(Theme.MUTED);
        panel11.add(label12, BorderLayout.NORTH);
        panel11.add(feeValue, BorderLayout.CENTER);
        overview.add(panel11);
        JPanel panel13 = new JPanel();
        panel13.setLayout(new BorderLayout(0, 6));
        panel13.setOpaque(false);
        JLabel label14 = new JLabel("REFUND TO TENANT");
        label14.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label14.setForeground(Theme.MUTED);
        panel13.add(label14, BorderLayout.NORTH);
        panel13.add(refundValue, BorderLayout.CENTER);
        overview.add(panel13);
        JPanel panel15 = new JPanel();
        panel15.setLayout(new BorderLayout(0, 6));
        panel15.setOpaque(false);
        JLabel label16 = new JLabel("AMOUNT STILL OWED");
        label16.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label16.setForeground(Theme.MUTED);
        panel15.add(label16, BorderLayout.NORTH);
        panel15.add(owedValue, BorderLayout.CENTER);
        overview.add(panel15);
        overviewCard.add(overview);
        left.add(overviewCard,BorderLayout.NORTH);
        history = new JPanel();
        history.setLayout(new BorderLayout(0,8));
        history.setBackground(Color.WHITE);
        history.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JLabel label17 = new JLabel("Approved settlements");
        label17.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label17.setForeground(Theme.TEXT);
        history.add(label17,BorderLayout.NORTH);
        table.removeColumn(table.getColumnModel().getColumn(0));
        table.setRowHeight(35);
        JScrollPane scrollPane18 = new JScrollPane();
        scrollPane18.setViewportView(table);
        scrollPane18.setColumnHeaderView(table.getTableHeader());
        scrollPane18.setBorder(BorderFactory.createEmptyBorder());
        scrollPane18.getViewport().setBackground(Color.WHITE);
        scrollPane18.getVerticalScrollBar().setUnitIncrement(20);
        history.add(scrollPane18);
        slip.setEnabled(false);
        paid.setEnabled(false);
        JPanel panel19 = new JPanel();
        panel19.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel19.setOpaque(false);
        panel19.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel19.add(slip);
        panel19.add(paid);
        history.add(panel19,BorderLayout.SOUTH);
        left.add(history);
        content.add(left);
        form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label20 = new JLabel("Review an account");
        label20.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label20.setForeground(Theme.TEXT);
        label20.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(label20);
        form.add(Box.createVerticalStrut(18));
        JPanel panel21 = new JPanel();
        panel21.setLayout(new BorderLayout(0, 7));
        panel21.setOpaque(false);
        JLabel label22 = new JLabel("Active tenant / lease");
        label22.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label22.setForeground(Theme.MUTED);
        label22.setLabelFor(lease);
        panel21.add(label22, BorderLayout.NORTH);
        panel21.add(lease, BorderLayout.CENTER);
        panel21.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel21.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel21);
        form.add(Box.createVerticalStrut(12));
        JPanel panel23 = new JPanel();
        panel23.setLayout(new BorderLayout(0, 7));
        panel23.setOpaque(false);
        JLabel label24 = new JLabel("Move-out / cancellation · YYYY-MM-DD");
        label24.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label24.setForeground(Theme.MUTED);
        label24.setLabelFor(moveOut);
        panel23.add(label24, BorderLayout.NORTH);
        panel23.add(moveOut, BorderLayout.CENTER);
        panel23.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel23.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel23);
        form.add(Box.createVerticalStrut(12));
        JPanel panel25 = new JPanel();
        panel25.setLayout(new BorderLayout(0, 7));
        panel25.setOpaque(false);
        JLabel label26 = new JLabel("Damage charge (PHP)");
        label26.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label26.setForeground(Theme.MUTED);
        label26.setLabelFor(damages);
        panel25.add(label26, BorderLayout.NORTH);
        panel25.add(damages, BorderLayout.CENTER);
        panel25.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel25.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel25);
        form.add(Box.createVerticalStrut(12));
        JPanel panel27 = new JPanel();
        panel27.setLayout(new BorderLayout(0, 7));
        panel27.setOpaque(false);
        JLabel label28 = new JLabel("Damage description");
        label28.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label28.setForeground(Theme.MUTED);
        label28.setLabelFor(description);
        panel27.add(label28, BorderLayout.NORTH);
        panel27.add(description, BorderLayout.CENTER);
        panel27.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel27.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel27);
        form.add(Box.createVerticalStrut(12));
        calculate = new JButton("1. Calculate settlement");
        calculate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        calculate.setBackground(Color.WHITE);
        calculate.setForeground(Theme.TEXT);
        calculate.setOpaque(true);
        calculate.setFocusPainted(false);
        calculate.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        calculate.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel panel29 = new JPanel();
        panel29.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel29.setOpaque(false);
        panel29.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel29.add(calculate);
        form.add(panel29);
        form.add(Box.createVerticalStrut(8));
        save = new JButton("2. Save calculation (lease stays active)");
        save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        save.setBackground(new Color(21, 101, 192));
        save.setForeground(Color.WHITE);
        save.setOpaque(true);
        save.setFocusPainted(false);
        save.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel panelSave = new JPanel();
        panelSave.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panelSave.setOpaque(false);
        panelSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelSave.add(save);
        form.add(panelSave);
        form.add(Box.createVerticalStrut(8));
        collect = new JButton("Record collection against owed");
        collect.setFont(new Font("Segoe UI", Font.BOLD, 13));
        collect.setBackground(new Color(22, 163, 74));
        collect.setForeground(Color.WHITE);
        collect.setOpaque(true);
        collect.setFocusPainted(false);
        collect.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        collect.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel panelCollect = new JPanel();
        panelCollect.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panelCollect.setOpaque(false);
        panelCollect.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelCollect.add(collect);
        form.add(panelCollect);
        form.add(Box.createVerticalStrut(8));
        JPanel panel30 = new JPanel();
        panel30.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel30.setOpaque(false);
        panel30.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel30.add(approve);
        form.add(panel30);
        calculate.setToolTipText("Started rental periods are charged in full; future periods are cancelled");
        save.setToolTipText("Save the calculation without closing the lease - you can still collect payments");
        collect.setToolTipText("Record a payment from tenant against the owed amount");
        approve.setToolTipText("Approve the calculation, close the lease and release the unit");
        paid.setToolTipText("Confirm only after returning the refund to the tenant");
        JPanel panel31 = new JPanel();
        panel31.setLayout(new BorderLayout());
        panel31.setBackground(Color.WHITE);
        panel31.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        panel31.setPreferredSize(new Dimension(320, 0));
        JPanel panel32 = new JPanel();
        panel32.setLayout(new BorderLayout());
        panel32.setOpaque(false);
        panel32.add(form, BorderLayout.NORTH);
        JScrollPane scrollPane33 = new JScrollPane();
        scrollPane33.setViewportView(panel32);
        scrollPane33.setBorder(BorderFactory.createEmptyBorder());
        scrollPane33.getViewport().setBackground(Color.WHITE);
        scrollPane33.getVerticalScrollBar().setUnitIncrement(20);
        panel31.add(scrollPane33, BorderLayout.CENTER);
        content.add(panel31,BorderLayout.EAST);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(table);
        moveOut.setText(today().toString()); damages.setText("0.00"); approve.setEnabled(false); save.setEnabled(false);
        calculate.addActionListener(e -> action(() -> {
            LocalDate date=Ui.date(moveOut);
            if (date.isAfter(today())) throw new IllegalArgumentException("Move-out date must be today or earlier.");
            table.clearSelection();
            preview=data.preview(Ui.choice(lease),date,Ui.amount(damages,"Damage charge"),description.getText(),context.service().getUser().getId());
            showPreview(); approve.setEnabled(true); save.setEnabled(true);
            stepStatus.setText("Review the amounts before saving or closing the lease.");
        }));
        save.addActionListener(e -> action(() -> {
            if (preview==null) throw new IllegalArgumentException("Preview this settlement first.");
            DepositSettlement savedPreview=preview;
            if (Ui.confirm(this,"Save this calculation? The lease stays active so you can still collect payments.\nRefund to return: "+Ui.money(preview.getRefund())
                    +"\nTenant still owes: "+Ui.money(preview.getAmountOwed())))
                context.mutate(() -> context.service().saveSettlement(savedPreview),s -> {
                    Ui.selectRow(table, s.getId()); showRefundStep();
                    Documents.show(this,"Settlement calculation saved",ExportService.settlement(s,context.data().lease(s.getLeaseId())));
                });
        }));
        approve.addActionListener(e -> action(() -> {
            DepositSettlement selected = table.getSelectedRow() >= 0 ? selectedSettlement() : null;
            if (selected != null && data.lease(selected.getLeaseId()).isActive()) {
                if (selected.getAmountOwed().signum() > 0)
                    throw new IllegalArgumentException("Tenant still owes " + Ui.money(selected.getAmountOwed()) + ". Collect payment before closing lease.");
                if (Ui.confirm(this,"Close lease for this settlement?\nRefund to return: "+Ui.money(selected.getRefund())
                        +"\nAfter returning a refund, confirm step 5."))
                    context.mutate(() -> context.service().approveSettlement(selected),s -> {
                        Ui.selectRow(table, s.getId()); showRefundStep();
                        Documents.show(this,"Settlement slip",ExportService.settlement(s,context.data().lease(s.getLeaseId())));
                    });
                return;
            }
            if (preview==null) throw new IllegalArgumentException("Preview this settlement first.");
            DepositSettlement approvedPreview=preview;
            if (Ui.confirm(this,"Approve these amounts, close the lease and release the unit?\nRefund to return: "+Ui.money(preview.getRefund())
                    +"\nTenant still owes: "+Ui.money(preview.getAmountOwed())+"\nAfter returning a refund, complete step 5."))
                context.mutate(() -> context.service().approveSettlement(approvedPreview),s -> {
                    Ui.selectRow(table, s.getId()); showRefundStep();
                    Documents.show(this,"Settlement slip",ExportService.settlement(s,context.data().lease(s.getLeaseId())));
                });
        }));
        slip.addActionListener(e -> action(() -> {
            DepositSettlement s=selectedSettlement();
            Documents.show(this,"Settlement slip",ExportService.settlement(s,data.lease(s.getLeaseId())));
        }));
        paid.addActionListener(e -> action(() -> {
            DepositSettlement s=selectedSettlement();
            if (s.getRefund().signum()==0 || "Paid".equals(s.getRefundStatus())) throw new IllegalArgumentException("Select an unpaid refund with a positive amount.");
            if (Ui.confirm(this,"Confirm that "+Ui.money(s.getRefund())+" has been returned to the tenant?"))
                context.mutate(() -> { context.service().markRefundPaid(s.getId()); return null; },
                        () -> JOptionPane.showMessageDialog(this,"Refund marked as paid. The table will refresh.","Done",JOptionPane.INFORMATION_MESSAGE));
        }));
        collect.addActionListener(e -> action(() -> {
            DepositSettlement s=selectedSettlement();
            if (s.getAmountOwed().signum()==0) throw new IllegalArgumentException("Nothing owed to collect.");
            String amt=JOptionPane.showInputDialog(this,"Record collection against settlement #"+s.getId()
                    +"\nTenant owes: "+Ui.money(s.getAmountOwed())+"\nEnter amount received (partial OK):", s.getAmountOwed().toPlainString());
            if (amt==null) return;
            BigDecimal amount;
            try { amount = new BigDecimal(amt.trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid amount."); }
            if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
            if (amount.compareTo(s.getAmountOwed()) > 0)
                throw new IllegalArgumentException("Amount exceeds amount owed ("+Ui.money(s.getAmountOwed())+").");
            context.mutate(() -> { context.service().recordSettlementCollection(s.getId(), amount); return null; },
                    () -> JOptionPane.showMessageDialog(this,"Collection recorded. Settlement amounts updated.","Done",JOptionPane.INFORMATION_MESSAGE));
        }));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) showRefundStep();
        });
        Ui.onChange(moveOut,this::invalidatePreview); Ui.onChange(damages,this::invalidatePreview);
        Ui.onChange(description,this::invalidatePreview); lease.addActionListener(e -> { if (!updating) invalidatePreview(); });
    }

    void selectLease(long id) { Ui.select(lease,id); }
    private DepositSettlement selectedSettlement() {
        long id=Ui.selectedId(table);
        return data.getSettlements().stream().filter(s -> s.getId()==id).findFirst().orElseThrow();
    }
    private void invalidatePreview() {
        preview=null; approve.setEnabled(false); save.setEnabled(false); collect.setEnabled(false);
        table.clearSelection();
        for (JLabel l:new JLabel[]{depositValue,creditValue,rentValue,feeValue,refundValue,owedValue}) l.setText("—");
        stepStatus.setText("");
        overviewTitle.setText("Settlement overview");
    }
    private void showRefundStep() {
        boolean selected=table.getSelectedRow()>=0; slip.setEnabled(selected); paid.setEnabled(false); save.setEnabled(false); collect.setEnabled(false);
        if (!selected) return;
        DepositSettlement settlement=selectedSettlement();
        preview=null; approve.setEnabled(false); showAmounts(settlement);
        boolean pending=settlement.getRefund().signum()>0 && !"Paid".equals(settlement.getRefundStatus());
        paid.setEnabled(pending);
        boolean owed=settlement.getAmountOwed().signum()>0;
        collect.setEnabled(owed);
        Lease l=data.lease(settlement.getLeaseId());
        boolean canClose=l.isActive() && settlement.getAmountOwed().signum()==0;
        approve.setEnabled(canClose);
        if (pending) stepStatus.setText("Refund to return: "+Ui.money(settlement.getRefund()));
        else if (settlement.getRefund().signum()>0) stepStatus.setText("Refund paid.");
        else if (owed) stepStatus.setText("Tenant owes "+Ui.money(settlement.getAmountOwed())+" — collect before closing lease");
        else if (l.isActive()) stepStatus.setText("All settled. Click 'Close lease' to finalize.");
        else stepStatus.setText("Lease closed. Nothing owed.");
    }
    private void showPreview() {
        showAmounts(preview);
    }
    private void showAmounts(DepositSettlement settlement) {
        Lease account=data.lease(settlement.getLeaseId());
        overviewTitle.setText((settlement.getId()==0 ? "Calculation: " : "Settlement #"+settlement.getId()+": ")
                +account.getTenant().getFullName()+" · Unit "+account.getUnit().getNumber());
        overviewTitle.setToolTipText(overviewTitle.getText());
        depositValue.setText(Ui.money(settlement.getDepositHeld())); creditValue.setText(Ui.money(settlement.getAdvanceCredit()));
        rentValue.setText(Ui.money(settlement.getUnpaidRent())); feeValue.setText(Ui.money(settlement.getLateFees()));
        refundValue.setText(Ui.money("Paid".equals(settlement.getRefundStatus()) ? BigDecimal.ZERO : settlement.getRefund()));
        owedValue.setText(Ui.money(settlement.getAmountOwed()));
    }
    @Override void refresh(RentalData data) {
        long selected = selectSettlementIdAfterRefresh != null ? selectSettlementIdAfterRefresh
                : (table.getSelectedRow()<0 ? 0 : Ui.selectedId(table));
        this.data=data; updating=true;
        Ui.choices(lease,data.getLeases().stream().filter(Lease::isActive).map(l -> new UiChoice(l.getId(),
                l.getTenant().getFullName()+" · Unit "+l.getUnit().getNumber()+" · #"+l.getId())).toList());
        invalidatePreview(); model.setRowCount(0);
        for (DepositSettlement s:data.getSettlements()) {
            Lease l=data.lease(s.getLeaseId());
            model.addRow(new Object[]{s.getId(),l.getTenant().getFullName(),l.getUnit().getNumber(),s.getMoveOutDate(),
                    "Paid".equals(s.getRefundStatus()) ? BigDecimal.ZERO : s.getRefund(), s.getAmountOwed(), s.getRefundStatus()});
        }
        selectSettlementIdAfterRefresh = null;
        Ui.selectRow(table,selected); updating=false; showRefundStep();
    }
}
