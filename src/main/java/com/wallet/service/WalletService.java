package com.wallet.service;

import com.wallet.entity.Transaction;
import com.wallet.entity.Wallet;
import com.wallet.repository.TransactionRepository;
import com.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private final WalletRepository walletRepo;
    private final TransactionRepository txRepo;

    public WalletService(WalletRepository walletRepo,
                         TransactionRepository txRepo) {
        this.walletRepo = walletRepo;
        this.txRepo = txRepo;
    }

    @Transactional
    public Transaction addMoney(Wallet wallet, Double amount, String key) {

        return txRepo.findByIdempotencyKey(key)
                .orElseGet(() -> {

                    wallet.setBalance(wallet.getBalance() + amount);
                    walletRepo.save(wallet);

                    Transaction tx = new Transaction();
                    tx.setToWallet(wallet.getId());
                    tx.setAmount(amount);
                    tx.setType("ADD");
                    tx.setStatus("SUCCESS");
                    tx.setIdempotencyKey(key);

                    return txRepo.save(tx);
                });
    }

    @Transactional
    public Transaction transferMoney(Wallet from, Wallet to,
                                     Double amount, String key) {

        return txRepo.findByIdempotencyKey(key)
                .orElseGet(() -> {

                    if (from.getBalance() < amount) {
                        throw new RuntimeException("Insufficient balance");
                    }

                    from.setBalance(from.getBalance() - amount);
                    to.setBalance(to.getBalance() + amount);

                    walletRepo.save(from);
                    walletRepo.save(to);

                    Transaction tx = new Transaction();
                    tx.setFromWallet(from.getId());
                    tx.setToWallet(to.getId());
                    tx.setAmount(amount);
                    tx.setType("TRANSFER");
                    tx.setStatus("SUCCESS");
                    tx.setIdempotencyKey(key);

                    return txRepo.save(tx);
                });
    }
}
