package report;

import model.*;
import service.RentalData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static model.Validation.ZERO;

public final class CollectionReport implements Reportable {
    @Override public ReportData generateReport(RentalData data, LocalDate from, LocalDate to) {
        List<List<Object>> rows=new ArrayList<>(); BigDecimal total=ZERO,deposits=ZERO;
        for (Payment p:data.getPayments()) {
            if (p.getDate().isBefore(from) || p.getDate().isAfter(to)) continue;
            Lease l=data.lease(p.getLeaseId());
            rows.add(List.of(p.getReceiptNumber(),p.getDate(),l.getTenant().getFullName(),l.getUnit().getNumber(),
                    p.getType(),p.getAmount(),"User #"+p.getReceivedBy()));
            total=total.add(p.getAmount());
            if (p instanceof DepositPayment) deposits=deposits.add(p.getAmount());
        }
        return new ReportData(List.of("Receipt","Date","Tenant","Unit","Type","Amount (PHP)","Received by"),rows,
                "Cash received: PHP "+total+"  ·  Includes refundable deposits: PHP "+deposits+"  ·  Refunds are listed in Settlements");
    }
}
