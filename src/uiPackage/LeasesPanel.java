package uiPackage;

import model.*;
import service.RentalData;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class LeasesPanel extends BasePanel {
    private JTextField search, start, end, rent, deposit, advance, dailyFee;
    private JComboBox<UiChoice> tenant, unit;
    private JComboBox<String> filter;
    private DefaultTableModel model;
    private JTable table;
    private boolean updating;

    private JPanel header, content;
    private JPanel list;
    private JPanel tools;
    private JButton renew;
    private JButton settle;
    private JPanel form;
    private JButton create;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public LeasesPanel() {
        initialize();
    }

    LeasesPanel(AppContext context) {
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
        JLabel label1 = new JLabel("Lease agreements");
        label1.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label1.setForeground(Theme.TEXT);
        header.add(label1, BorderLayout.NORTH);
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        search = new JTextField(16);
        search.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        search.setForeground(Theme.TEXT);
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        search.setToolTipText("Search tenant or unit");
        start = new JTextField(16);
        start.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        start.setForeground(Theme.TEXT);
        start.setBackground(Color.WHITE);
        start.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        end = new JTextField(16);
        end.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        end.setForeground(Theme.TEXT);
        end.setBackground(Color.WHITE);
        end.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        rent = new JTextField(16);
        rent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rent.setForeground(Theme.TEXT);
        rent.setBackground(Color.WHITE);
        rent.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        deposit = new JTextField(16);
        deposit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        deposit.setForeground(Theme.TEXT);
        deposit.setBackground(Color.WHITE);
        deposit.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        advance = new JTextField(16);
        advance.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        advance.setForeground(Theme.TEXT);
        advance.setBackground(Color.WHITE);
        advance.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        dailyFee = new JTextField(16);
        dailyFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dailyFee.setForeground(Theme.TEXT);
        dailyFee.setBackground(Color.WHITE);
        dailyFee.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        tenant = new JComboBox<>();
        tenant.setModel(new DefaultComboBoxModel<>(new UiChoice[]{}));
        tenant.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tenant.setBackground(Color.WHITE);
        tenant.setForeground(Theme.TEXT);
        tenant.setPreferredSize(new Dimension(165, 35));
        unit = new JComboBox<>();
        unit.setModel(new DefaultComboBoxModel<>(new UiChoice[]{}));
        unit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        unit.setBackground(Color.WHITE);
        unit.setForeground(Theme.TEXT);
        unit.setPreferredSize(new Dimension(165, 35));
        filter = new JComboBox<>();
        filter.setModel(new DefaultComboBoxModel<>(new String[]{"Active","Ended","Expiring soon","All leases"}));
        filter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filter.setBackground(Color.WHITE);
        filter.setForeground(Theme.TEXT);
        filter.setPreferredSize(new Dimension(165, 35));
        model = new DefaultTableModel(new Object[]{"ID","Tenant","Unit","Start","End","Monthly rent","Status"}, 0) {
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
        list = new JPanel();
        list.setLayout(new BorderLayout(0,16));
        list.setBackground(Color.WHITE);
        list.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        tools = new JPanel();
        tools.setLayout(new BorderLayout(10,0));
        tools.setOpaque(false);
        search.setToolTipText("Search tenant or unit");
        tools.add(search);
        tools.add(filter,BorderLayout.EAST);
        list.add(tools,BorderLayout.NORTH);
        table.removeColumn(table.getColumnModel().getColumn(0));
        JScrollPane scrollPane2 = new JScrollPane();
        scrollPane2.setViewportView(table);
        scrollPane2.setColumnHeaderView(table.getTableHeader());
        scrollPane2.setBorder(BorderFactory.createEmptyBorder());
        scrollPane2.getViewport().setBackground(Color.WHITE);
        scrollPane2.getVerticalScrollBar().setUnitIncrement(20);
        list.add(scrollPane2);
        renew = new JButton("Renew / extend");
        renew.setFont(new Font("Segoe UI", Font.BOLD, 13));
        renew.setBackground(Color.WHITE);
        renew.setForeground(Theme.TEXT);
        renew.setOpaque(true);
        renew.setFocusPainted(false);
        renew.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        renew.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        settle = new JButton("Move-out / cancel");
        settle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        settle.setBackground(Color.WHITE);
        settle.setForeground(Theme.TEXT);
        settle.setOpaque(true);
        settle.setFocusPainted(false);
        settle.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        settle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel panel3 = new JPanel();
        panel3.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel3.setOpaque(false);
        panel3.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel3.add(renew);
        panel3.add(settle);
        list.add(panel3,BorderLayout.SOUTH);
        content.add(list);
        form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label4 = new JLabel("Create a lease");
        label4.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label4.setForeground(Theme.TEXT);
        label4.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(label4);
        form.add(Box.createVerticalStrut(18));
        JPanel panel5 = new JPanel();
        panel5.setLayout(new BorderLayout(0, 7));
        panel5.setOpaque(false);
        JLabel label6 = new JLabel("Tenant *");
        label6.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label6.setForeground(Theme.MUTED);
        label6.setLabelFor(tenant);
        panel5.add(label6, BorderLayout.NORTH);
        panel5.add(tenant, BorderLayout.CENTER);
        panel5.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel5.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel5);
        form.add(Box.createVerticalStrut(12));
        JPanel panel7 = new JPanel();
        panel7.setLayout(new BorderLayout(0, 7));
        panel7.setOpaque(false);
        JLabel label8 = new JLabel("Vacant unit *");
        label8.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label8.setForeground(Theme.MUTED);
        label8.setLabelFor(unit);
        panel7.add(label8, BorderLayout.NORTH);
        panel7.add(unit, BorderLayout.CENTER);
        panel7.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel7.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel7);
        form.add(Box.createVerticalStrut(12));
        JPanel panel9 = new JPanel();
        panel9.setLayout(new BorderLayout(0, 7));
        panel9.setOpaque(false);
        JLabel label10 = new JLabel("Start date · YYYY-MM-DD *");
        label10.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label10.setForeground(Theme.MUTED);
        label10.setLabelFor(start);
        panel9.add(label10, BorderLayout.NORTH);
        panel9.add(start, BorderLayout.CENTER);
        panel9.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel9.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel9);
        form.add(Box.createVerticalStrut(12));
        JPanel panel11 = new JPanel();
        panel11.setLayout(new BorderLayout(0, 7));
        panel11.setOpaque(false);
        JLabel label12 = new JLabel("End date · YYYY-MM-DD *");
        label12.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label12.setForeground(Theme.MUTED);
        label12.setLabelFor(end);
        panel11.add(label12, BorderLayout.NORTH);
        panel11.add(end, BorderLayout.CENTER);
        panel11.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel11.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel11);
        form.add(Box.createVerticalStrut(12));
        JPanel panel13 = new JPanel();
        panel13.setLayout(new BorderLayout(0, 7));
        panel13.setOpaque(false);
        JLabel label14 = new JLabel("Monthly rent (PHP) *");
        label14.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label14.setForeground(Theme.MUTED);
        label14.setLabelFor(rent);
        panel13.add(label14, BorderLayout.NORTH);
        panel13.add(rent, BorderLayout.CENTER);
        panel13.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel13.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel13);
        form.add(Box.createVerticalStrut(12));
        JPanel panel15 = new JPanel();
        panel15.setLayout(new BorderLayout(0, 7));
        panel15.setOpaque(false);
        JLabel label16 = new JLabel("Agreed security deposit (PHP)");
        label16.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label16.setForeground(Theme.MUTED);
        label16.setLabelFor(deposit);
        panel15.add(label16, BorderLayout.NORTH);
        panel15.add(deposit, BorderLayout.CENTER);
        panel15.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel15.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel15);
        form.add(Box.createVerticalStrut(12));
        JPanel panel17 = new JPanel();
        panel17.setLayout(new BorderLayout(0, 7));
        panel17.setOpaque(false);
        JLabel label18 = new JLabel("Agreed advance rent (PHP)");
        label18.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label18.setForeground(Theme.MUTED);
        label18.setLabelFor(advance);
        panel17.add(label18, BorderLayout.NORTH);
        panel17.add(advance, BorderLayout.CENTER);
        panel17.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel17.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel17);
        form.add(Box.createVerticalStrut(12));
        JPanel panel19 = new JPanel();
        panel19.setLayout(new BorderLayout(0, 7));
        panel19.setOpaque(false);
        JLabel label20 = new JLabel("Late fee per overdue day (PHP)");
        label20.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label20.setForeground(Theme.MUTED);
        label20.setLabelFor(dailyFee);
        panel19.add(label20, BorderLayout.NORTH);
        panel19.add(dailyFee, BorderLayout.CENTER);
        panel19.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel19.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel19);
        form.add(Box.createVerticalStrut(12));
        create = new JButton("Create lease");
        create.setFont(new Font("Segoe UI", Font.BOLD, 13));
        create.setBackground(Theme.ACCENT);
        create.setForeground(Color.WHITE);
        create.setOpaque(true);
        create.setFocusPainted(false);
        create.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        create.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel panel21 = new JPanel();
        panel21.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel21.setOpaque(false);
        panel21.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel21.add(create);
        form.add(panel21);
        rent.setToolTipText("Each started rental period is charged in full");
        deposit.setToolTipText("Agreed amount; record money received under Payments");
        advance.setToolTipText("Agreed amount; record money received under Payments");
        JPanel panel22 = new JPanel();
        panel22.setLayout(new BorderLayout());
        panel22.setBackground(Color.WHITE);
        panel22.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        panel22.setPreferredSize(new Dimension(320, 0));
        JPanel panel23 = new JPanel();
        panel23.setLayout(new BorderLayout());
        panel23.setOpaque(false);
        panel23.add(form, BorderLayout.NORTH);
        JScrollPane scrollPane24 = new JScrollPane();
        scrollPane24.setViewportView(panel23);
        scrollPane24.setBorder(BorderFactory.createEmptyBorder());
        scrollPane24.getViewport().setBackground(Color.WHITE);
        scrollPane24.getVerticalScrollBar().setUnitIncrement(20);
        panel22.add(scrollPane24, BorderLayout.CENTER);
        content.add(panel22,BorderLayout.EAST);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(table);
        start.setText(today().toString()); end.setText(today().plusYears(1).minusDays(1).toString());
        deposit.setText("0.00"); advance.setText("0.00"); dailyFee.setText("0.00");
        unit.addActionListener(e -> { if (!updating && unit.getSelectedItem()!=null) rent.setText(data.unit(Ui.choice(unit)).getMonthlyRate().toPlainString()); });
        create.addActionListener(e -> action(() -> {
            long tenantId=Ui.choice(tenant),unitId=Ui.choice(unit);
            LocalDate from=Ui.date(start),to=Ui.date(end);
            BigDecimal r=Ui.amount(rent,"Rent"),d=Ui.amount(deposit,"Deposit"),a=Ui.amount(advance,"Advance"),f=Ui.amount(dailyFee,"Daily fee");
            context.mutate(() -> context.service().createLease(tenantId,unitId,from,to,r,d,a,f),id -> {
                int next=JOptionPane.showOptionDialog(this,
                        "Lease saved. Record any money received.",
                        "Next step: record payment",JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE,
                        null,new String[]{"Record payment","Stay on leases"},"Record payment");
                if (next==0) context.showPayments(id);
            });
        }));
        renew.addActionListener(e -> action(() -> {
            Lease l=data.lease(Ui.selectedId(table));
            if (!l.isActive()) throw new IllegalArgumentException("Select an active lease.");
            JTextField newEnd=Ui.field(); newEnd.setText(l.getEndDate().plusYears(1).toString());
            JPanel prompt=Ui.form("Extend lease #"+l.getId()); Ui.input(prompt,"New end date · YYYY-MM-DD",newEnd);
            prompt.add(Ui.label("The existing rent and daily fee continue.",12,Theme.MUTED));
            if (JOptionPane.showConfirmDialog(this,prompt,"Renew lease",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
                LocalDate date=Ui.date(newEnd);
                context.mutate(() -> { context.service().extendLease(l.getId(),date); return null; },() -> {});
            }
        }));
        settle.addActionListener(e -> action(() -> {
            long id=Ui.selectedId(table);
            if (!data.lease(id).isActive()) throw new IllegalArgumentException("Select an active lease.");
            go("Settlements");
            if (context instanceof App) ((App)context).selectSettlement(id);
        }));
        Ui.onChange(search,this::render); filter.addActionListener(e -> render());
    }

    @Override void refresh(RentalData data) {
        this.data=data; updating=true;
        Ui.choices(tenant,data.getTenants().stream().filter(t -> !t.isArchived()).map(t -> new UiChoice(t.getId(),t.getFullName())).toList());
        Ui.choices(unit,data.getUnits().stream().filter(u -> "Vacant".equals(u.getStatus()))
                .map(u -> new UiChoice(u.getId(),u.getNumber()+" · "+Ui.money(u.getMonthlyRate()))).toList());
        updating=false;
        if (unit.getSelectedItem()!=null) rent.setText(data.unit(Ui.choice(unit)).getMonthlyRate().toPlainString());
        render();
    }
    void selectTenant(long id) { Ui.select(tenant,id); }
    private void render() {
        model.setRowCount(0); String query=search.getText().trim().toLowerCase(Locale.ROOT),status=(String)filter.getSelectedItem();
        for (Lease l:data.getLeases()) {
            if (!(l.getTenant().getFullName()+" "+l.getUnit().getNumber()).toLowerCase(Locale.ROOT).contains(query)) continue;
            if (("Active".equals(status) && !l.isActive()) || ("Ended".equals(status) && l.isActive())) continue;
            if ("Expiring soon".equals(status) && (!l.isActive() || l.getEndDate().isBefore(today()) || l.getEndDate().isAfter(today().plusDays(30)))) continue;
            model.addRow(new Object[]{l.getId(),l.getTenant().getFullName(),l.getUnit().getNumber(),l.getStartDate(),l.getEndDate(),l.getMonthlyRent(),l.getStatus()});
        }
    }
}
