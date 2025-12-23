import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class MyAccount {
    private double balance;
    private final Lock lock = new ReentrantLock();

    public MyAccount(double startBalance) {
        this.balance = startBalance;
    }

    public void deposit(double amount) {
        lock.lock();
        try {
            balance += amount;
            System.out.println("Депозит: +" + amount + " руб. | Баланс: " + balance + " руб.");
        } finally {
            lock.unlock();
        }
    }

    public void withdraw(double amount) {
        lock.lock();
        try {
            if (balance >= amount) {
                balance -= amount;
                System.out.println("Снятие: -" + amount + " руб. | Остаток: " + balance + " руб.");
            } else {
                System.out.println("Ошибка: недостаточно средств для снятия " + amount +
                        " руб. Доступно: " + balance + " руб.");
            }
        } finally {
            lock.unlock();
        }
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public boolean hasEnough(double amount) {
        lock.lock();
        try {
            return balance >= amount;
        } finally {
            lock.unlock();
        }
    }
}

class MoneyThread extends Thread {
    private final MyAccount account;
    private final Random random = new Random();
    private final int operationsCount;

    public MoneyThread(MyAccount account, int operationsCount) {
        this.account = account;
        this.operationsCount = operationsCount;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < operationsCount; i++) {
                double amount = 100 + random.nextInt(901);
                account.deposit(amount);
                Thread.sleep(500 + random.nextInt(1000));
            }
            System.out.println("Поток пополнения завершил работу");
        } catch (InterruptedException e) {
            System.out.println("Поток пополнения прерван");
            Thread.currentThread().interrupt();
        }
    }
}

public class Main {
    public static void main(String[] args) {
        MyAccount account = new MyAccount(500);
        double targetAmount = 3000;
        MoneyThread moneyThread = new MoneyThread(account, 10);

        System.out.println("Начало работы банковской системы");
        System.out.println("Начальный баланс: " + account.getBalance() + " руб.");
        System.out.println("Цель накопления: " + targetAmount + " руб.");

        moneyThread.start();

        try {
            moneyThread.join();

            double finalBalance = account.getBalance();
            System.out.println("\nИтоговый баланс: " + finalBalance + " руб.");

            if (finalBalance >= targetAmount) {
                account.withdraw(targetAmount);
                System.out.println("Успешно сняли " + targetAmount + " руб.");

                double remaining = account.getBalance();
                if (remaining > 0) {
                    account.withdraw(remaining);
                    System.out.println("Сняли остаток: " + remaining + " руб.");
                }
            } else {
                System.out.println("Не удалось накопить " + targetAmount + " руб.");
                System.out.println("Максимально доступно: " + finalBalance + " руб.");
                account.withdraw(finalBalance);
            }

            System.out.println("Финальный баланс: " + account.getBalance() + " руб.");

        } catch (InterruptedException e) {
            System.out.println("Работа программы прервана");
            Thread.currentThread().interrupt();
        }
    }
}