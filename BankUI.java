import javax.swing.*;
import java.util.List;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

enum AccountType {
    SAVINGS, CURRENT;
}

class Account {
    String accountNumber;
    String name;
    double balance;
    AccountType accountType;
    int securityPIN;

    Account(String accountNumber, String name, double balance, AccountType accountType, int securityPIN) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = balance;
        this.accountType = accountType;
        this.securityPIN = securityPIN;
    }

    boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    void deposit(double amount) {
        if (amount > 0)
            balance += amount;
    }

    double getBalance() {
        return balance;
    }

    boolean validatePin(int pin) {
        return securityPIN == pin;
    }

    String getAccountNumber() {
        return accountNumber;
    }
}

class BankService {
    private List<Account> accounts = new ArrayList<>();

    String createAccount(String name, double balance, AccountType type, int pin) {
        String accountNumber = "ACC" + (accounts.size() + 1);
        accounts.add(new Account(accountNumber, name, balance, type, pin));
        return accountNumber;
    }

    Account findAccount(String accNo) {
        for (Account a : accounts) {
            if (a.getAccountNumber().equals(accNo))
                return a;
        }
        return null;
    }

    boolean deposit(String accNo, double amt) {
        Account a = findAccount(accNo);
        if (a != null) {
            a.deposit(amt);
            return true;
        }
        return false;
    }

    boolean withdraw(String accNo, double amt, int pin) {
        Account a = findAccount(accNo);
        return a != null && a.validatePin(pin) && a.withdraw(amt);
    }

    Double checkBalance(String accNo, int pin) {
        Account a = findAccount(accNo);
        if (a != null && a.validatePin(pin))
            return a.getBalance();
        return null;
    }

    boolean transfer(String from, String to, double amt, int pin) {
        Account s = findAccount(from);
        Account r = findAccount(to);
        if (s != null && r != null && s.validatePin(pin) && s.withdraw(amt)) {
            r.deposit(amt);
            return true;
        }
        return false;
    }
}

public class BankUI {
    BankService bank = new BankService();

    public BankUI() {
        JFrame frame = new JFrame("🏦 Smart Bank UI");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));

        JButton createBtn = new JButton("Create Account");
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton balanceBtn = new JButton("Check Balance");
        JButton transferBtn = new JButton("Transfer");
        JButton exitBtn = new JButton("Exit");

        panel.add(createBtn);
        panel.add(depositBtn);
        panel.add(withdrawBtn);
        panel.add(balanceBtn);
        panel.add(transferBtn);
        panel.add(exitBtn);

        createBtn.addActionListener(e -> {
            try {
                String name = JOptionPane.showInputDialog("Enter Name:");
                double bal = Double.parseDouble(JOptionPane.showInputDialog("Enter Balance:"));
                // int pin = Integer.parseInt(JOptionPane.showInputDialog("Enter PIN:"));
                JPasswordField pf = new JPasswordField();
                int ok = JOptionPane.showConfirmDialog(null, pf, "Enter PIN", JOptionPane.OK_CANCEL_OPTION);
                int pin = -1;
                if (ok == JOptionPane.OK_OPTION) {
                    pin = Integer.parseInt(new String(pf.getPassword()));
                }
                String[] options = { "SAVINGS", "CURRENT" };
                int type = JOptionPane.showOptionDialog(null, "Select Account Type",
                        "Type", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

                AccountType accType = (type == 0) ? AccountType.SAVINGS : AccountType.CURRENT;

                String accNo = bank.createAccount(name, bal, accType, pin);
                JOptionPane.showMessageDialog(frame, "✅ Account Created: " + accNo);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Invalid Input!");
            }
        });

        depositBtn.addActionListener(e -> {
            try {
                String acc = JOptionPane.showInputDialog("Enter Account No:");
                double amt = Double.parseDouble(JOptionPane.showInputDialog("Enter Amount:"));

                if (bank.deposit(acc, amt))
                    JOptionPane.showMessageDialog(frame, "✅ Deposited!");
                else
                    JOptionPane.showMessageDialog(frame, "❌ Failed!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        withdrawBtn.addActionListener(e -> {
            try {
                String acc = JOptionPane.showInputDialog("Enter Account No:");
                double amt = Double.parseDouble(JOptionPane.showInputDialog("Enter Amount:"));
                // int pin = Integer.parseInt(JOptionPane.showInputDialog("Enter PIN:"));
                JPasswordField pf = new JPasswordField();
                int ok = JOptionPane.showConfirmDialog(null, pf, "Enter PIN", JOptionPane.OK_CANCEL_OPTION);
                int pin = -1;
                if (ok == JOptionPane.OK_OPTION) {
                    pin = Integer.parseInt(new String(pf.getPassword()));
                }
                if (bank.withdraw(acc, amt, pin))
                    JOptionPane.showMessageDialog(frame, "✅ Withdrawn!");
                else
                    JOptionPane.showMessageDialog(frame, "❌ Failed!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        balanceBtn.addActionListener(e -> {
            try {
                String acc = JOptionPane.showInputDialog("Enter Account No:");
                // int pin = Integer.parseInt(JOptionPane.showInputDialog("Enter PIN:"));
                JPasswordField pf = new JPasswordField();
                int ok = JOptionPane.showConfirmDialog(null, pf, "Enter PIN", JOptionPane.OK_CANCEL_OPTION);
                int pin = -1;
                if (ok == JOptionPane.OK_OPTION) {
                    pin = Integer.parseInt(new String(pf.getPassword()));
                }
                Double bal = bank.checkBalance(acc, pin);
                if (bal != null)
                    JOptionPane.showMessageDialog(frame, "💰 Balance: " + bal);
                else
                    JOptionPane.showMessageDialog(frame, "❌ Invalid Details!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        transferBtn.addActionListener(e -> {
            try {
                String from = JOptionPane.showInputDialog("From Account:");
                String to = JOptionPane.showInputDialog("To Account:");
                double amt = Double.parseDouble(JOptionPane.showInputDialog("Amount:"));
                // int pin = Integer.parseInt(JOptionPane.showInputDialog("PIN:"));
                JPasswordField pf = new JPasswordField();
                int ok = JOptionPane.showConfirmDialog(null, pf, "Enter PIN", JOptionPane.OK_CANCEL_OPTION);
                int pin = -1;
                if (ok == JOptionPane.OK_OPTION) {
                    pin = Integer.parseInt(new String(pf.getPassword()));
                }
                if (bank.transfer(from, to, amt, pin))
                    JOptionPane.showMessageDialog(frame, "✅ Transfer Done!");
                else
                    JOptionPane.showMessageDialog(frame, "❌ Failed!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error!");
            }
        });

        exitBtn.addActionListener(e -> System.exit(0));

        frame.add(panel);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new BankUI();
    }
}