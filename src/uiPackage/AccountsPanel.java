package uiPackage;

import java.awt.*;
import javax.swing.*;

/** The Manage accounts dialog content, editable without a database session. */
@SuppressWarnings("serial")
public class AccountsPanel extends JPanel {
    private JTextField username;
    private JPasswordField password;
    private JComboBox<String> role;
    private JTextArea existing;

    public AccountsPanel() { initialize(); }

    private void initialize() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BACKGROUND);
        JLabel label1 = new JLabel("Add account");
        label1.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label1.setForeground(Theme.TEXT);
        label1.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(label1);
        add(Box.createVerticalStrut(18));
        username = new JTextField(16);
        username.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        username.setForeground(Theme.TEXT);
        username.setBackground(Color.WHITE);
        username.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        password = new JPasswordField();
        password.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        password.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9,10,9,10)));
        role = new JComboBox<>();
        role.setModel(new DefaultComboBoxModel<>(new String[]{"Staff","Admin"}));
        role.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        role.setBackground(Color.WHITE);
        role.setForeground(Theme.TEXT);
        role.setPreferredSize(new Dimension(165, 35));
        JPanel panel2 = new JPanel();
        panel2.setLayout(new BorderLayout(0, 7));
        panel2.setOpaque(false);
        JLabel label3 = new JLabel("Username");
        label3.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label3.setForeground(Theme.MUTED);
        label3.setLabelFor(username);
        panel2.add(label3, BorderLayout.NORTH);
        panel2.add(username, BorderLayout.CENTER);
        panel2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(panel2);
        this.add(Box.createVerticalStrut(12));
        JPanel panel4 = new JPanel();
        panel4.setLayout(new BorderLayout(0, 7));
        panel4.setOpaque(false);
        JLabel label5 = new JLabel("Password (8 to 128 characters)");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label5.setForeground(Theme.MUTED);
        label5.setLabelFor(password);
        panel4.add(label5, BorderLayout.NORTH);
        panel4.add(password, BorderLayout.CENTER);
        panel4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel4.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(panel4);
        this.add(Box.createVerticalStrut(12));
        JPanel panel6 = new JPanel();
        panel6.setLayout(new BorderLayout(0, 7));
        panel6.setOpaque(false);
        JLabel label7 = new JLabel("Role");
        label7.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label7.setForeground(Theme.MUTED);
        label7.setLabelFor(role);
        panel6.add(label7, BorderLayout.NORTH);
        panel6.add(role, BorderLayout.CENTER);
        panel6.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel6.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(panel6);
        this.add(Box.createVerticalStrut(12));
        existing = new JTextArea("Existing accounts", 0, 28);
        existing.setEditable(false);
        existing.setLineWrap(true);
        existing.setWrapStyleWord(true);
        existing.setOpaque(false);
        existing.setForeground(Theme.MUTED);
        existing.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        existing.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(existing);
    }

    String getUsername() { return username.getText(); }
    char[] getPassword() { return password.getPassword(); }
    String getRole() { return (String) role.getSelectedItem(); }
    void clearPassword() { password.setText(""); }
    void setAccounts(String accounts) {
        existing.setText("Existing accounts: " + accounts);
        existing.setSize(existing.getPreferredSize());
    }
}
