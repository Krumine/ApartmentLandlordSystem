package uiPackage;

import service.RentalData;
import java.time.LocalDate;
import javax.swing.*;

@SuppressWarnings("serial")
public abstract class BasePanel extends JPanel {
    protected AppContext context;
    protected RentalData data = RentalData.empty();
    public BasePanel() { }

    final void connect(AppContext context) {
        if (context == null) return;
        if (this.context != null) throw new IllegalStateException("This screen is already connected.");
        this.context = context;
        bindEvents();
    }

    protected abstract void bindEvents();

    protected LocalDate today() { return context == null ? LocalDate.now() : context.service().today(); }
    protected void action(Runnable task) {
        Ui.guard(this, () -> {
            if (context == null) throw new IllegalArgumentException("This is a layout preview. Run App.java to use the database.");
            task.run();
        });
    }
    protected void go(String page) { if (context != null) context.navigate(page); }
    abstract void refresh(RentalData data);
}
