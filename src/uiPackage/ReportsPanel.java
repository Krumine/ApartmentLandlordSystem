package uiPackage;

import report.*;
import service.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class ReportsPanel extends BasePanel {
    private final Map<String,Reportable> reports=new LinkedHashMap<>();
    private JComboBox<String> type;
    private JTextField from, to;
    private JLabel total;
    private DefaultTableModel model;
    private JTable table;
    private JButton export;

    private JPanel header, content;
    private JPanel controls;
    private JPanel reportField;
    private JPanel fromField;
    private JPanel toField;
    private JButton generate;
    private JPanel holder;
    private JPanel results;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public ReportsPanel() {
        initialize();
    }

    ReportsPanel(AppContext context) {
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
        JLabel label1 = new JLabel("Reports & insights");
        label1.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label1.setForeground(Theme.TEXT);
        header.add(label1, BorderLayout.NORTH);
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        type = new JComboBox<>();
        type.setModel(new DefaultComboBoxModel<>(new String[]{"Collections","Arrears","Occupancy","Settlements"}));
        type.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        type.setBackground(Color.WHITE);
        type.setForeground(Theme.TEXT);
        type.setPreferredSize(new Dimension(165, 35));
        from = new JTextField(16);
        from.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        from.setForeground(Theme.TEXT);
        from.setBackground(Color.WHITE);
        from.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        to = new JTextField(16);
        to.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        to.setForeground(Theme.TEXT);
        to.setBackground(Color.WHITE);
        to.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        total = new JLabel("");
        total.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        total.setForeground(Theme.MUTED);
        model = new DefaultTableModel(new Object[]{"Date","Details","Amount"}, 0) {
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
        controls = new JPanel();
        controls.setLayout(new GridLayout(1,4,18,0));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        reportField = new JPanel();
        reportField.setLayout(new BoxLayout(reportField, BoxLayout.Y_AXIS));
        reportField.setOpaque(false);
        reportField.setAlignmentX(Component.LEFT_ALIGNMENT);
        fromField = new JPanel();
        fromField.setLayout(new BoxLayout(fromField, BoxLayout.Y_AXIS));
        fromField.setOpaque(false);
        fromField.setAlignmentX(Component.LEFT_ALIGNMENT);
        toField = new JPanel();
        toField.setLayout(new BoxLayout(toField, BoxLayout.Y_AXIS));
        toField.setOpaque(false);
        toField.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel panel2 = new JPanel();
        panel2.setLayout(new BorderLayout(0, 7));
        panel2.setOpaque(false);
        JLabel label3 = new JLabel("Report type");
        label3.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label3.setForeground(Theme.MUTED);
        label3.setLabelFor(type);
        panel2.add(label3, BorderLayout.NORTH);
        panel2.add(type, BorderLayout.CENTER);
        panel2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        reportField.add(panel2);
        reportField.add(Box.createVerticalStrut(12));
        JPanel panel4 = new JPanel();
        panel4.setLayout(new BorderLayout(0, 7));
        panel4.setOpaque(false);
        JLabel label5 = new JLabel("From — YYYY-MM-DD");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label5.setForeground(Theme.MUTED);
        label5.setLabelFor(from);
        panel4.add(label5, BorderLayout.NORTH);
        panel4.add(from, BorderLayout.CENTER);
        panel4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel4.setAlignmentX(Component.LEFT_ALIGNMENT);
        fromField.add(panel4);
        fromField.add(Box.createVerticalStrut(12));
        JPanel panel6 = new JPanel();
        panel6.setLayout(new BorderLayout(0, 7));
        panel6.setOpaque(false);
        JLabel label7 = new JLabel("To — YYYY-MM-DD");
        label7.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label7.setForeground(Theme.MUTED);
        label7.setLabelFor(to);
        panel6.add(label7, BorderLayout.NORTH);
        panel6.add(to, BorderLayout.CENTER);
        panel6.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel6.setAlignmentX(Component.LEFT_ALIGNMENT);
        toField.add(panel6);
        toField.add(Box.createVerticalStrut(12));
        controls.add(reportField);
        controls.add(fromField);
        controls.add(toField);
        generate = new JButton("Generate report");
        generate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        generate.setBackground(Theme.ACCENT);
        generate.setForeground(Color.WHITE);
        generate.setOpaque(true);
        generate.setFocusPainted(false);
        generate.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        generate.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        export = new JButton("Export / Print");
        export.setFont(new Font("Segoe UI", Font.BOLD, 13));
        export.setBackground(Color.WHITE);
        export.setForeground(Theme.TEXT);
        export.setOpaque(true);
        export.setFocusPainted(false);
        export.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        export.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        holder = new JPanel();
        holder.setLayout(new GridLayout(2, 1, 0, 8));
        holder.setOpaque(false);
        holder.add(generate);
        holder.add(export);
        controls.add(holder);
        header.add(controls,BorderLayout.CENTER);
        results = new JPanel();
        results.setLayout(new BorderLayout(0,16));
        results.setBackground(Color.WHITE);
        results.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JScrollPane scrollPane8 = new JScrollPane();
        scrollPane8.setViewportView(table);
        scrollPane8.setColumnHeaderView(table.getTableHeader());
        scrollPane8.setBorder(BorderFactory.createEmptyBorder());
        scrollPane8.getViewport().setBackground(Color.WHITE);
        scrollPane8.getVerticalScrollBar().setUnitIncrement(20);
        results.add(scrollPane8);
        results.add(total,BorderLayout.SOUTH);
        content.add(results);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(table);
reports.put("Collections",new CollectionReport()); reports.put("Arrears",new ArrearsReport());
        reports.put("Occupancy",new OccupancyReport()); reports.put("Settlements",new SettlementReport());
        from.setText(today().withDayOfMonth(1).toString()); to.setText(today().toString());
        generate.addActionListener(e -> action(this::generate));
        export.addActionListener(e -> action(this::exportReport));
        type.addActionListener(e -> invalidateReport()); Ui.onChange(from,this::invalidateReport); Ui.onChange(to,this::invalidateReport);
    }

    private void invalidateReport() { model.setRowCount(0); total.setText(""); }
    private void generate() {
        LocalDate first=Ui.date(from),last=Ui.date(to);
        if (last.isBefore(first)) throw new IllegalArgumentException("The end date must be on or after the start date.");
        // Interface dispatch: each report supplies its own columns, rows and totals.
        ReportData report=reports.get(type.getSelectedItem()).generateReport(data,first,last);
        model.setDataVector(report.rows().stream().map(java.util.List::toArray).toArray(Object[][]::new),report.columns().toArray());
        total.setText(report.summary());
    }
    private void exportReport() {
        if (model.getRowCount() == 0 && (total.getText() == null || total.getText().isBlank()))
            throw new IllegalArgumentException("Generate a report before exporting.");
        String name = String.valueOf(type.getSelectedItem()).toLowerCase(java.util.Locale.ROOT).replace(' ', '-');
        Documents.show(this, String.valueOf(type.getSelectedItem()) + " report",
                ExportService.report(String.valueOf(type.getSelectedItem()), Ui.date(from), Ui.date(to), model, total.getText()));
    }
    @Override void refresh(RentalData data) { this.data=data; invalidateReport(); }
}
