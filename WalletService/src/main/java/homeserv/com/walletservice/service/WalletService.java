package homeserv.com.walletservice.service;

import homeserv.com.walletservice.dto.*;
import homeserv.com.walletservice.entity.Wallet;
import homeserv.com.walletservice.exception.InsufficientBalanceException;
import homeserv.com.walletservice.exception.WalletAlreadyExistsException;
import homeserv.com.walletservice.exception.WalletNotFoundException;
import homeserv.com.walletservice.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;

    /**
     * Create a new wallet for a customer with an initial balance.
     */
    @Transactional
    public WalletBalanceResponse createWallet(CreateWalletRequest request) {
        log.info("Creating wallet for userId={} with initialBalance={}",
                request.getUserId(), request.getInitialBalance());

        if (walletRepository.existsByUserId(request.getUserId())) {
            throw new WalletAlreadyExistsException(
                    "Wallet already exists for user: " + request.getUserId());
        }

        Wallet wallet = Wallet.builder()
                .userId(request.getUserId())
                .balance(request.getInitialBalance())
                .build();

        wallet = walletRepository.save(wallet);

        log.info("Wallet created successfully: userId={}, balance={}",
                wallet.getUserId(), wallet.getBalance());

        return new WalletBalanceResponse(wallet.getUserId(), wallet.getBalance());
    }

    /**
     * Get the current balance of a customer's wallet.
     */
    @Transactional(readOnly = true)
    public WalletBalanceResponse getBalance(String userId) {
        log.debug("Fetching balance for userId={}", userId);

        Wallet wallet = findWalletByUserId(userId);

        return new WalletBalanceResponse(wallet.getUserId(), wallet.getBalance());
    }

    /**
     * Add funds to an existing wallet (top-up).
     */
    @Transactional
    public WalletTransactionResponse topUp(WalletTransactionRequest request) {
        log.info("Top-up for userId={}, amount={}", request.getUserId(), request.getAmount());

        Wallet wallet = findWalletByUserId(request.getUserId());

        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        wallet = walletRepository.save(wallet);

        log.info("Top-up successful: userId={}, newBalance={}",
                wallet.getUserId(), wallet.getBalance());

        return new WalletTransactionResponse(
                "Top-up successful",
                wallet.getBalance()
        );
    }

    /**
     * Deduct an amount from the customer's wallet (used during booking).
     * Returns 402 if insufficient balance.
     */
    @Transactional
    public WalletTransactionResponse debit(WalletTransactionRequest request) {
        log.info("Debit for userId={}, amount={}", request.getUserId(), request.getAmount());

        Wallet wallet = findWalletByUserId(request.getUserId());

        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Required: " + request.getAmount()
                            + ", Available: " + wallet.getBalance());
        }

        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        wallet = walletRepository.save(wallet);

        log.info("Debit successful: userId={}, remainingBalance={}",
                wallet.getUserId(), wallet.getBalance());

        return new WalletTransactionResponse(
                "Amount debited successfully",
                wallet.getBalance()
        );
    }

    /**
     * Refund an amount back to the customer's wallet (used on booking rollback).
     */
    @Transactional
    public WalletTransactionResponse refund(WalletTransactionRequest request) {
        log.info("Refund for userId={}, amount={}", request.getUserId(), request.getAmount());

        Wallet wallet = findWalletByUserId(request.getUserId());

        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        wallet = walletRepository.save(wallet);

        log.info("Refund successful: userId={}, newBalance={}",
                wallet.getUserId(), wallet.getBalance());

        return new WalletTransactionResponse(
                "Refund completed successfully",
                wallet.getBalance()
        );
    }

    // ─── Private helpers ──────────────────────────────────

    private Wallet findWalletByUserId(String userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));
    }
}
