package homeserv.com.walletservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for wallet transaction operations (debit, refund, top-up).
 * Matches the integration doc contract.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletTransactionResponse {

    private String message;
    private BigDecimal remainingBalance;
}
