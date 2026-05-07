package homeserv.com.bookingservice.servicesContract;

import homeserv.com.bookingservice.dto.WalletDTO;

import java.math.BigDecimal;

public interface IWalletClient
{
    public WalletDTO getBalance(String userId);

    public boolean debit(String userId, BigDecimal amount);

    public boolean refund(String userId, BigDecimal amount);
}
