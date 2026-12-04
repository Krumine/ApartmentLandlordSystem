package service;

import model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import javax.swing.table.TableModel;

public final class ExportService {
    private ExportService() { }
    public static void write(Path path,String text) throws IOException { Files.writeString(path,text,StandardCharsets.UTF_8); }
    public static String receipt(Payment p,Lease lease) {
        return "APARTMENT LANDLORD SYSTEM | PAYMENT RECEIPT\n\nReceipt: "+p.getReceiptNumber()+"\nDate: "+p.getDate()
                +"\nTenant: "+lease.getTenant().getFullName()+"\nUnit: "+lease.getUnit().getNumber()
                +"\nLease: #"+lease.getId()+"\nPayment type: "+p.getType()+"\nDescription: "+p.getDescription()
                +"\nAmount received: PHP "+p.getAmount()+"\nReceived by: User #"+p.getReceivedBy()
                +"\n\nThis receipt records one payment. Advance allocations are not additional payments.\n";
    }
    public static String settlement(DepositSettlement s,Lease lease) {
        return "APARTMENT LANDLORD SYSTEM | MOVE-OUT SETTLEMENT\n\nSettlement: #"+s.getId()+"\nLease: #"+s.getLeaseId()
                +"\nTenant: "+lease.getTenant().getFullName()+"\nUnit: "+lease.getUnit().getNumber()
                +"\nMove-out / cancellation: "+s.getMoveOutDate()+"\n\nDeposit received: PHP "+s.getDepositHeld()
                +"\nUnused advance credit: PHP "+s.getAdvanceCredit()+"\nUnpaid rent: PHP "+s.getUnpaidRent()
                +"\nLate fees: PHP "+s.getLateFees()+"\nDamage charges: PHP "+s.getDamages()
                +"\nDamage details: "+s.getDamageDescription()+"\n\nRefund to tenant: PHP "+s.getRefund()
                +"\nAmount still owed: PHP "+s.getAmountOwed()+"\nRefund status: "+s.getRefundStatus()
                +"\nApproved by: User #"+s.getApprovedBy()+"\n\nDeposit deductions are not additional cash collections.\n";
    }

    public static String report(String type, LocalDate from, LocalDate to, TableModel table, String summary) {
        StringBuilder out = new StringBuilder();
        out.append("APARTMENT LANDLORD SYSTEM | ").append(type.toUpperCase()).append(" REPORT\n\n");
        out.append("Period: ").append(from).append(" to ").append(to).append("\n\n");
        for (int c = 0; c < table.getColumnCount(); c++) {
            if (c > 0) out.append(" | ");
            out.append(String.valueOf(table.getColumnName(c)));
        }
        out.append('\n');
        for (int c = 0; c < table.getColumnCount(); c++) {
            if (c > 0) out.append("-+-");
            out.append("-".repeat(Math.max(3, String.valueOf(table.getColumnName(c)).length())));
        }
        out.append('\n');
        for (int r = 0; r < table.getRowCount(); r++) {
            for (int c = 0; c < table.getColumnCount(); c++) {
                if (c > 0) out.append(" | ");
                Object value = table.getValueAt(r, c);
                out.append(value == null ? "" : String.valueOf(value));
            }
            out.append('\n');
        }
        if (summary != null && !summary.isBlank()) out.append('\n').append(summary).append('\n');
        return out.toString();
    }
}
