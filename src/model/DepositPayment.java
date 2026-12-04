package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class DepositPayment extends Payment {
    public DepositPayment(long id, long lease, Long bill, BigDecimal amount, LocalDate date,
                          String receipt, long receiver, BigDecimal deposit, int ignored) {
        super(id, lease, bill, amount, date, receipt, receiver, deposit, 1);
        if (bill != null) throw new IllegalArgumentException("A deposit cannot be linked to a rent bill.");
    }
    
    @Override public String getType() {
    	
    	return "Security deposit";
    }
    
    @Override 
    public BigDecimal computeAmountDue() {
    	
    	return getBasis(); 
    
    }
    
    @Override
    public String getDescription() {
    	
    	return "Refundable security deposit"; 
    
    }
}