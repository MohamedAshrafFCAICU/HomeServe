package homeserv.com.walletservice.controller;

import homeserv.com.walletservice.dto.*;
import homeserv.com.walletservice.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    /**
     * Create a new wallet with an initial balance.
     * POST /api/wallet
     */
    @PostMapping
    public ResponseEntity<WalletBalanceResponse> createWallet(
            @Valid @RequestBody CreateWalletRequest request) {

        log.info("POST /api/wallet — creating wallet for userId={}", request.getUserId());
        WalletBalanceResponse response = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get the current wallet balance for a user.
     * GET /api/wallet/{userId}/balance
     */
    @GetMapping("/{userId}/balance")
    public ResponseEntity<WalletBalanceResponse> getBalance(@PathVariable String userId) {

        log.info("GET /api/wallet/{}/balance", userId);
        WalletBalanceResponse response = walletService.getBalance(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Add funds to an existing wallet.
     * POST /api/wallet/topup
     */
    @PostMapping("/topup")
    public ResponseEntity<WalletTransactionResponse> topUp(
            @Valid @RequestBody WalletTransactionRequest request) {

        log.info("POST /api/wallet/topup — userId={}, amount={}", request.getUserId(), request.getAmount());
        WalletTransactionResponse response = walletService.topUp(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deduct an amount from the customer's wallet.
     * POST /api/wallet/debit
     * Called by BookingService during booking creation.
     */
    @PostMapping("/debit")
    public ResponseEntity<WalletTransactionResponse> debit(
            @Valid @RequestBody WalletTransactionRequest request) {

        log.info("POST /api/wallet/debit — userId={}, amount={}", request.getUserId(), request.getAmount());
        WalletTransactionResponse response = walletService.debit(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Refund an amount back to the customer's wallet.
     * POST /api/wallet/refund
     * Called by BookingService on booking rollback.
     */
    @PostMapping("/refund")
    public ResponseEntity<WalletTransactionResponse> refund(
            @Valid @RequestBody WalletTransactionRequest request) {

        log.info("POST /api/wallet/refund — userId={}, amount={}", request.getUserId(), request.getAmount());
        WalletTransactionResponse response = walletService.refund(request);
        return ResponseEntity.ok(response);
    }
}
