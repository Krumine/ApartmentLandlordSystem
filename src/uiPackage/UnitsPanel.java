package uiPackage;

import model.*;
import service.RentalData;
import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class UnitsPanel extends BasePanel {
    private long editingId;
    private boolean updating;
    private JTextField search, number, rate, description;
    private JComboBox<String> filter;
    private JComboBox<String> status;
    private JLabel editorTitle;
    private JLabel recordNote;
    private JButton save, clear, delete;
    private DefaultTableModel model;
    private JTable table;

    private JPanel header, content;
    private JPanel list;
    private JPanel tools;
    private JButton history;
    private JPanel form;
    private JButton next;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public UnitsPanel() {
        initialize();
    }

    UnitsPanel(AppContext context) {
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
        JLabel label1 = new JLabel("Apartment units");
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
        search.setToolTipText("Search units");
        number = new JTextField(16);
        number.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        number.setForeground(Theme.TEXT);
        number.setBackground(Color.WHITE);
        number.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        rate = new JTextField(16);
        rate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rate.setForeground(Theme.TEXT);
        rate.setBackground(Color.WHITE);
        rate.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        description = new JTextField(16);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(Theme.TEXT);
        description.setBackground(Color.WHITE);
        description.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        filter = new JComboBox<>();
        filter.setModel(new DefaultComboBoxModel<>(new String[]{"All statuses","Vacant","Occupied","Under repair"}));
        filter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filter.setBackground(Color.WHITE);
        filter.setForeground(Theme.TEXT);
        filter.setPreferredSize(new Dimension(165, 35));
        status = new JComboBox<>();
        status.setModel(new DefaultComboBoxModel<>(new String[]{"Vacant","Under repair"}));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        status.setBackground(Color.WHITE);
        status.setForeground(Theme.TEXT);
        status.setPreferredSize(new Dimension(165, 35));
        editorTitle = new JLabel("Add unit");
        editorTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        editorTitle.setForeground(Theme.TEXT);
        recordNote = new JLabel("");
        recordNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        recordNote.setForeground(Theme.MUTED);
        save = new JButton("Add unit");
        save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        save.setBackground(Theme.ACCENT);
        save.setForeground(Color.WHITE);
        save.setOpaque(true);
        save.setFocusPainted(false);
        save.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clear = new JButton("New unit");
        clear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clear.setBackground(Color.WHITE);
        clear.setForeground(Theme.TEXT);
        clear.setOpaque(true);
        clear.setFocusPainted(false);
        clear.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        clear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        delete = new JButton("Delete");
        delete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        delete.setBackground(Color.WHITE);
        delete.setForeground(Theme.TEXT);
        delete.setOpaque(true);
        delete.setFocusPainted(false);
        delete.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        delete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        model = new DefaultTableModel(new Object[]{"ID","Unit","Description","Monthly rate","Status"}, 0) {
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
        search.setToolTipText("Search unit number or description");
        tools.add(search,BorderLayout.CENTER);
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
        history = new JButton("View rental history");
        history.setFont(new Font("Segoe UI", Font.BOLD, 13));
        history.setBackground(Color.WHITE);
        history.setForeground(Theme.TEXT);
        history.setOpaque(true);
        history.setFocusPainted(false);
        history.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        history.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel panel3 = new JPanel();
        panel3.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel3.setOpaque(false);
        panel3.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel3.add(history);
        list.add(panel3,BorderLayout.SOUTH);
        content.add(list);
        form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        editorTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(editorTitle);
        form.add(Box.createVerticalStrut(18));
        JPanel panel4 = new JPanel();
        panel4.setLayout(new BorderLayout(0, 7));
        panel4.setOpaque(false);
        JLabel label5 = new JLabel("Unit number *");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label5.setForeground(Theme.MUTED);
        label5.setLabelFor(number);
        panel4.add(label5, BorderLayout.NORTH);
        panel4.add(number, BorderLayout.CENTER);
        panel4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel4.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel4);
        form.add(Box.createVerticalStrut(12));
        JPanel panel6 = new JPanel();
        panel6.setLayout(new BorderLayout(0, 7));
        panel6.setOpaque(false);
        JLabel label7 = new JLabel("Description");
        label7.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label7.setForeground(Theme.MUTED);
        label7.setLabelFor(description);
        panel6.add(label7, BorderLayout.NORTH);
        panel6.add(description, BorderLayout.CENTER);
        panel6.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel6.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel6);
        form.add(Box.createVerticalStrut(12));
        JPanel panel8 = new JPanel();
        panel8.setLayout(new BorderLayout(0, 7));
        panel8.setOpaque(false);
        JLabel label9 = new JLabel("Monthly rate (PHP) *");
        label9.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label9.setForeground(Theme.MUTED);
        label9.setLabelFor(rate);
        panel8.add(label9, BorderLayout.NORTH);
        panel8.add(rate, BorderLayout.CENTER);
        panel8.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel8.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel8);
        form.add(Box.createVerticalStrut(12));
        JPanel panel10 = new JPanel();
        panel10.setLayout(new BorderLayout(0, 7));
        panel10.setOpaque(false);
        JLabel label11 = new JLabel("Availability");
        label11.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label11.setForeground(Theme.MUTED);
        label11.setLabelFor(status);
        panel10.add(label11, BorderLayout.NORTH);
        panel10.add(status, BorderLayout.CENTER);
        panel10.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel10.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel10);
        form.add(Box.createVerticalStrut(12));
        delete.setForeground(Theme.DANGER);
        JPanel panel12 = new JPanel();
        panel12.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel12.setOpaque(false);
        panel12.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel12.add(save);
        panel12.add(clear);
        form.add(panel12);
        form.add(Box.createVerticalStrut(12));
        JPanel panel13 = new JPanel();
        panel13.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel13.setOpaque(false);
        panel13.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel13.add(delete);
        form.add(panel13);
        recordNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(12));
        form.add(recordNote);
        next = new JButton("Next: add tenant");
        next.setFont(new Font("Segoe UI", Font.BOLD, 13));
        next.setBackground(Color.WHITE);
        next.setForeground(Theme.TEXT);
        next.setOpaque(true);
        next.setFocusPainted(false);
        next.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        next.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(Box.createVerticalStrut(12));
        JPanel panel14 = new JPanel();
        panel14.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel14.setOpaque(false);
        panel14.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel14.add(next);
        form.add(panel14);
        JPanel panel15 = new JPanel();
        panel15.setLayout(new BorderLayout());
        panel15.setBackground(Color.WHITE);
        panel15.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        panel15.setPreferredSize(new Dimension(320, 0));
        JPanel panel16 = new JPanel();
        panel16.setLayout(new BorderLayout());
        panel16.setOpaque(false);
        panel16.add(form, BorderLayout.NORTH);
        JScrollPane scrollPane17 = new JScrollPane();
        scrollPane17.setViewportView(panel16);
        scrollPane17.setBorder(BorderFactory.createEmptyBorder());
        scrollPane17.getViewport().setBackground(Color.WHITE);
        scrollPane17.getVerticalScrollBar().setUnitIncrement(20);
        panel15.add(scrollPane17, BorderLayout.CENTER);
        content.add(panel15,BorderLayout.EAST);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(table);
        history.addActionListener(e -> action(this::history));
        next.addActionListener(e -> go("Tenants"));
        save.addActionListener(e -> action(() -> {
            Unit unit=new Unit(editingId,number.getText(),description.getText(),Ui.amount(rate,"Monthly rate"),(String)status.getSelectedItem());
            context.mutate(() -> context.service().saveUnit(unit),id -> {
                filter.setSelectedItem("All statuses"); search.setText(""); Ui.selectRow(table,id);
            });
        }));
        clear.addActionListener(e -> clear());
        delete.addActionListener(e -> action(() -> {
            long id=Ui.selectedId(table);
            if (Ui.confirm(this,"Delete this unit? Units with lease history cannot be deleted."))
                context.mutate(() -> { context.service().deleteUnit(id); return null; },this::clear);
        }));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) showSelection();
        });
        Ui.onChange(search,this::render); filter.addActionListener(e -> render()); clear();
    }

    private void clear() {
        editingId=0; table.clearSelection(); Ui.clear(number,description,rate);
        status.setModel(new DefaultComboBoxModel<>(new String[]{"Vacant","Under repair"})); status.setEnabled(true);
        editorTitle.setText("Add unit"); save.setText("Add unit"); delete.setEnabled(false);
        recordNote.setText("");
    }
    private void showSelection() {
        if (table.getSelectedRow()<0) { clear(); return; }
        Unit unit=data.unit(Ui.selectedId(table)); editingId=unit.getId();
        number.setText(unit.getNumber()); description.setText(unit.getDescription()); rate.setText(unit.getMonthlyRate().toPlainString());
        boolean occupied="Occupied".equals(unit.getStatus());
        status.setModel(new DefaultComboBoxModel<>(occupied ? new String[]{"Occupied"} : new String[]{"Vacant","Under repair"}));
        status.setSelectedItem(unit.getStatus()); status.setEnabled(!occupied);
        editorTitle.setText("Edit unit #"+editingId); save.setText("Update unit");
        boolean history=data.getLeases().stream().anyMatch(l -> l.getUnit().getId()==editingId);
        delete.setEnabled(!history); delete.setToolTipText(history ? "This unit has lease history and stays on file." : "Delete an unused unit.");
        recordNote.setText(occupied ? "Close the lease to release this unit."
                : history ? "Rental history prevents deletion." : "");
    }
    @Override void refresh(RentalData data) { this.data=data; render(); }
    private void render() {
        long selected=editingId; updating=true;
        model.setRowCount(0); String query=search.getText().trim().toLowerCase(Locale.ROOT);
        for (Unit u:data.getUnits()) {
            if (!(u.getNumber()+" "+u.getDescription()).toLowerCase(Locale.ROOT).contains(query)) continue;
            if (!"All statuses".equals(filter.getSelectedItem()) && !u.getStatus().equals(filter.getSelectedItem())) continue;
            model.addRow(new Object[]{u.getId(),u.getNumber(),u.getDescription(),u.getMonthlyRate(),u.getStatus()});
        }
        Ui.selectRow(table,selected); updating=false; showSelection();
    }
    private void history() {
        long id=Ui.selectedId(table);
        DefaultTableModel rows=Ui.model("Tenant","Lease start","Contract end","Move-out","Status");
        for (Lease l:data.getLeases()) if (l.getUnit().getId()==id) {
            DepositSettlement s=data.settlement(l.getId());
            rows.addRow(new Object[]{l.getTenant().getFullName(),l.getStartDate(),l.getEndDate(),
                    s==null ? "" : s.getMoveOutDate(),l.getStatus()});
        }
        JScrollPane pane=Ui.scroll(Ui.table(rows)); pane.setPreferredSize(new Dimension(750,300));
        JOptionPane.showMessageDialog(this,pane,"Rental history · Unit "+data.unit(id).getNumber(),JOptionPane.PLAIN_MESSAGE);
    }
}
