package report;

import service.RentalData;
import java.time.LocalDate;

public interface Reportable {
    ReportData generateReport(RentalData data, LocalDate from, LocalDate to);
}