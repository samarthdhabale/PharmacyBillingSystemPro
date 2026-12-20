
package pharmacy;

public class BillingBackend {

    public double calculateItemTotal(int quantity, double price) {

        if (quantity <= 0 || price < 0) {
            throw new IllegalArgumentException(
                "Quantity must be positive and price cannot be negative."
            );
        }

        return quantity * price;
    }

    public double calculateGrandTotal(double[] itemTotals) {

        double total = 0;

        for (double amount : itemTotals) {
            total += amount;
        }

        return total;
    }
}
