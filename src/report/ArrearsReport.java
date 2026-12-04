package report;

import model.*;
import service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static model.Validation.ZERO;

public final class ArrearsReport implements Reportable {
    
    @Override 
    public ReportData generateReport(RentalData data, LocalDate from, LocalDate to) {
        
    	List<List<Object>> rows=new ArrayList<>(); BigDecimal total=ZERO;
        
        for (Bill b:data.getBills()) {
            Lease l=data.lease(b.getLeaseId()); DepositSettlement s=data.settlement(l.getId());
            
            if (s!=null && !s.getMoveOutDate().isAfter(to)) continue;
            
            if (b.getDueDate().isBefore(from) || !b.getDueDate().isBefore(to)) continue;
            Billing.Balance balance=data.balance(b,to);
            
            if (balance.total().signum()==0) continue;
            rows.add(List.of(l.getTenant().getFullName(),l.getUnit().getNumber(),b.getDueDate(),
                    "Rent period",balance.daysOverdue(),balance.rentBalance(),balance.feeBalance(),balance.total()));
            total=total.add(balance.total());
        }
        
        for (DepositSettlement s:data.getSettlements()) {
            
        	if (s.getMoveOutDate().isBefore(from) || s.getMoveOutDate().isAfter(to) || s.getAmountOwed().signum()==0) continue;
            
        	Lease l=data.lease(s.getLeaseId());
            
        	rows.add(List.of(l.getTenant().getFullName(),l.getUnit().getNumber(),s.getMoveOutDate(),
                    "Final settlement",0,ZERO,ZERO,s.getAmountOwed()));
            total=total.add(s.getAmountOwed());
        }
        return new ReportData(List.of("Tenant","Unit","Due / move-out","Account","Days late","Unpaid rent","Late fees","Balance (PHP)"),
                rows,"Outstanding as of "+to+": PHP "+total+"  ·  Due / move-out dates in selected range");
    }
}
