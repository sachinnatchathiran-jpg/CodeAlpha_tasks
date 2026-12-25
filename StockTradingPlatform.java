import java.io.*;
import java.util.*;

public class StockTradingPlatform {
    static class Stock {
        final String symbol, name;
        double price;
        Stock(String symbol, String name, double price) {
            this.symbol = symbol; this.name = name; this.price = price;
        }
    }

    static class User {
        double cash = 100000;
        final Map<String, Integer> holdings = new TreeMap<>();
        final List<String> transactions = new ArrayList<>();
        final List<Double> history = new ArrayList<>();

        boolean buy(Stock s, int qty) {
            double cost = s.price * qty;
            if (qty <= 0 || cost > cash) return false;
            cash -= cost;
            holdings.merge(s.symbol, qty, Integer::sum);
            transactions.add(String.format("BUY %d %s @ %.2f", qty, s.symbol, s.price));
            return true;
        }

        boolean sell(Stock s, int qty) {
            int owned = holdings.getOrDefault(s.symbol, 0);
            if (qty <= 0 || qty > owned) return false;
            cash += s.price * qty;
            if (owned == qty) holdings.remove(s.symbol);
            else holdings.put(s.symbol, owned - qty);
            transactions.add(String.format("SELL %d %s @ %.2f", qty, s.symbol, s.price));
            return true;
        }
    }

    static final String FILE = "portfolio.txt";
    static final Map<String, Stock> market = new LinkedHashMap<>();
    static final User user = new User();
    static final Scanner in = new Scanner(System.in);
    static final Random random = new Random();

    static void addStock(String symbol, String name, double price) {
        market.put(symbol, new Stock(symbol, name, price));
    }

    static String ask(String msg) {
        System.out.print(msg);
        if (!in.hasNextLine()) { save(); System.exit(0); }
        return in.nextLine().trim();
    }

    static void showMarket() {
        System.out.printf("%n%-6s %-12s %10s%n", "Code", "Company", "Price");
        for (Stock s : market.values())
            System.out.printf("%-6s %-12s %10.2f%n", s.symbol, s.name, s.price);
    }

    static void trade(boolean buying) {
        showMarket();
        Stock s = market.get(ask("Stock code: ").toUpperCase());
        if (s == null) { System.out.println("Unknown stock."); return; }
        try {
            int qty = Integer.parseInt(ask("Quantity: "));
            boolean ok = buying ? user.buy(s, qty) : user.sell(s, qty);
            System.out.println(ok ? "Success." : "Failed: check quantity or balance.");
            if (ok) save();
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    static double totalValue() {
        double total = user.cash;
        for (Map.Entry<String, Integer> h : user.holdings.entrySet())
            total += market.get(h.getKey()).price * h.getValue();
        return total;
    }

    static void portfolio() {
        System.out.printf("%nCash: %.2f%n", user.cash);
        user.holdings.forEach((code, qty) -> System.out.printf("%s x %d = %.2f%n",
                code, qty, market.get(code).price * qty));
        double total = totalValue();
        System.out.printf("Total value: %.2f | Profit/Loss: %.2f%n", total, total - 100000);
        System.out.println("Performance over time:");
        for (int i = 0; i < user.history.size(); i++)
            System.out.printf("  Day %d: %.2f%n", i + 1, user.history.get(i));
        System.out.println("Transactions:");
        user.transactions.forEach(t -> System.out.println("  " + t));
    }

    static void nextDay() {
        for (Stock s : market.values())
            s.price *= 1 + (random.nextDouble() * 0.10 - 0.05);
        user.history.add(totalValue());
        save();
        showMarket();
    }

    static void save() {
        try (PrintWriter out = new PrintWriter(FILE)) {
            out.println("CASH|" + user.cash);
            market.values().forEach(s -> out.println("PRICE|" + s.symbol + "|" + s.price));
            user.holdings.forEach((k, v) -> out.println("HOLD|" + k + "|" + v));
            user.history.forEach(v -> out.println("HIST|" + v));
            user.transactions.forEach(t -> out.println("TXN|" + t));
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    static void load() {
        File file = new File(FILE);
        if (!file.exists()) return;
        try (Scanner f = new Scanner(file)) {
            while (f.hasNextLine()) {
                String[] p = f.nextLine().split("\\|");
                switch (p[0]) {
                    case "CASH": user.cash = Double.parseDouble(p[1]); break;
                    case "PRICE": market.get(p[1]).price = Double.parseDouble(p[2]); break;
                    case "HOLD": user.holdings.put(p[1], Integer.parseInt(p[2])); break;
                    case "HIST": user.history.add(Double.parseDouble(p[1])); break;
                    case "TXN": user.transactions.add(p[1]); break;
                }
            }
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        addStock("TCS", "TCS", 3500);
        addStock("INFY", "Infosys", 1500);
        addStock("REL", "Reliance", 2800);
        addStock("HDFC", "HDFC Bank", 1650);
        load();
        while (true) {
            switch (ask("\n1.Market 2.Buy 3.Sell 4.Portfolio 5.Next day 6.Exit\nChoice: ")) {
                case "1": showMarket(); break;
                case "2": trade(true); break;
                case "3": trade(false); break;
                case "4": portfolio(); break;
                case "5": nextDay(); break;
                case "6": save(); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }
}
