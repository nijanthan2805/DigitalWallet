package com.hexaware.digitalwallet.main;

import com.hexaware.digitalwallet.dao.*;
import com.hexaware.digitalwallet.util.DatabaseContext;
import java.math.BigDecimal;
import java.util.Scanner;

public class MainModule {
    private final Scanner scanner = new Scanner(System.in);
    private final WalletService walletService = new WalletServiceImpl();
    private final ReportGenerator reports = new ReportGenerator();

    public static void main(String[] args) {
        System.out.println("DIGITAL WALLET AND FRAUD-AWARE PAYMENTS LEDGER");
        if (!new DatabaseContext().isConnected()) {
            System.out.println("Database connection failed. Check settings.properties and run database/01_create_tables.sql.");
            return;
        }
        new MainModule().run();
    }

    private void run() {
        boolean running=true;
        while(running) {
            printMenu();
            int choice=readInt("Choose option: ");
            try {
                switch(choice) {
                    case 1 -> register();
                    case 2 -> System.out.println("Balance: ₹" + walletService.getBalance(readInt("Wallet ID: ")));
                    case 3 -> walletService.topUp(readInt("Wallet ID: "), readAmount("Amount: "));
                    case 4 -> walletService.withdraw(readInt("Wallet ID: "), readAmount("Amount: "));
                    case 5 -> transfer();
                    case 6 -> merchantPayment();
                    case 7 -> walletService.showHistory(readInt("Wallet ID: "));
                    case 8 -> reports.monthlyStatement(readInt("Wallet ID: "),readInt("Year (e.g. 2026): "),readInt("Month (1-12): "));
                    case 9 -> reports.merchantReport();
                    case 10 -> reports.fraudReport();
                    case 11 -> walletService.showFraudAlerts();
                    case 12 -> { running=false; System.out.println("Thank you for using Digital Wallet."); }
                    default -> System.out.println("Invalid menu option.");
                }
                if(choice>=3 && choice<=6) System.out.println("Operation completed successfully.");
            } catch(Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }
    private void printMenu() {
        System.out.println("\n1 Register User\n2 Check Balance\n3 Add Money\n4 Withdraw Money");
        System.out.println("5 Transfer Money\n6 Merchant Payment\n7 Transaction History");
        System.out.println("8 Monthly Wallet Statement\n9 Merchant Report\n10 Fraud Report\n11 Fraud Alerts\n12 Exit");
    }
    private void register() throws Exception {
        System.out.print("Full name: "); String name=scanner.nextLine();
        System.out.print("Email: "); String email=scanner.nextLine();
        System.out.print("Phone: "); String phone=scanner.nextLine();
        System.out.print("KYC level (BASIC/FULL): "); String kyc=scanner.nextLine().trim().toUpperCase();
        int walletId=walletService.registerUser(name,email,phone,kyc);
        System.out.println("User registered. New wallet ID: "+walletId);
    }
    private void transfer() throws Exception {
        int sender=readInt("Sender wallet ID: "); int receiver=readInt("Receiver wallet ID: ");
        String ref=walletService.transfer(sender,receiver,readAmount("Amount: "));
        System.out.println("Transfer completed. Reference: "+ref);
    }
    private void merchantPayment() throws Exception {
        int wallet=readInt("Wallet ID: "); int merchant=readInt("Merchant ID (sample IDs 1-5): ");
        String ref=walletService.merchantPayment(wallet,merchant,readAmount("Amount: "));
        System.out.println("Payment completed. Reference: "+ref);
    }
    private int readInt(String prompt) {
        while(true) { try { System.out.print(prompt); return Integer.parseInt(scanner.nextLine().trim()); }
            catch(NumberFormatException e) { System.out.println("Enter a valid whole number."); } }
    }
    private BigDecimal readAmount(String prompt) {
        while(true) { try { System.out.print(prompt); return new BigDecimal(scanner.nextLine().trim()); }
            catch(NumberFormatException e) { System.out.println("Enter a valid amount."); } }
    }
}
