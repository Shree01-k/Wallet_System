package com.wallet.Controller;

import com.wallet.dto.AddMoneyRequest;
import com.wallet.dto.TransferRequest;
import com.wallet.entity.User;
import com.wallet.entity.Wallet;
import com.wallet.repository.TransactionRepository;
import com.wallet.repository.UserRepository;
import com.wallet.repository.WalletRepository;
import com.wallet.service.WalletService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;
    private final WalletRepository walletRepo;
    private final UserRepository userRepo;
    private final TransactionRepository txRepo;

    public WalletController(WalletService walletService,
                            WalletRepository walletRepo,
                            UserRepository userRepo,
                            TransactionRepository txRepo) {
        this.walletService = walletService;
        this.walletRepo = walletRepo;
        this.userRepo = userRepo;
        this.txRepo = txRepo;
    }

    @PostMapping("/add")
    public Object addMoney(
            @RequestHeader("Idempotency-Key") String key,
            @RequestBody AddMoneyRequest req,
            Principal principal) {

        User user = userRepo.findByEmail(principal.getName()).orElseThrow();
        Wallet wallet = walletRepo.findByUser(user).orElseThrow();

        return walletService.addMoney(wallet, req.getAmount(), key);
    }

    @PostMapping("/transfer")
    public Object transfer(
            @RequestHeader("Idempotency-Key") String key,
            @RequestBody TransferRequest req,
            Principal principal) {

        User sender = userRepo.findByEmail(principal.getName()).orElseThrow();
        Wallet from = walletRepo.findByUser(sender).orElseThrow();
        Wallet to = walletRepo.findById(req.getToWalletId()).orElseThrow();

        return walletService.transferMoney(from, to, req.getAmount(), key);
    }

    @GetMapping
    public Object wallet(Principal principal) {
        User user = userRepo.findByEmail(principal.getName()).orElseThrow();
        return walletRepo.findByUser(user).orElseThrow();
    }

    @GetMapping("/transactions")
    public Object transactions(Principal principal) {
        User user = userRepo.findByEmail(principal.getName()).orElseThrow();
        Wallet wallet = walletRepo.findByUser(user).orElseThrow();

        return txRepo.findAll().stream()
                .filter(tx ->
                        wallet.getId().equals(tx.getFromWallet()) ||
                                wallet.getId().equals(tx.getToWallet()))
                .toList();
    }
}
