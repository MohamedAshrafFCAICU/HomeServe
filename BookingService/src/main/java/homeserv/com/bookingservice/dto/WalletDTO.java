package homeserv.com.bookingservice.dto;

import java.math.BigDecimal;


public class WalletDTO {

    private String userId;
    private BigDecimal balance;

    public WalletDTO() {}

    public String getUserId()                      { return userId; }
    public void setUserId(String userId)           { this.userId = userId; }

    public BigDecimal getBalance()                 { return balance; }
    public void setBalance(BigDecimal balance)     { this.balance = balance; }
}
