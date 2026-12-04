package uiPackage;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

@SuppressWarnings("serial")
final class Ui {
    private Ui() { }
    static String money(BigDecimal value) { return "PHP " + String.format(java.util.Locale.US, "%,.2f", value); }
    static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", size >= 17 ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }
    static JPanel panel(LayoutManager layout) { JPanel p = new JPanel(layout); p.setOpaque(false); return p; }
    static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(Theme.LINE), new EmptyBorder(18, 18, 18, 18)));
        return p;
    }
    static JPanel column() { JPanel p = panel(null); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); return p; }
    static JButton button(String text, boolean primary) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean flat = Boolean.TRUE.equals(getClientProperty("flat"));
                Color base = primary ? Theme.ACCENT : getBackground();
                g.setColor(!isEnabled() ? Theme.LINE : getModel().isPressed() ? base.darker()
                        : getModel().isRollover() ? (primary || flat ? base.brighter() : Theme.PALE) : base);
                g.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 9, 9);
                if ((!primary && !flat) || isFocusOwner()) { g.setColor(isFocusOwner() ? Theme.ACCENT : Theme.LINE); g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,9,9); }
                g.dispose(); super.paintComponent(graphics);
            }
        };
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setForeground(primary ? Color.WHITE : Theme.TEXT);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(11, 16, 11, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    static JTextField field() { return field(""); }
    static JTextField field(String hint) {
        JTextField f = new JTextField(16) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getText().isEmpty() && !hasFocus() && !hint.isEmpty()) {
                    Graphics2D g=(Graphics2D)graphics.create();
                    g.setColor(Theme.MUTED); g.setFont(getFont());
                    g.drawString(hint,getInsets().left,(getHeight()+g.getFontMetrics().getAscent()-g.getFontMetrics().getDescent())/2);
                    g.dispose();
                }
            }
        };
        f.setBorder(new CompoundBorder(new LineBorder(Theme.LINE),new EmptyBorder(9,10,9,10)));
        return f;
    }
    static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow=new JButton(new Icon() {
                    public int getIconWidth() { return 10; }
                    public int getIconHeight() { return 8; }
                    public void paintIcon(Component c,Graphics g,int x,int y) {
                        g.setColor(Theme.MUTED);
                        g.fillPolygon(new int[]{x+1,x+9,x+5},new int[]{y+2,y+2,y+6},3);
                    }
                });
                arrow.setBackground(Color.WHITE); arrow.setForeground(Theme.MUTED);
                arrow.setBorder(new EmptyBorder(0,6,0,6)); arrow.setFocusPainted(false);
                return arrow;
            }
        });
        c.setBorder(new LineBorder(Theme.LINE));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                super.getListCellRendererComponent(list,value,index,selected,focus);
                setBorder(new EmptyBorder(7,9,7,9)); return this;
            }
        });
        c.setBackground(Color.WHITE); c.setPreferredSize(new Dimension(165, 35));
        return c;
    }
    static JPanel form(String title) {
        JPanel form = column();
        form.add(label(title, 18, Theme.TEXT)); form.add(Box.createVerticalStrut(18));
        return form;
    }
    static void input(JPanel form, String text, JComponent control) {
        JPanel row = panel(new BorderLayout(0, 7));
        JLabel label = label(text, 12, Theme.MUTED); label.setLabelFor(control);
        row.add(label, BorderLayout.NORTH); row.add(control, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(row); form.add(Box.createVerticalStrut(12));
    }
    static JPanel actions(JButton... buttons) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        for (JButton b : buttons) p.add(b);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
    static JPanel formCard(JPanel form) {
        JPanel card = card(new BorderLayout());
        card.setPreferredSize(new Dimension(320, 0));
        JPanel holder = panel(new BorderLayout()); holder.add(form, BorderLayout.NORTH);
        card.add(scroll(holder), BorderLayout.CENTER);
        return card;
    }
    static JScrollPane scroll(Component component) {
        JScrollPane s = new JScrollPane(component);
        if (component instanceof JTable) s.setColumnHeaderView(((JTable)component).getTableHeader());
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(Color.WHITE);
        s.getVerticalScrollBar().setUnitIncrement(20);
        s.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { thumbColor=Theme.LINE.darker(); trackColor=Color.WHITE; }
            @Override protected JButton createDecreaseButton(int orientation) { return noArrow(); }
            @Override protected JButton createIncreaseButton(int orientation) { return noArrow(); }
            private JButton noArrow() { JButton b=new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
        return s;
    }
    static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                for (int r=0;r<getRowCount();r++) if (getValueAt(r,column)!=null) return getValueAt(r,column).getClass();
                return Object.class;
            }
        };
    }
    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override public String getToolTipText(java.awt.event.MouseEvent event) {
                int row=rowAtPoint(event.getPoint()),column=columnAtPoint(event.getPoint());
                return row<0 || column<0 ? null : String.valueOf(getValueAt(row,column));
            }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount()==0) {
                    g.setColor(Theme.MUTED); g.setFont(getFont());
                    String text = "No records to show";
                    g.drawString(text, Math.max(20,(getWidth()-g.getFontMetrics().stringWidth(text))/2), 75);
                }
            }
            @Override public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer,row,column);
                if (!isRowSelected(row)) c.setBackground(row%2==0 ? Color.WHITE : Theme.STRIPE);
                c.setForeground(Theme.TEXT);
                Object value = getValueAt(row,column);
                if (value instanceof String) {
                    String text = (String) value;
                    if (java.util.Set.of("Active","Occupied","Paid","Advance-covered","Vacant").contains(text)) c.setForeground(Theme.ACCENT);
                    else if ("Overdue".equals(text)) c.setForeground(Theme.DANGER);
                    else if ("Pending".equals(text) || "Under repair".equals(text)) c.setForeground(new Color(166,111,28));
                }
                if (c instanceof JLabel) ((JLabel)c).setBorder(new EmptyBorder(0,12,0,10));
                return c;
            }
        };
        table.setRowHeight(43); table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0,0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setPreferredSize(new Dimension(0,40));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        table.getTableHeader().setBackground(Theme.BACKGROUND);
        table.getTableHeader().setForeground(Theme.MUTED);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int column) {
                super.getTableCellRendererComponent(t,value,selected,focus,row,column);
                setBackground(Theme.BACKGROUND); setForeground(Theme.MUTED);
                setFont(new Font("Segoe UI",Font.BOLD,12)); setBorder(new EmptyBorder(0,12,0,10));
                return this;
            }
        });
        table.setDefaultRenderer(BigDecimal.class, new DefaultTableCellRenderer() {
            @Override public void setValue(Object value) { setText(value == null ? "" : money((BigDecimal)value)); setHorizontalAlignment(RIGHT); }
        });
        return table;
    }
    static void configureTable(JTable table) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                if (value instanceof BigDecimal) setText(money((BigDecimal) value));
                setHorizontalAlignment(value instanceof Number ? RIGHT : LEFT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
    }

    static long selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row<0) throw new IllegalArgumentException("Select a record first.");
        return ((Number)table.getModel().getValueAt(table.convertRowIndexToModel(row),0)).longValue();
    }
    static void hideId(JTable table) { table.removeColumn(table.getColumnModel().getColumn(0)); }
    static void selectRow(JTable table, long id) {
        for (int row=0; row<table.getModel().getRowCount(); row++) {
            if (((Number)table.getModel().getValueAt(row,0)).longValue()==id) {
                int visible=table.convertRowIndexToView(row);
                if (visible>=0) table.setRowSelectionInterval(visible,visible);
                return;
            }
        }
    }
    static void onChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { action.run(); }
            public void removeUpdate(DocumentEvent e) { action.run(); }
            public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }
    static BigDecimal amount(JTextField field, String name) {
        try { return new BigDecimal(field.getText().trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(name + " must be a number. Use a decimal point and no commas."); }
    }
    static LocalDate date(JTextField field) {
        try { return LocalDate.parse(field.getText().trim()); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Enter dates as YYYY-MM-DD, for example 2026-11-21."); }
    }
    static long choice(JComboBox<UiChoice> combo) {
        UiChoice choice = (UiChoice) combo.getSelectedItem();
        if (choice == null) throw new IllegalArgumentException("Select a record from the list first.");
        return choice.id();
    }
    static void choices(JComboBox<UiChoice> combo, java.util.List<UiChoice> choices) {
        UiChoice old = (UiChoice) combo.getSelectedItem();
        combo.removeAllItems();
        for (UiChoice choice : choices) combo.addItem(choice);
        if (old != null) select(combo,old.id());
    }
    static void select(JComboBox<UiChoice> combo, long id) {
        for (int i=0;i<combo.getItemCount();i++) if (combo.getItemAt(i).id()==id) { combo.setSelectedIndex(i); return; }
    }
    static void clear(JComponent... fields) {
        for (JComponent field : fields) {
            if (field instanceof JTextField) ((JTextField) field).setText("");
            else if (field instanceof JComboBox<?> && ((JComboBox<?>)field).getItemCount()>0) ((JComboBox<?>)field).setSelectedIndex(0);
        }
    }
    static void guard(Component owner, Runnable action) {
        try { action.run(); } catch (IllegalArgumentException | SecurityException ex) { error(owner,ex); }
    }
    static void error(Component owner, Throwable ex) {
        if (!(ex instanceof IllegalArgumentException) && !(ex instanceof SecurityException)) ex.printStackTrace();
        JOptionPane.showMessageDialog(owner, ex.getMessage()==null ? "The operation could not be completed." : ex.getMessage(),"Apartment Landlord System",JOptionPane.ERROR_MESSAGE);
    }
    static boolean confirm(Component owner, String message) {
        return JOptionPane.showConfirmDialog(owner,message,"Confirm action",JOptionPane.OK_CANCEL_OPTION,JOptionPane.QUESTION_MESSAGE)==JOptionPane.OK_OPTION;
    }
    static <T> void async(Component owner, Callable<T> task, Consumer<T> success) {
        JRootPane root = SwingUtilities.getRootPane(owner);
        if (root != null && Boolean.TRUE.equals(root.getClientProperty("busy"))) return;
        if (root != null) {
            root.putClientProperty("busy",true);
            root.getGlassPane().setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            if (root.getGlassPane().getMouseListeners().length==0)
                root.getGlassPane().addMouseListener(new java.awt.event.MouseAdapter() { });
            root.getGlassPane().setVisible(true);
        }
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                if (root != null) { root.putClientProperty("busy",false); root.getGlassPane().setVisible(false); }
                try { T value = get(); if (owner.isDisplayable()) success.accept(value); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                catch (ExecutionException ex) { error(owner,ex.getCause()); }
                catch (RuntimeException ex) { error(owner,ex); }
            }
        }.execute();
    }
}
