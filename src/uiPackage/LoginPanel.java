package uiPackage;

import java.awt.*;
import javax.swing.*;

/** Edit the layout in Design; authentication is handled by LoginFrame. */
@SuppressWarnings("serial")
public class LoginPanel extends JPanel {
    private JTextField username;
    private JPasswordField password, confirmation;
    private JButton submit, switchMode;
    private JLabel eyebrow, title, subtitle;
    private JPanel confirmationRow, logoHolder, logoCard, right, form, fields, buttons;

    public LoginPanel() { initialize(); }

    LoginPanel(Runnable onSubmit, Runnable onSwitchMode) {
        this();
        bindEvents(onSubmit, onSwitchMode);
    }

    void bindEvents(Runnable onSubmit, Runnable onSwitchMode) {
        submit.addActionListener(event -> onSubmit.run());
        switchMode.addActionListener(event -> onSwitchMode.run());
    }

    private void initialize() {
        setLayout(new GridLayout(1, 2));
        setPreferredSize(new Dimension(1080, 680));
        ImagePanel artwork = new ImagePanel();
        artwork.setLayout(new BorderLayout(0, 20));
        artwork.setImageIcon(new ImageIcon(LoginPanel.class.getResource("/uiPackage/images/background.jpg")));
        artwork.setFadeColor(Theme.BACKGROUND);
        artwork.setBorder(BorderFactory.createEmptyBorder(36, 34, 30, 34));
        add(artwork);
        logoHolder = new JPanel();
        logoHolder.setLayout(new GridBagLayout());
        logoHolder.setOpaque(false);
        logoCard = new JPanel();
        logoCard.setLayout(new BorderLayout());
        logoCard.setBackground(Color.WHITE);
        logoCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        logoCard.setBackground(new Color(255, 252, 246, 238));
        logoCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(24,24,24,24)));
        logoCard.setPreferredSize(new Dimension(390, 300));
        ScaledImageLabel logoLabel = new ScaledImageLabel();
        logoLabel.setIcon(new ImageIcon(LoginPanel.class.getResource("/uiPackage/images/logo.png")));
        logoCard.add(logoLabel, BorderLayout.CENTER);
        logoHolder.add(logoCard);
        artwork.add(logoHolder, BorderLayout.CENTER);
        JLabel label1 = new JLabel("<html>All your rentals, tenant records<br>and payments in one place.</html>");
        label1.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        label1.setForeground(Theme.TEXT);
        artwork.add(label1, BorderLayout.SOUTH);
        right = new JPanel();
        right.setLayout(new GridBagLayout());
        right.setOpaque(false);
        right.setOpaque(true);
        right.setBackground(Theme.BACKGROUND);
        right.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        add(right);
        form = new JPanel();
        form.setLayout(new BorderLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(30,28,30,28)));
        fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);
        fields.setAlignmentX(Component.LEFT_ALIGNMENT);
        eyebrow = new JLabel("YOUR PROPERTIES, ONE PLACE");
        eyebrow.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        eyebrow.setForeground(Theme.ACCENT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(eyebrow);
        fields.add(Box.createVerticalStrut(13));
        title = new JLabel("Welcome");
        title.setFont(new Font("Segoe UI", Font.BOLD, 29));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(title);
        fields.add(Box.createVerticalStrut(9));
        subtitle = new JLabel("Sign in to manage your apartment property.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(subtitle);
        fields.add(Box.createVerticalStrut(26));
        username = new JTextField(16);
        username.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        username.setForeground(Theme.TEXT);
        username.setBackground(Color.WHITE);
        username.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        username.setToolTipText("Enter your username");
        password = new JPasswordField();
        password.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        password.setBackground(Color.WHITE);
        password.setForeground(Theme.TEXT);
        password.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9,10,9,10)));
        confirmation = new JPasswordField();
        confirmation.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        confirmation.setBackground(Color.WHITE);
        confirmation.setForeground(Theme.TEXT);
        confirmation.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(9,10,9,10)));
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
        fields.add(panel2);
        fields.add(Box.createVerticalStrut(12));
        JPanel panel4 = new JPanel();
        panel4.setLayout(new BorderLayout(0, 7));
        panel4.setOpaque(false);
        JLabel label5 = new JLabel("Password");
        label5.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label5.setForeground(Theme.MUTED);
        label5.setLabelFor(password);
        panel4.add(label5, BorderLayout.NORTH);
        panel4.add(password, BorderLayout.CENTER);
        panel4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel4.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(panel4);
        fields.add(Box.createVerticalStrut(12));
        confirmationRow = new JPanel();
        confirmationRow.setLayout(new BoxLayout(confirmationRow, BoxLayout.Y_AXIS));
        confirmationRow.setOpaque(false);
        confirmationRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel panel6 = new JPanel();
        panel6.setLayout(new BorderLayout(0, 7));
        panel6.setOpaque(false);
        JLabel label7 = new JLabel("Confirm password");
        label7.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label7.setForeground(Theme.MUTED);
        label7.setLabelFor(confirmation);
        panel6.add(label7, BorderLayout.NORTH);
        panel6.add(confirmation, BorderLayout.CENTER);
        panel6.setMaximumSize(new Dimension(Integer.MAX_VALUE, 67));
        panel6.setAlignmentX(Component.LEFT_ALIGNMENT);
        confirmationRow.add(panel6);
        confirmationRow.add(Box.createVerticalStrut(12));
        confirmationRow.setVisible(false);
        fields.add(confirmationRow);
        submit = new JButton("Sign in");
        submit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        submit.setBackground(Theme.ACCENT);
        submit.setForeground(Color.WHITE);
        submit.setOpaque(true);
        submit.setFocusPainted(false);
        submit.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        submit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchMode = new JButton("First-time setup");
        switchMode.setFont(new Font("Segoe UI", Font.BOLD, 13));
        switchMode.setBackground(Color.WHITE);
        switchMode.setForeground(Theme.TEXT);
        switchMode.setOpaque(true);
        switchMode.setFocusPainted(false);
        switchMode.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        switchMode.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        buttons = new JPanel();
        buttons.setLayout(new GridLayout(0,1,0,10));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));
        buttons.add(submit);
        buttons.add(switchMode);
        fields.add(Box.createVerticalStrut(3));
        fields.add(buttons);
        fields.add(Box.createVerticalStrut(18));
        JLabel label8 = new JLabel("<html>First-time setup creates your Admin account.<br>Staff accounts are added by an Admin.</html>");
        label8.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label8.setForeground(Theme.MUTED);
        label8.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(label8);
        form.add(fields, BorderLayout.CENTER);
        right.add(form);
    }

    String getUsername(){
    	
    	return username.getText(); 
    }
    
    char[] getPassword() {
    	
    	return password.getPassword(); 
    }
    
    char[] getConfirmation() {
    	
    	return confirmation.getPassword(); 
    
    }
    
    JButton getSubmitButton() {
    	
    	return submit; 
    }

    void clearPasswords() {
        password.setText("");
        confirmation.setText("");
    }

    void setSetup(boolean setup) {
        confirmationRow.setVisible(setup);
        title.setText(setup ? "Set up your property" : "Welcome");
        subtitle.setText(setup ? "Create your first Admin account." : "Sign in to manage your apartment property.");
        submit.setText(setup ? "Create Admin account" : "Sign in");
        switchMode.setText(setup ? "Back to sign in" : "First-time setup");
        clearPasswords();
        revalidate();
        repaint();
    }

    static Image windowIcon() {
        return new ImageIcon(LoginPanel.class.getResource("/uiPackage/images/icon.png")).getImage();
    }
}
