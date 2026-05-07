package homeserv.com.bookingservice.services;

import homeserv.com.bookingservice.dto.WalletDTO;
import homeserv.com.bookingservice.servicesContract.IWalletClient;
import jakarta.ejb.Stateless;

import java.math.BigDecimal;

@Stateless
public class WalletClientMocked implements IWalletClient {
    @Override
    public WalletDTO getBalance(String userId) {

        WalletDTO walletDTO = new WalletDTO();
        walletDTO.setBalance(new BigDecimal("10000"));
        walletDTO.setUserId(userId);
        return walletDTO;
    }

    @Override
    public boolean debit(String userId, BigDecimal amount) {
        return true;
    }

    @Override
    public boolean refund(String userId, BigDecimal amount) {
        return true;
    }
}
