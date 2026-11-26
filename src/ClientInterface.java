import exceptions.*;
import model.BankAccount;
import model.CheckingAccount;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ClientInterface {

    private final List<BankAccount> accounts = new ArrayList<>();

    private final Scanner scanner = new Scanner(System.in);

    private long nextAccountNumber = 100001L;

    private List<String> options = List.of(
            "1 - Create account",
            "2 - Delete account",
            "3 - Make account deposit",
            "4 - Make account withdrawal",
            "5 - Print account info",
            "6 - Exit"
    );

    public void start() throws IOException {

        String option;
        while (true) {
            printMainMenu();
            option = scanner.next();

            try {
                switch (Integer.parseInt(option)) {
                    case 1:
                        addNewAccount();
                        break;
                    case 2:
                        deleteAccount();
                        break;
                    case 3:
                        deposit();
                        break;
                    case 4:
                        withdraw();
                        break;
                    case 5:
                        printInfo();
                        break;
                    case 6:
                        return;
                    default:
                        // Please enter a valid choice (1 thru 6)
                        System.err.println("Error: Please enter a valid choice (1 thru 6)\n");
                }
            } catch (AccountException e) {
                System.err.println("Error: " + e.getMessage() + "\n");
            } catch (NumberFormatException e) {
                System.err.println("Error: Please enter a valid number (1 thru 6)\n");
            }
        }

    }

    private void printMainMenu() throws IOException {
        System.out.println("\n****************");
        System.out.println("Banking system: ");
        System.out.println("****************");
        options.forEach(System.out::println);
        System.out.print("\n>>> Choose your option: ");
    }

    private void addNewAccount() {

        /*
         * В даному методі ви повинні передбачити перевірки для
         * коректності полів нового акаунту та створити новий акаунт, якщо всі дані
         * є коректними
         */

        System.out.println("\n****************");
        System.out.println("Creating new account: ");
        System.out.println("****************");

        System.out.print(">>> Enter customer name: ");
        var name = scanner.next();
        System.out.print(">>> Enter user id: ");
        var userId = parseUserId(scanner.next());
        System.out.print(">>> Enter user password: ");
        String password = scanner.next();
        System.out.print(">>> Confirm password: ");
        String confirmPassword = scanner.next();

        if (findAccountById(userId) != null) {
            throw new DuplicateUserIdException("Акаунт з таким userId вже існує");
        }
        if (password.length() < 8 || !password.matches(".*\\d.*")) {
            throw new InvalidPasswordException("Пароль має містити щонайменше 8 символів і хоча б одну цифру");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidPasswordException("Пароль та підтвердження паролю не збігаються");
        }

        CheckingAccount account = new CheckingAccount(name, nextAccountNumber++, userId, password);
        accounts.add(account);
        System.out.println("Account successfully created!");

    }

    private void deleteAccount() {

        /*
         * В даному методі ви повинні передбачити перевірки для
         * коректності полів для видалення акаунту та видалити акаунт
         */

        System.out.println("\n****************");
        System.out.println("Deleting account: ");
        System.out.println("****************");

        System.out.print(">>> Enter user id: ");
        var userId = parseUserId(scanner.next());
        System.out.print(">>> Enter user password: ");
        var password = scanner.next();

        BankAccount account = authenticate(userId, password);
        if (account.getAccountBalance() != 0.0) {
            throw new NonZeroBalanceException("Неможливо видалити рахунок з ненульовим балансом");
        }

        accounts.remove(account);
        System.out.println("Account successfully deleted!");
    }

    private void deposit() {

        /*
         * В даному методі ви повинні передбачити перевірки для
         * коректності полів та зробити внесок
         */

        System.out.println("\n****************");
        System.out.println("Making a deposit: ");
        System.out.println("****************");

        System.out.print(">>> Enter user id: ");
        var userId = parseUserId(scanner.next());
        System.out.print(">>> Enter user password: ");
        var password = scanner.next();
        System.out.print(">>> Enter amount: ");
        var amount = parseAmount(scanner.next());

        BankAccount account = authenticate(userId, password);
        account.deposit(amount);
        System.out.println("Deposit successful! New balance: " + account.getAccountBalance());
    }

    private void withdraw() {

        /*
         * В даному методі ви повинні передбачити перевірки для
         * коректності полів та зробити зняття коштів
         */

        System.out.println("\n****************");
        System.out.println("Making a withdrawal: ");
        System.out.println("****************");

        System.out.print(">>> Enter user id: ");
        var userId = parseUserId(scanner.next());
        System.out.print(">>> Enter user password: ");
        var password = scanner.next();
        System.out.print(">>> Enter amount: ");
        var amount = parseAmount(scanner.next());

        BankAccount account = authenticate(userId, password);
        account.withdraw(amount);
        System.out.println("Withdrawal successful! New balance: " + account.getAccountBalance());
    }

    private void printInfo() {

        /*
         * Даний метод виводить інформацію щодо рахунку. Ви
         * повинні перевірити наявність рахунку та вивести інформацію
         * стосовно нього
         */

        System.out.println("\n****************");
        System.out.println("Printing account info: ");
        System.out.println("****************");

        System.out.print(">>> Enter user id: ");
        var userId = parseUserId(scanner.next());
        System.out.print(">>> Enter user password: ");
        var password = scanner.next();

        BankAccount account = authenticate(userId, password);

        System.out.println("\nAccount info: ");

        System.out.println(" - customer name: " + account.getCustomerName());
        System.out.println(" - account balance: " + account.getAccountBalance());
        System.out.println(" - account type: Checking");
        if (account instanceof CheckingAccount checkingAccount) {
            System.out.println(" - account daily withdrawal limit: " + checkingAccount.getDailyWithdrawalLimit());
        }

        System.out.print("\nPress Enter to return to main menu...");

        try {
            System.in.read();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private BankAccount findAccountById(Long userId) {
        for (BankAccount account : accounts) {
            if (account.getUserId().equals(userId)) {
                return account;
            }
        }
        return null;
    }

    private BankAccount authenticate(Long userId, String password) {
        BankAccount account = findAccountById(userId);
        if (account == null) {
            throw new AccountNotFoundException("Рахунок з таким userId не знайдено");
        }
        if (!account.getUserPassword().equals(password)) {
            throw new InvalidPasswordException("Невірний пароль");
        }
        return account;
    }

    private Long parseUserId(String input) {
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException e) {
            throw new AccountException("userId має бути цілим числом");
        }
    }

    private double parseAmount(String input) {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Сума має бути числом");
        }
    }
}
