package report;

import model.*;
import service.RentalData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static model.Validation.ZERO;

public final class SettlementReport implements Reportable {
	@Override
    public ReportData generateReport(RentalData data, LocalDate from, LocalDate to) {
        List<List<Object>> rows=new ArrayList<>(); BigDecimal refunds=ZERO,owed=ZERO;
        for (DepositSettlement s:data.getSettlements()) {
            if (s.getMoveOutDate().isBefore(from) || s.getMoveOutDate().isAfter(to)) continue;
            Lease l=data.lease(s.getLeaseId());
            rows.add(List.of(l.getTenant().getFullName(),l.getUnit().getNumber(),s.getMoveOutDate(),s.getDepositHeld(),
                    s.getAdvanceCredit(),s.getDeductions(),s.getRefund(),s.getAmountOwed(),s.getRefundStatus()));
            refunds=refunds.add(s.getRefund()); owed=owed.add(s.getAmountOwed());
        }
        return new ReportData(List.of("Tenant","Unit","Move-out","Deposit","Unused advance","Deductions","Refund","Still owed","Refund status"),
                rows,"Refunds: PHP "+refunds+"  ·  Final balances owed: PHP "+owed);
    }
}
