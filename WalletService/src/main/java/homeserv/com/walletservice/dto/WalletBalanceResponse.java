package homeserv.com.walletservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for wallet balance queries.
 * Matches the integration doc contract exactly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletBalanceResponse {

    private String userId;
    private BigDecimal balance;
}
