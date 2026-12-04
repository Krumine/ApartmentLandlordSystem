package uiPackage;

import dbAccessObjects.DBConnection;
import model.User;
import service.AuthService;
import service.RentalService;
import java.awt.Dimension;
import java.util.Arrays;
import javax.swing.JFrame;

@SuppressWarnings("serial")
public class LoginFrame extends JFrame {
    private final DBConnection database = new DBConnection();
    private final AuthService auth = new AuthService(database);
    private LoginPanel view;
    private boolean setup;

    public LoginFrame() { initialize(); }

    public LoginFrame(boolean setup) {
        this();
        view.bindEvents(this::signIn, this::switchMode);
        getRootPane().setDefaultButton(view.getSubmitButton());
        setSetup(setup);
    }

    private void initialize() {
        setTitle("Apartment Landlord System | Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setMinimumSize(new Dimension(960, 680));
        setLocationRelativeTo(null);
        view = new LoginPanel();
        setContentPane(view);
        setIconImage(new javax.swing.ImageIcon(LoginFrame.class.getResource("/uiPackage/images/icon.png")).getImage());
    }

    private void switchMode() {
        if (setup) {
            setSetup(false);
            return;
        }
        Ui.async(this, auth::needsSetup, needed -> {
            if (needed) setSetup(true);
            else Ui.error(this, new IllegalArgumentException(
                    "An Admin account already exists. Sign in; an Admin can create staff accounts."));
        });
    }

    private void setSetup(boolean setup) {
        this.setup = setup;
        view.setSetup(setup);
    }

    private void signIn() {
        if (Boolean.TRUE.equals(getRootPane().getClientProperty("busy"))) return;
        String name = view.getUsername();
        char[] secret = view.getPassword(), confirmation = view.getConfirmation();
        if (setup && !Arrays.equals(secret, confirmation)) {
            Arrays.fill(secret, '\0');
            Arrays.fill(confirmation, '\0');
            Ui.error(this, new IllegalArgumentException("Passwords do not match."));
            return;
        }
        Arrays.fill(confirmation, '\0');
        view.clearPasswords();
        boolean creating = setup;
        Ui.async(this, () -> creating ? auth.createFirstAdmin(name, secret) : auth.login(name, secret), this::openApp);
    }

    private void openApp(User user) {
        new App(new RentalService(database, user), database).setVisible(true);
        dispose();
    }
}
