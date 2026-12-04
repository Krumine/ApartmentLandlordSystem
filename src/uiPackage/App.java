package uiPackage;

import dbAccessObjects.DBConnection;
import model.*;
import service.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;

/** Main shell. Edit its sidebar and toolbar in WindowBuilder; services handle business rules. */
@SuppressWarnings("serial")
public class App extends JFrame implements AppContext {
    private RentalService service;
    private DBConnection database;
    private RentalData data=RentalData.empty();
    private final Map<String,BasePanel> screens=new LinkedHashMap<>();
    private final Map<String,JButton> navigation=new LinkedHashMap<>();
    private JPanel pages, root, sidebar, branding, nav, account, workspace, bar, right, footer;
    private JLabel usernameLabel, roleLabel, breadcrumb, dateLabel, connectionStatus;
    private JButton users, logout, reload;
    private JButton navDashboard;
    private DashboardPanel dashboardPanel;
    private JButton navUnits;
    private UnitsPanel unitsPanel;
    private JButton navTenants;
    private TenantsPanel tenantsPanel;
    private JButton navLeases;
    private LeasesPanel leasesPanel;
    private JButton navPayments;
    private PaymentsPanel paymentsPanel;
    private JButton navSettlements;
    private SettlementsPanel settlementsPanel;
    private JButton navReports;
    private ReportsPanel reportsPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { Theme.install(); new LoginFrame(false).setVisible(true); });
    }

    /** WindowBuilder preview: no authentication or database work. */
    public App() { initialize(); }

    public App(RentalService service, DBConnection database) {
        this();
        this.service=service;
        this.database=database;
        if (service != null) bindEvents();
    }

    private void initialize() {
        setTitle("Apartment Landlord System");
        setIconImage(new ImageIcon(App.class.getResource("/uiPackage/images/icon.png")).getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1420,900);
        setMinimumSize(new Dimension(1180,740));
        setLocationRelativeTo(null);
        // Main workspace opens full screen; the sign-in / register window stays normal sized.
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        root = new JPanel();
        root.setLayout(new BorderLayout());
        root.setOpaque(false);
        root.setOpaque(true);
        root.setBackground(Theme.BACKGROUND);
        setContentPane(root);
        sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout(0,14));
        sidebar.setOpaque(false);
        sidebar.setOpaque(true);
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220,0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16,18,20,18));
        root.add(sidebar,BorderLayout.WEST);
        ScaledImageLabel sidebarLogo = new ScaledImageLabel();
        sidebarLogo.setIcon(new ImageIcon(App.class.getResource("/uiPackage/images/sidebar-logo.png")));
        sidebarLogo.setPreferredSize(new Dimension(96,64));
        sidebarLogo.setBorder(BorderFactory.createEmptyBorder(3,3,3,3));
        branding = new JPanel();
        branding.setLayout(new FlowLayout(FlowLayout.CENTER,0,0));
        branding.setOpaque(false);
        branding.add(sidebarLogo);
        sidebar.add(branding,BorderLayout.NORTH);
        nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label1 = new JLabel("WORKSPACE");
        label1.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        label1.setForeground(Theme.SIDEBAR_MUTED);
        nav.add(label1);
        nav.add(Box.createVerticalStrut(16));
        pages = new JPanel();
        pages.setLayout(new CardLayout());
        pages.setOpaque(false);
        navDashboard = new JButton("Overview");
        navDashboard.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navDashboard.setBackground(Color.WHITE);
        navDashboard.setForeground(Theme.TEXT);
        navDashboard.setOpaque(true);
        navDashboard.setFocusPainted(false);
        navDashboard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navDashboard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navDashboard.setBackground(Theme.SIDEBAR);
        navDashboard.setForeground(Theme.SIDEBAR_TEXT);
        navDashboard.setHorizontalAlignment(SwingConstants.LEFT);
        navDashboard.setPreferredSize(new Dimension(183,44));
        navDashboard.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navDashboard.setAlignmentX(Component.LEFT_ALIGNMENT);
        navDashboard.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navDashboard);
        nav.add(Box.createVerticalStrut(7));
        dashboardPanel = new DashboardPanel();
        pages.add(dashboardPanel, "Dashboard");
        navUnits = new JButton("Units");
        navUnits.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navUnits.setBackground(Color.WHITE);
        navUnits.setForeground(Theme.TEXT);
        navUnits.setOpaque(true);
        navUnits.setFocusPainted(false);
        navUnits.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navUnits.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navUnits.setBackground(Theme.SIDEBAR);
        navUnits.setForeground(Theme.SIDEBAR_TEXT);
        navUnits.setHorizontalAlignment(SwingConstants.LEFT);
        navUnits.setPreferredSize(new Dimension(183,44));
        navUnits.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navUnits.setAlignmentX(Component.LEFT_ALIGNMENT);
        navUnits.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navUnits);
        nav.add(Box.createVerticalStrut(7));
        unitsPanel = new UnitsPanel();
        pages.add(unitsPanel, "Units");
        navTenants = new JButton("Tenants");
        navTenants.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navTenants.setBackground(Color.WHITE);
        navTenants.setForeground(Theme.TEXT);
        navTenants.setOpaque(true);
        navTenants.setFocusPainted(false);
        navTenants.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navTenants.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navTenants.setBackground(Theme.SIDEBAR);
        navTenants.setForeground(Theme.SIDEBAR_TEXT);
        navTenants.setHorizontalAlignment(SwingConstants.LEFT);
        navTenants.setPreferredSize(new Dimension(183,44));
        navTenants.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navTenants.setAlignmentX(Component.LEFT_ALIGNMENT);
        navTenants.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navTenants);
        nav.add(Box.createVerticalStrut(7));
        tenantsPanel = new TenantsPanel();
        pages.add(tenantsPanel, "Tenants");
        navLeases = new JButton("Leases");
        navLeases.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navLeases.setBackground(Color.WHITE);
        navLeases.setForeground(Theme.TEXT);
        navLeases.setOpaque(true);
        navLeases.setFocusPainted(false);
        navLeases.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navLeases.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navLeases.setBackground(Theme.SIDEBAR);
        navLeases.setForeground(Theme.SIDEBAR_TEXT);
        navLeases.setHorizontalAlignment(SwingConstants.LEFT);
        navLeases.setPreferredSize(new Dimension(183,44));
        navLeases.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navLeases.setAlignmentX(Component.LEFT_ALIGNMENT);
        navLeases.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navLeases);
        nav.add(Box.createVerticalStrut(7));
        leasesPanel = new LeasesPanel();
        pages.add(leasesPanel, "Leases");
        navPayments = new JButton("Payments");
        navPayments.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navPayments.setBackground(Color.WHITE);
        navPayments.setForeground(Theme.TEXT);
        navPayments.setOpaque(true);
        navPayments.setFocusPainted(false);
        navPayments.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navPayments.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navPayments.setBackground(Theme.SIDEBAR);
        navPayments.setForeground(Theme.SIDEBAR_TEXT);
        navPayments.setHorizontalAlignment(SwingConstants.LEFT);
        navPayments.setPreferredSize(new Dimension(183,44));
        navPayments.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navPayments.setAlignmentX(Component.LEFT_ALIGNMENT);
        navPayments.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navPayments);
        nav.add(Box.createVerticalStrut(7));
        paymentsPanel = new PaymentsPanel();
        pages.add(paymentsPanel, "Payments");
        navSettlements = new JButton("Settlements");
        navSettlements.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navSettlements.setBackground(Color.WHITE);
        navSettlements.setForeground(Theme.TEXT);
        navSettlements.setOpaque(true);
        navSettlements.setFocusPainted(false);
        navSettlements.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navSettlements.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navSettlements.setBackground(Theme.SIDEBAR);
        navSettlements.setForeground(Theme.SIDEBAR_TEXT);
        navSettlements.setHorizontalAlignment(SwingConstants.LEFT);
        navSettlements.setPreferredSize(new Dimension(183,44));
        navSettlements.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navSettlements.setAlignmentX(Component.LEFT_ALIGNMENT);
        navSettlements.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navSettlements);
        nav.add(Box.createVerticalStrut(7));
        settlementsPanel = new SettlementsPanel();
        pages.add(settlementsPanel, "Settlements");
        navReports = new JButton("Reports");
        navReports.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navReports.setBackground(Color.WHITE);
        navReports.setForeground(Theme.TEXT);
        navReports.setOpaque(true);
        navReports.setFocusPainted(false);
        navReports.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        navReports.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navReports.setBackground(Theme.SIDEBAR);
        navReports.setForeground(Theme.SIDEBAR_TEXT);
        navReports.setHorizontalAlignment(SwingConstants.LEFT);
        navReports.setPreferredSize(new Dimension(183,44));
        navReports.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        navReports.setAlignmentX(Component.LEFT_ALIGNMENT);
        navReports.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        nav.add(navReports);
        nav.add(Box.createVerticalStrut(7));
        reportsPanel = new ReportsPanel();
        pages.add(reportsPanel, "Reports");
        sidebar.add(nav,BorderLayout.CENTER);
        account = new JPanel();
        account.setLayout(new BoxLayout(account, BoxLayout.Y_AXIS));
        account.setOpaque(false);
        account.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameLabel = new JLabel("Layout preview");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameLabel.setForeground(Color.WHITE);
        roleLabel = new JLabel("Designer account");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleLabel.setForeground(Theme.SIDEBAR_MUTED);
        account.add(usernameLabel);
        account.add(Box.createVerticalStrut(5));
        account.add(roleLabel);
        account.add(Box.createVerticalStrut(16));
        users = new JButton("Manage accounts");
        users.setFont(new Font("Segoe UI", Font.BOLD, 13));
        users.setBackground(Color.WHITE);
        users.setForeground(Theme.TEXT);
        users.setOpaque(true);
        users.setFocusPainted(false);
        users.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        users.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout = new JButton("Sign out");
        logout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logout.setBackground(Color.WHITE);
        logout.setForeground(Theme.TEXT);
        logout.setOpaque(true);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        users.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        account.add(users);
        account.add(Box.createVerticalStrut(9));
        account.add(logout);
        sidebar.add(account,BorderLayout.SOUTH);
        workspace = new JPanel();
        workspace.setLayout(new BorderLayout());
        workspace.setOpaque(false);
        root.add(workspace,BorderLayout.CENTER);
        bar = new JPanel();
        bar.setLayout(new BorderLayout(12,0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        bar.setBorder(BorderFactory.createEmptyBorder(18,28,18,28));
        breadcrumb = new JLabel("Workspace / Overview");
        breadcrumb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        breadcrumb.setForeground(Theme.MUTED);
        bar.add(breadcrumb,BorderLayout.WEST);
        right = new JPanel();
        right.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        right.setOpaque(false);
        right.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel = new JLabel("Property workspace");
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(Theme.MUTED);
        right.add(dateLabel);
        reload = new JButton("Refresh");
        reload.setFont(new Font("Segoe UI", Font.BOLD, 13));
        reload.setBackground(Color.WHITE);
        reload.setForeground(Theme.TEXT);
        reload.setOpaque(true);
        reload.setFocusPainted(false);
        reload.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        reload.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        right.add(reload);
        bar.add(right,BorderLayout.EAST);
        workspace.add(bar,BorderLayout.NORTH);
        workspace.add(pages,BorderLayout.CENTER);
        footer = new JPanel();
        footer.setLayout(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0,28,12,28));
        connectionStatus = new JLabel("Layout preview - Run App.java to sign in");
        connectionStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        connectionStatus.setForeground(Theme.MUTED);
        footer.add(connectionStatus,BorderLayout.WEST);
        JLabel label2 = new JLabel("Apartment operations");
        label2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label2.setForeground(Theme.MUTED);
        footer.add(label2,BorderLayout.EAST);
        workspace.add(footer,BorderLayout.SOUTH);
    }

    private void bindEvents() {
        registerScreen("Dashboard", dashboardPanel, navDashboard);
        registerScreen("Units", unitsPanel, navUnits);
        registerScreen("Tenants", tenantsPanel, navTenants);
        registerScreen("Leases", leasesPanel, navLeases);
        registerScreen("Payments", paymentsPanel, navPayments);
        registerScreen("Settlements", settlementsPanel, navSettlements);
        registerScreen("Reports", reportsPanel, navReports);
        usernameLabel.setText(service.getUser().getUsername());
        roleLabel.setText(service.getUser().getRole()+" account");
        dateLabel.setText(service.today().format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")));
        users.setVisible(service.getUser().can(Permission.USERS));
        users.addActionListener(event -> manageUsers());
        logout.addActionListener(event -> {
            if (Boolean.TRUE.equals(getRootPane().getClientProperty("busy"))) return;
            dispose();
            new LoginFrame(false).setVisible(true);
        });
        reload.addActionListener(event -> refresh());
        navigate("Dashboard");
        SwingUtilities.invokeLater(this::refresh);
    }

    private void registerScreen(String key, BasePanel screen, JButton button) {
        if (!service.getUser().can(permission(key))) {
            button.setVisible(false);
            pages.remove(screen);
            return;
        }
        screen.connect(this);
        screens.put(key,screen);
        navigation.put(key,button);
        button.putClientProperty("navigationBackground",button.getBackground());
        button.putClientProperty("navigationForeground",button.getForeground());
        button.putClientProperty("navigationFont",button.getFont());
        button.addActionListener(event -> navigate(key));
    }

    private Permission permission(String key) { return Permission.valueOf(key.toUpperCase(java.util.Locale.ROOT)); }
    
    @Override 
    public RentalService service() {
    	return service;
    }
    
    @Override public RentalData data() {
    	return data; 
    
    }
    
    @Override public void navigate(String key) {
        if (!screens.containsKey(key)) return;
        ((CardLayout) pages.getLayout()).show(pages,key);
        breadcrumb.setText("Workspace / "+(key.equals("Dashboard") ? "Overview" : key));
        navigation.forEach((name, button) -> {
            boolean active=name.equals(key);
            Color background=(Color)button.getClientProperty("navigationBackground");
            Color foreground=(Color)button.getClientProperty("navigationForeground");
            button.setBackground(active ? (background.equals(Theme.SIDEBAR) ? Theme.SIDEBAR_SELECTED : background.brighter()) : background);
            button.setForeground(active ? Color.WHITE : foreground);
            button.setFont(((Font)button.getClientProperty("navigationFont")).deriveFont(active ? Font.BOLD : Font.PLAIN));
        });
    }
    
    public void showPage(String key) {
    	navigate(key); 
    }
    
    public <T extends JPanel> T getPage(Class<T> type) {
        return screens.values().stream().filter(type::isInstance).map(type::cast).findFirst().orElse(null);
    }
    
    void selectSettlement(long id) {
        SettlementsPanel panel=getPage(SettlementsPanel.class); if (panel!=null) panel.selectLease(id);
    }
    @Override public void showPayments(long id) {
        navigate("Payments");
        PaymentsPanel panel=getPage(PaymentsPanel.class); if (panel!=null) panel.selectLease(id);
    }
    @Override public void createLeaseForTenant(long id) {
        navigate("Leases");
        LeasesPanel panel=getPage(LeasesPanel.class); if (panel!=null) panel.selectTenant(id);
    }
    
    @Override public void refresh() {
        if (service==null) return;
        connectionStatus.setText("Refreshing property…");
        Ui.async(this,service::load,this::applyData);
    }
    private void applyData(RentalData fresh) {
        data=fresh; screens.values().forEach(screen -> screen.refresh(fresh));
        connectionStatus.setText("Connected to MySQL · Updated "+java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    }
    
    private record Mutation<T>(T result,RentalData fresh,RuntimeException refreshError) { }
    
    
    @Override 
    public <T> void mutate(Callable<T> task,Consumer<T> success) {
        Ui.async(this,() -> {
            T result=task.call();
            try { return new Mutation<>(result,service.load(),null); }
            catch (RuntimeException ex) { return new Mutation<T>(result,null,ex); }
        },result -> {
            if (result.fresh()!=null) applyData(result.fresh());
            else {
                connectionStatus.setText("Saved. Refresh to reload the latest records.");
                JOptionPane.showMessageDialog(this,"The change was saved, but reloading the screen failed. Use Refresh when MySQL is available.","Saved",JOptionPane.WARNING_MESSAGE);
            }
            success.accept(result.result());
        });
    }
    
    
    private void manageUsers() {
        Ui.async(this, () -> new AuthService(database).users(service.getUser()), users -> {
            AccountsPanel form = new AccountsPanel();
            form.setAccounts(users.stream().map(user -> user.getUsername()+" ("+user.getRole()+")")
                    .collect(java.util.stream.Collectors.joining(", ")));
            if (JOptionPane.showConfirmDialog(this, form, "Manage accounts", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
                String name=form.getUsername(), selectedRole=form.getRole();
                char[] secret=form.getPassword();
                form.clearPassword();
                mutate(() -> { new AuthService(database).createUser(service.getUser(),name,secret,selectedRole); return null; },
                        () -> JOptionPane.showMessageDialog(this,"Account created."));
            } else {
                char[] secret=form.getPassword();
                java.util.Arrays.fill(secret,'\0');
                form.clearPassword();
            }
        });
    }
}
