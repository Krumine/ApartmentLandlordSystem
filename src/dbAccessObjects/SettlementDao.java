package dbAccessObjects;

import model.DepositSettlement;
import java.sql.*;
import java.util.List;

public final class SettlementDao {
    private final Connection connection;
    public SettlementDao(Connection c) { connection = c; }
    public List<DepositSettlement> all() throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM settlements ORDER BY settlement_id DESC", r -> new DepositSettlement(
                r.getLong("settlement_id"), r.getLong("lease_id"), r.getDate("move_out_date").toLocalDate(),
                r.getBigDecimal("deposit_held"), r.getBigDecimal("advance_credit"), r.getBigDecimal("unpaid_rent"),
                r.getBigDecimal("late_fees"), r.getBigDecimal("damage_amount"), r.getString("damage_description"),
                r.getString("refund_status"), r.getLong("approved_by")));
    }
    public long insert(DepositSettlement s) throws SQLException {
        return Jdbc.insert(connection, "INSERT INTO settlements(lease_id,move_out_date,deposit_held,advance_credit,unpaid_rent,late_fees,damage_description,damage_amount,refund_status,approved_by) VALUES(?,?,?,?,?,?,?,?,?,?)",
                s.getLeaseId(), s.getMoveOutDate(), s.getDepositHeld(), s.getAdvanceCredit(), s.getUnpaidRent(),
                s.getLateFees(), s.getDamageDescription(), s.getDamages(), s.getRefundStatus(), s.getApprovedBy());
    }
    public void markRefundPaid(long id) throws SQLException {
        Jdbc.update(connection, "UPDATE settlements SET refund_status='Paid' WHERE settlement_id=?", id);
    }
    public void updateAmounts(long id, java.math.BigDecimal advanceCredit, java.math.BigDecimal unpaidRent, java.math.BigDecimal lateFees) throws SQLException {
        Jdbc.update(connection, "UPDATE settlements SET advance_credit=?, unpaid_rent=?, late_fees=? WHERE settlement_id=?", advanceCredit, unpaidRent, lateFees, id);
    }
}