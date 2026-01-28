package com.wallet.Controller;

import com.wallet.repository.TransactionRepository;
import com.wallet.repository.WalletRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final WalletRepository walletRepo;
    private final TransactionRepository txRepo;

    public AdminController(WalletRepository walletRepo,
                           TransactionRepository txRepo) {
        this.walletRepo = walletRepo;
        this.txRepo = txRepo;
    }

    @GetMapping("/wallets")
    public Object wallets() {
        return walletRepo.findAll();
    }

    @GetMapping("/transactions")
    public Object transactions() {
        return txRepo.findAll();
    }
}
