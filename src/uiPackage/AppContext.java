package uiPackage;

import service.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

interface AppContext {
    RentalService service();
    RentalData data();
    void navigate(String page);
    default void showPayments(long lease) { navigate("Payments"); }
    default void createLeaseForTenant(long tenant) { navigate("Leases"); }
    void refresh();
    <T> void mutate(Callable<T> task, Consumer<T> success);
    default void mutate(Callable<?> task, Runnable success) { mutate(task, ignored -> success.run()); }
}
