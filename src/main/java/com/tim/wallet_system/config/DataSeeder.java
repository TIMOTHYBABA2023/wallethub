package com.tim.wallet_system.config;

import com.tim.wallet_system.entity.User;
import com.tim.wallet_system.entity.Wallet;
import com.tim.wallet_system.repository.UserRepository;
import com.tim.wallet_system.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        log.info("Starting data seeding...");
        
        if (userRepository.count() > 0) {
            log.info("Users already exist. Skipping seeding.");
            return;
        }
        
        User sender = User.builder()
            .name("John Sender")
            .email("sender@example.com")
            .password(passwordEncoder.encode("password123"))
            .build();
        sender = userRepository.save(sender);
        log.info("Created sender user: {}", sender.getEmail());
        
        User receiver = User.builder()
            .name("Jane Receiver")
            .email("receiver@example.com")
            .password(passwordEncoder.encode("password123"))
            .build();
        receiver = userRepository.save(receiver);
        log.info("Created receiver user: {}", receiver.getEmail());
        
        Wallet senderWallet = Wallet.builder()
            .user(sender)
            .balance(new BigDecimal("10000.00"))
            .currency("NGN")
            .build();
        senderWallet = walletRepository.save(senderWallet);
        log.info("Created wallet for sender with ID: {} and balance: {} NGN",
            senderWallet.getId(), senderWallet.getBalance());
        
        Wallet receiverWallet = Wallet.builder()
            .user(receiver)
            .balance(new BigDecimal("5000.00"))
            .currency("NGN")
            .build();
        receiverWallet = walletRepository.save(receiverWallet);
        log.info("Created wallet for receiver with ID: {} and balance: {} NGN",
            receiverWallet.getId(), receiverWallet.getBalance());
        
        log.info("Data seeding completed successfully!");
        log.info("=".repeat(80));
        log.info("TEST CREDENTIALS:");
        log.info("Sender - Email: sender@example.com, Password: password123");
        log.info("Receiver - Email: receiver@example.com, Password: password123");
        log.info("Sender Wallet ID: {}, Balance: 10000.00 NGN", senderWallet.getId());
        log.info("Receiver Wallet ID: {}, Balance: 5000.00 NGN", receiverWallet.getId());
        log.info("=".repeat(80));
    }
}