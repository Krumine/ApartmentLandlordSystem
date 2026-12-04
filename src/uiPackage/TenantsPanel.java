package uiPackage;

import model.Tenant;
import model.Permission;
import service.RentalData;
import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class TenantsPanel extends BasePanel {
    private long editingId;
    private boolean updating;
    private JTextField search, name, contact, identification, emergency, emergencyNumber;
    private JComboBox<String> filter;
    private JLabel editorTitle;
    private JLabel recordNote;
    private JButton save, clear;
    private JButton delete, archive;
    private JButton createLease;
    private DefaultTableModel model;
    private JTable table;

    private JPanel header, content;
    private JPanel list;
    private JPanel tools;
    private JPanel form;

    /** Opens in WindowBuilder without connecting to MySQL. */
    public TenantsPanel() {
        initialize();
    }

    TenantsPanel(AppContext context) {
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
        JLabel label1 = new JLabel("Tenant directory");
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
        search.setToolTipText("Search tenants");
        name = new JTextField(16);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        name.setForeground(Theme.TEXT);
        name.setBackground(Color.WHITE);
        name.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        contact = new JTextField(16);
        contact.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contact.setForeground(Theme.TEXT);
        contact.setBackground(Color.WHITE);
        contact.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        identification = new JTextField(16);
        identification.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        identification.setForeground(Theme.TEXT);
        identification.setBackground(Color.WHITE);
        identification.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        emergency = new JTextField(16);
        emergency.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emergency.setForeground(Theme.TEXT);
        emergency.setBackground(Color.WHITE);
        emergency.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        emergencyNumber = new JTextField(16);
        emergencyNumber.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emergencyNumber.setForeground(Theme.TEXT);
        emergencyNumber.setBackground(Color.WHITE);
        emergencyNumber.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        filter = new JComboBox<>();
        filter.setModel(new DefaultComboBoxModel<>(new String[]{"Current directory","Archived","All tenants"}));
        filter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filter.setBackground(Color.WHITE);
        filter.setForeground(Theme.TEXT);
        filter.setPreferredSize(new Dimension(165, 35));
        editorTitle = new JLabel("Add tenant");
        editorTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        editorTitle.setForeground(Theme.TEXT);
        recordNote = new JLabel("");
        recordNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        recordNote.setForeground(Theme.MUTED);
        save = new JButton("Add tenant");
        save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        save.setBackground(Theme.ACCENT);
        save.setForeground(Color.WHITE);
        save.setOpaque(true);
        save.setFocusPainted(false);
        save.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clear = new JButton("New tenant");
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
        archive = new JButton("Archive tenant");
        archive.setFont(new Font("Segoe UI", Font.BOLD, 13));
        archive.setBackground(Color.WHITE);
        archive.setForeground(Theme.TEXT);
        archive.setOpaque(true);
        archive.setFocusPainted(false);
        archive.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        archive.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createLease = new JButton("Create lease for tenant");
        createLease.setFont(new Font("Segoe UI", Font.BOLD, 13));
        createLease.setBackground(Color.WHITE);
        createLease.setForeground(Theme.TEXT);
        createLease.setOpaque(true);
        createLease.setFocusPainted(false);
        createLease.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        createLease.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        model = new DefaultTableModel(new Object[]{"ID","Tenant","Contact number","ID number","Emergency contact","Emergency number","Directory status"}, 0) {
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
        search.setToolTipText("Search tenant name or contact number");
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
        content.add(list);
        form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        editorTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(editorTitle);
        form.add(Box.createVerticalStrut(18));
        JPanel panel3 = new JPanel();
        panel3.setLayout(new BorderLayout(0, 7));
        panel3.setOpaque(false);
        JLabel label4 = new JLabel("Full name *");
        label4.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label4.setForeground(Theme.MUTED);
        label4.setLabelFor(name);
        panel3.add(label4, BorderLayout.NORTH);
        panel3.add(name, BorderLayout.CENTER);
        panel3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel3.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel3);
        form.add(Box.createVerticalStrut(12));
        JPanel panel5 = new JPanel();
        panel5.setLayout(new BorderLayout(0, 7));
        panel5.setOpaque(false);
        JLabel label6 = new JLabel("Contact number *");
        label6.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label6.setForeground(Theme.MUTED);
        label6.setLabelFor(contact);
        panel5.add(label6, BorderLayout.NORTH);
        panel5.add(contact, BorderLayout.CENTER);
        panel5.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel5.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel5);
        form.add(Box.createVerticalStrut(12));
        JPanel panel7 = new JPanel();
        panel7.setLayout(new BorderLayout(0, 7));
        panel7.setOpaque(false);
        JLabel label8 = new JLabel("Identification number");
        label8.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label8.setForeground(Theme.MUTED);
        label8.setLabelFor(identification);
        panel7.add(label8, BorderLayout.NORTH);
        panel7.add(identification, BorderLayout.CENTER);
        panel7.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel7.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel7);
        form.add(Box.createVerticalStrut(12));
        JPanel panel9 = new JPanel();
        panel9.setLayout(new BorderLayout(0, 7));
        panel9.setOpaque(false);
        JLabel label10 = new JLabel("Emergency contact");
        label10.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label10.setForeground(Theme.MUTED);
        label10.setLabelFor(emergency);
        panel9.add(label10, BorderLayout.NORTH);
        panel9.add(emergency, BorderLayout.CENTER);
        panel9.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel9.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel9);
        form.add(Box.createVerticalStrut(12));
        JPanel panel9b = new JPanel();
        panel9b.setLayout(new BorderLayout(0, 7));
        panel9b.setOpaque(false);
        JLabel label10b = new JLabel("Emergency contact number");
        label10b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label10b.setForeground(Theme.MUTED);
        label10b.setLabelFor(emergencyNumber);
        panel9b.add(label10b, BorderLayout.NORTH);
        panel9b.add(emergencyNumber, BorderLayout.CENTER);
        panel9b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel9b.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(panel9b);
        form.add(Box.createVerticalStrut(12));
        recordNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(recordNote);
        form.add(Box.createVerticalStrut(12));
        delete.setForeground(Theme.DANGER);
        JPanel panel11 = new JPanel();
        panel11.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel11.setOpaque(false);
        panel11.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel11.add(save);
        panel11.add(clear);
        form.add(panel11);
        form.add(Box.createVerticalStrut(10));
        JPanel panel12 = new JPanel();
        panel12.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel12.setOpaque(false);
        panel12.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel12.add(archive);
        panel12.add(delete);
        form.add(panel12);
        form.add(Box.createVerticalStrut(10));
        JPanel panel13 = new JPanel();
        panel13.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        panel13.setOpaque(false);
        panel13.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel13.add(createLease);
        form.add(panel13);
        contact.setToolTipText("7–15 digits, with an optional + prefix");
        emergencyNumber.setToolTipText("7–15 digits, with an optional + prefix");
        JPanel panel14 = new JPanel();
        panel14.setLayout(new BorderLayout());
        panel14.setBackground(Color.WHITE);
        panel14.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        panel14.setPreferredSize(new Dimension(320, 0));
        JPanel panel15 = new JPanel();
        panel15.setLayout(new BorderLayout());
        panel15.setOpaque(false);
        panel15.add(form, BorderLayout.NORTH);
        JScrollPane scrollPane16 = new JScrollPane();
        scrollPane16.setViewportView(panel15);
        scrollPane16.setBorder(BorderFactory.createEmptyBorder());
        scrollPane16.getViewport().setBackground(Color.WHITE);
        scrollPane16.getVerticalScrollBar().setUnitIncrement(20);
        panel14.add(scrollPane16, BorderLayout.CENTER);
        content.add(panel14,BorderLayout.EAST);
    }

    @Override protected void bindEvents() {
        Ui.configureTable(table);
        save.addActionListener(e -> action(() -> {
            Tenant tenant=new Tenant(editingId,name.getText(),contact.getText(),identification.getText(),emergency.getText(),emergencyNumber.getText());
            context.mutate(() -> context.service().saveTenant(tenant),id -> {
                if (tenant.getId()==0) filter.setSelectedItem("Current directory");
                search.setText(""); Ui.selectRow(table,id);
            });
        }));
        clear.addActionListener(e -> clear());
        delete.addActionListener(e -> action(() -> {
            long id=Ui.selectedId(table);
            if (Ui.confirm(this,"Permanently delete this tenant? This record has no lease history."))
                context.mutate(() -> { context.service().deleteTenant(id); return null; },this::clear);
        }));
        archive.addActionListener(e -> action(() -> {
            Tenant tenant=data.tenant(Ui.selectedId(table)); boolean hide=!tenant.isArchived();
            String question=hide ? "Archive this tenant? Their leases, payments and settlements stay on file."
                    : "Restore this tenant to the current directory?";
            if (Ui.confirm(this,question)) context.mutate(() -> {
                context.service().setTenantArchived(tenant.getId(),hide); return null;
            },this::clear);
        }));
        createLease.addActionListener(e -> action(() -> context.createLeaseForTenant(Ui.selectedId(table))));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating) showSelection();
        });
        Ui.onChange(search,this::render); filter.addActionListener(e -> render()); clear();
    }

    private void clear() {
        editingId=0; table.clearSelection(); Ui.clear(name,contact,identification,emergency,emergencyNumber);
        editorTitle.setText("Add tenant"); save.setText("Add tenant");
        delete.setEnabled(false); archive.setEnabled(false); createLease.setEnabled(false);
        recordNote.setText("");
    }
    private void showSelection() {
        if (table.getSelectedRow()<0) { clear(); return; }
        Tenant tenant=data.tenant(Ui.selectedId(table)); editingId=tenant.getId();
        name.setText(tenant.getFullName()); contact.setText(tenant.getContactNumber());
        identification.setText(tenant.getIdentificationNumber()); emergency.setText(tenant.getEmergencyContact()); emergencyNumber.setText(tenant.getEmergencyContactNumber());
        editorTitle.setText("Edit tenant #"+editingId); save.setText("Update tenant");
        boolean history=data.tenantHasHistory(editingId), active=data.tenantHasActiveLease(editingId);
        delete.setEnabled(!history); archive.setText(tenant.isArchived() ? "Restore tenant" : "Archive tenant");
        archive.setEnabled(!active); createLease.setEnabled(!tenant.isArchived()
                && (context==null || context.service().getUser().can(Permission.LEASES)));
        delete.setToolTipText(history ? "Lease history is kept. Use Archive tenant after move-out." : "Permanently delete this unused tenant record.");
        archive.setToolTipText(active ? "Close all active leases before archiving." : "Keep the history and change directory visibility.");
        recordNote.setText(active ? "<html>Close active leases before archiving.<br>Rental history prevents deletion.</html>"
                : history ? "Lease history is kept; archive instead." : "");
    }
    @Override void refresh(RentalData data) { this.data=data; render(); }
    private void render() {
        long selected=editingId; updating=true;
        model.setRowCount(0); String query=search.getText().trim().toLowerCase(Locale.ROOT);
        for (Tenant t:data.getTenants()) {
            if (!(t.getFullName()+" "+t.getContactNumber()).toLowerCase(Locale.ROOT).contains(query)) continue;
            if ("Current directory".equals(filter.getSelectedItem()) && t.isArchived()) continue;
            if ("Archived".equals(filter.getSelectedItem()) && !t.isArchived()) continue;
            model.addRow(new Object[]{t.getId(),t.getFullName(),t.getContactNumber(),t.getIdentificationNumber(),t.getEmergencyContact(),t.getEmergencyContactNumber(),
                    t.isArchived() ? "Archived" : data.tenantHasActiveLease(t.getId()) ? "With active lease" : "No active lease"});
        }
        Ui.selectRow(table,selected); updating=false; showSelection();
    }
}
