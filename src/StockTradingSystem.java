
import java.io.*;
import java.util.*;
import java.text.DecimalFormat;

class Stock implements Serializable {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public void adjustPrice() {
        Random rand = new Random();
        double changePercent = (rand.nextDouble() * 0.10) - 0.05;
        this.price += this.price * changePercent;
        if (this.price < 0.01) this.price = 0.01;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return String.format("%-6s | %-20s | $%.2f", symbol, name, price);
    }
}

class Portfolio implements Serializable {
    private double balance;
    private Map<String, Integer> holdings;

    private static final DecimalFormat df = new DecimalFormat("0.00");

    public Portfolio(double startingBalance) {
        this.balance = startingBalance;
        this.holdings = new HashMap<>();
    }

    public double getBalance() {
        return balance;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public void buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost > balance) {
            System.out.println("❌ Insufficient funds! You need $" + df.format(cost));
        } else {
            balance -= cost;
            holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
            System.out.println("✅ Successfully bought " + quantity + " shares of " + stock.getName());
        }
    }

    public void sellStock(Stock stock, int quantity) {
        String symbol = stock.getSymbol();
        if (!holdings.containsKey(symbol) || holdings.get(symbol) < quantity) {
            System.out.println("❌ You don't own enough shares to sell.");
        } else {
            double revenue = stock.getPrice() * quantity;
            balance += revenue;
            int currentQty = holdings.get(symbol);
            if (currentQty == quantity) {
                holdings.remove(symbol);
            } else {
                holdings.put(symbol, currentQty - quantity);
            }
            System.out.println("✅ Sold " + quantity + " shares for $" + df.format(revenue));
        }
    }

    public void printPerformance(Market market) {
        System.out.println("\n--- 💼 PORTFOLIO PERFORMANCE ---");
        System.out.println("Cash Balance: $" + df.format(balance));
        System.out.println("Holdings:");

        double totalAssetValue = 0;

        if (holdings.isEmpty()) {
            System.out.println("  (No stocks owned)");
        } else {
            System.out.printf("  %-6s | %-10s | %-10s | %-10s%n", "Symbol", "Qty", "Price", "Value");
            System.out.println("  ----------------------------------------------");
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                String symbol = entry.getKey();
                int qty = entry.getValue();
                Stock stock = market.getStock(symbol);
                if (stock != null) {
                    double currentValue = stock.getPrice() * qty;
                    totalAssetValue += currentValue;
                    System.out.printf("  %-6s | %-10d | $%-9.2f | $%-9.2f%n",
                            symbol, qty, stock.getPrice(), currentValue);
                }
            }
        }

        System.out.println("----------------------------------------------");
        System.out.println("Total Portfolio Value: $" + df.format(totalAssetValue + balance));
    }
}

class Market {
    private List<Stock> stocks;

    public Market() {
        stocks = new ArrayList<>();
        initializeMarket();
    }

    private void initializeMarket() {
        stocks.add(new Stock("AAPL", "Apple Inc.", 150.00));
        stocks.add(new Stock("GOOGL", "Alphabet Inc.", 2800.00));
        stocks.add(new Stock("TSLA", "Tesla Inc.", 700.00));
        stocks.add(new Stock("AMZN", "Amazon.com", 3300.00));
        stocks.add(new Stock("MSFT", "Microsoft", 299.00));
    }

    public void displayMarket() {
        System.out.println("\n--- 📈 MARKET DATA ---");
        System.out.printf("%-6s | %-20s | %s%n", "Symbol", "Company Name", "Price");
        System.out.println("------------------------------------------");
        for (Stock s : stocks) {
            System.out.println(s);
        }
    }

    public Stock getStock(String symbol) {
        for (Stock s : stocks) {
            if (s.getSymbol().equalsIgnoreCase(symbol)) {
                return s;
            }
        }
        return null;
    }

    public void simulateMarketChange() {
        for(Stock s : stocks) {
            s.adjustPrice();
        }
        System.out.println("\n🌐 Market prices have been updated!");
    }
}

public class StockTradingSystem {
    private static final String FILE_NAME = "portfolio_data.ser";
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Market market = new Market();
        Portfolio portfolio = loadPortfolio();

        if (portfolio == null) {
            portfolio = new Portfolio(10000.00);
            System.out.println("🆕 New User Created with $10,000.00 balance.");
        } else {
            System.out.println("💾 Portfolio Loaded successfully.");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n=== 🏛 STOCK TRADING DASHBOARD ===");
            System.out.println("Enter 1 to View Market Data");
            System.out.println("Enter 2 to Buy Stock");
            System.out.println("Enter 3 to Sell Stock");
            System.out.println("Enter 4 to View Portfolio");
            System.out.println("Enter 5 to Simulate Next Day (Update Prices)");
            System.out.println("Enter 6 to Save & Exit");
            System.out.print("Choose an option: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    market.displayMarket();
                    break;
                case 2:
                    handleTransaction(portfolio, market, true);
                    break;
                case 3:
                    handleTransaction(portfolio, market, false);
                    break;
                case 4:
                    portfolio.printPerformance(market);
                    break;
                case 5:
                    market.simulateMarketChange();
                    break;
                case 6:
                    savePortfolio(portfolio);
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid Option.");
            }
        }
    }

    private static void handleTransaction(Portfolio portfolio, Market market, boolean isBuy) {
        System.out.print("Enter Stock Symbol (e.g., AAPL): ");
        String symbol = scanner.nextLine().toUpperCase();
        Stock stock = market.getStock(symbol);

        if (stock == null) {
            System.out.println("❌ Stock not found.");
            return;
        }

        System.out.println("Current Price of " + stock.getName() + ": $" + String.format("%.2f", stock.getPrice()));
        System.out.print("Enter Quantity to " + (isBuy ? "buy" : "sell") + ": ");

        int qty;
        try {
            qty = Integer.parseInt(scanner.nextLine());
            if (qty <= 0) {
                System.out.println("❌ Quantity must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number.");
            return;
        }

        if (isBuy) {
            portfolio.buyStock(stock, qty);
        } else {
            portfolio.sellStock(stock, qty);
        }
    }

    private static void savePortfolio(Portfolio portfolio) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(portfolio);
            System.out.println("✅ Portfolio data saved to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("❌ Error saving data: " + e.getMessage());
        }
    }

    private static Portfolio loadPortfolio() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (Portfolio) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("⚠️ Could not load previous data. Starting fresh.");
            return null;
        }
    }
}