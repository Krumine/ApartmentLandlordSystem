package report;

import model.*;
import service.RentalData;
import java.time.LocalDate;
import java.util.*;

public final class OccupancyReport implements Reportable {
    @Override public ReportData generateReport(RentalData data, LocalDate from, LocalDate to) {
        List<List<Object>> rows=new ArrayList<>(); int occupied=0;
        for (Unit u:data.getUnits()) {
            Lease l=data.getLeases().stream().filter(x -> x.isActive() && x.getUnit().getId()==u.getId()).findFirst().orElse(null);
            if (l!=null) occupied++;
            rows.add(List.of(u.getNumber(),u.getStatus(),l==null ? "" : l.getTenant().getFullName(),
                    l==null ? "" : l.getStartDate(),l==null ? "" : l.getEndDate(),u.getMonthlyRate()));
        }
        return new ReportData(List.of("Unit","Current status","Tenant / reservation","Lease start","Contract end","Listed rate (PHP)"),
                rows,"Current snapshot: "+occupied+" occupied / reserved of "+data.getUnits().size()+" units. Date range does not apply.");
    }
}
