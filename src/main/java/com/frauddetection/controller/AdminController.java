package com.frauddetection.controller;

import com.frauddetection.dto.BankAccountDTO;
import com.frauddetection.dto.FlaggedTransactionDTO;
import com.frauddetection.service.AdminService;
import com.frauddetection.service.BankAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for admin dashboard UI with server-side rendering using Thymeleaf.
 * Handles all admin operations for managing flagged transactions and account freezing.
 * 
 * Design: Uses POST-Redirect-GET pattern to prevent duplicate submissions
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final BankAccountService bankAccountService;

    /**
     * Display the admin dashboard with all unreviewed flagged transactions.
     */
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        log.info("Loading admin dashboard");
        
        List<FlaggedTransactionDTO> flaggedTransactions = adminService.getUnreviewedFlaggedTransactions();
        model.addAttribute("flaggedTransactions", flaggedTransactions);
        model.addAttribute("totalFlagged", flaggedTransactions.size());
        
        return "admin-dashboard";
    }

    /**
     * Display details for a specific flagged transaction.
     */
    @GetMapping("/flagged/{id}")
    public String viewFlaggedTransaction(@PathVariable Long id, Model model) {
        log.info("Viewing flagged transaction: {}", id);
        
        FlaggedTransactionDTO flagged = adminService.getFlaggedTransaction(id);
        model.addAttribute("flaggedTransaction", flagged);
        
        return "flagged-transaction-detail";
    }

    /**
     * Mark a flagged transaction as reviewed and add review notes.
     */
    @PostMapping("/flagged/{id}/review")
    public String markAsReviewed(
            @PathVariable Long id,
            @RequestParam String reviewNotes,
            RedirectAttributes redirectAttributes) {
        
        log.info("Marking flagged transaction {} as reviewed", id);
        
        try {
            FlaggedTransactionDTO flagged = adminService.markAsReviewed(id, reviewNotes);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Transaction flagged ID " + id + " marked as reviewed");
            return "redirect:/admin/dashboard";
        } catch (Exception e) {
            log.error("Error marking transaction as reviewed", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Error: " + e.getMessage());
            return "redirect:/admin/flagged/" + id;
        }
    }

    /**
     * Freeze a bank account (prevent transactions).
     */
    @PostMapping("/account/{accountNumber}/freeze")
    public String freezeAccount(
            @PathVariable String accountNumber,
            RedirectAttributes redirectAttributes) {
        
        log.info("Freezing account: {}", accountNumber);
        
        try {
            BankAccountDTO account = bankAccountService.freezeAccount(accountNumber);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Account " + accountNumber + " has been frozen");
            return "redirect:/admin/account/" + accountNumber;
        } catch (Exception e) {
            log.error("Error freezing account", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Error: " + e.getMessage());
            return "redirect:/admin/account/" + accountNumber;
        }
    }

    /**
     * Unfreeze a bank account (restore transaction capability).
     */
    @PostMapping("/account/{accountNumber}/unfreeze")
    public String unfreezeAccount(
            @PathVariable String accountNumber,
            RedirectAttributes redirectAttributes) {
        
        log.info("Unfreezing account: {}", accountNumber);
        
        try {
            BankAccountDTO account = bankAccountService.unfreezeAccount(accountNumber);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Account " + accountNumber + " has been unfrozen");
            return "redirect:/admin/account/" + accountNumber;
        } catch (Exception e) {
            log.error("Error unfreezing account", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Error: " + e.getMessage());
            return "redirect:/admin/account/" + accountNumber;
        }
    }

    /**
     * View flagged transactions for a specific account.
     */
    @GetMapping("/account/{accountId}/flags")
    public String viewAccountFlags(
            @PathVariable Long accountId,
            Model model) {
        
        log.info("Loading flagged transactions for account ID: {}", accountId);
        
        List<FlaggedTransactionDTO> flaggedTransactions = 
                adminService.getFlaggedTransactionsByAccount(accountId);
        model.addAttribute("flaggedTransactions", flaggedTransactions);
        model.addAttribute("accountId", accountId);
        
        return "account-flags";
    }

    /**
     * Display account details page.
     */
    @GetMapping("/account/{accountNumber}")
    public String viewAccountDetails(
            @PathVariable String accountNumber,
            Model model) {
        
        log.info("Loading account details: {}", accountNumber);
        
        try {
            BankAccountDTO account = bankAccountService.getAccount(accountNumber);
            model.addAttribute("account", account);
            return "account-details";
        } catch (Exception e) {
            log.error("Error loading account details", e);
            model.addAttribute("errorMessage", "Account not found: " + accountNumber);
            return "error";
        }
    }
}
