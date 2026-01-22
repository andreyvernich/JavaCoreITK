import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentBank {

    private final ConcurrentMap<Integer, BankAccount> accounts = new ConcurrentHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger();

    public BankAccount createAccount(double initialBalance) {
        int id = idCounter.incrementAndGet();
        BankAccount account = new BankAccount(initialBalance);
        accounts.put(id, account);
        return account;
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        BankAccount first = from;
        BankAccount second = to;

        if (from.getId().compareTo(to.getId()) > 0) {
            first = to;
            second = from;
        }

        first.lock.lock();
        try {
            second.lock.lock();
            try {
                from.withdraw(amount);
                to.deposit(amount);
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
    }

    public double getTotalBalance() {
        double total = 0;
        for (BankAccount account : accounts.values()) {
            total += account.getBalance();
        }
        return total;
    }
}
