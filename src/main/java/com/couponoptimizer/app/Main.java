
package com.couponoptimizer.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponType;
import com.couponoptimizer.model.Product;
import com.couponoptimizer.model.CouponOption;
import com.couponoptimizer.model.RecommendationResult;

import com.couponoptimizer.service.ProductCatalog;
import com.couponoptimizer.service.CouponRecommendationService;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ProductCatalog catalog = new ProductCatalog();

        List<CartItem> cart = new ArrayList<>();

        // Display available products
        System.out.println("\n========== AVAILABLE PRODUCTS ==========");

        System.out.printf("%-5s %-18s %-18s %s%n",
                "ID", "Product", "Category", "Price");

        for (Product product : catalog.getProducts()) {

            System.out.printf("%-5d %-18s %-18s Rs. %s%n",
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPrice());
        }

        System.out.println("========================================");

        // Customer selects products
        while (true) {

            System.out.print("\nEnter product ID (0 to checkout): ");
            int id = scanner.nextInt();

            if (id == 0) {
                break;
            }

            Product selectedProduct = catalog.getProductById(id);

            if (selectedProduct == null) {
                System.out.println("Invalid product ID.");
                continue;
            }

            System.out.print("Enter quantity: ");
            int quantity = scanner.nextInt();

            if (quantity <= 0) {
                System.out.println("Quantity must be greater than zero.");
                continue;
            }

            cart.add(new CartItem(
                    selectedProduct.getName(),
                    selectedProduct.getCategory(),
                    selectedProduct.getPrice(),
                    quantity
            ));

            System.out.println(selectedProduct.getName()
                    + " added to cart!");
        }

        // Check empty cart
        if (cart.isEmpty()) {
            System.out.println("\nYour cart is empty.");
            scanner.close();
            return;
        }

        // Calculate cart total
        BigDecimal cartTotal = BigDecimal.ZERO;

        System.out.println("\n========== YOUR CART ==========");

        for (CartItem item : cart) {

            System.out.println(item.getName()
                    + " | Quantity: " + item.getQuantity()
                    + " | Subtotal: Rs. " + item.getSubtotal());

            cartTotal = cartTotal.add(item.getSubtotal());
        }

        System.out.println("--------------------------------");
        System.out.println("Cart Total: Rs. " + cartTotal);

        // Available coupons
        List<Coupon> coupons = new ArrayList<>();

        coupons.add(new Coupon("SAVE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("500"),
                null, null, null, false));

        coupons.add(new Coupon("FLAT100", CouponType.FLAT,
                new BigDecimal("100"), new BigDecimal("500"),
                null, null, null, false));

        coupons.add(new Coupon("GROCERY20", CouponType.PERCENTAGE,
                new BigDecimal("20"), new BigDecimal("300"),
                "Grocery", null, null, false));

        coupons.add(new Coupon("PERSONAL15", CouponType.PERCENTAGE,
                new BigDecimal("15"), new BigDecimal("200"),
                "Personal Care", null, null, false));

        coupons.add(new Coupon("EXPIRED50", CouponType.FLAT,
                new BigDecimal("50"), new BigDecimal("100"),
                null, null, LocalDate.of(2026, 12, 10), false));

        // Generate coupon recommendations
        CouponRecommendationService service =
                new CouponRecommendationService();

        RecommendationResult result = service.recommendCoupons(
                cart, coupons, LocalDate.now());

        // Display eligible coupon options
        System.out.println("\n========== AVAILABLE COUPON OPTIONS ==========");

        List<CouponOption> options = result.getCouponOptions();

        if (options.isEmpty()) {

            System.out.println("No eligible coupons available.");

        } else {

            for (int i = 0; i < options.size(); i++) {

                CouponOption option = options.get(i);

                System.out.println("\nOption " + (i + 1));
                System.out.println("Coupon: "
                        + option.getCoupon().getCode());

                System.out.println("Discount: Rs. "
                        + option.getDiscount());

                System.out.println("Final Payable: Rs. "
                        + option.getFinalPayable());
            }
        }

        // Display rejected coupons
        System.out.println("\n========== REJECTED COUPONS ==========");

        if (result.getRejectedCoupons().isEmpty()) {

            System.out.println("No rejected coupons.");

        } else {

            result.getRejectedCoupons().forEach((code, reason) ->
                    System.out.println(code + " -> " + reason));
        }

        // Ask customer to select one coupon
        CouponOption selectedOption = null;

        if (!options.isEmpty()) {

            System.out.println("\n======================================");
            System.out.println("You can apply only ONE coupon.");
            System.out.println("Enter 0 if you don't want any coupon.");

            while (true) {

                System.out.print("\nSelect coupon option: ");
                int choice = scanner.nextInt();

                if (choice == 0) {
                    break;
                }

                if (choice >= 1 && choice <= options.size()) {
                    selectedOption = options.get(choice - 1);
                    break;
                }

                System.out.println("Invalid selection. Try again.");
            }
        }

        // Ask for confirmation
        BigDecimal finalPayable = cartTotal;
        BigDecimal totalSavings = BigDecimal.ZERO;

        if (selectedOption != null) {

            System.out.println("\nYou selected: "
                    + selectedOption.getCoupon().getCode());

            System.out.println("Discount: Rs. "
                    + selectedOption.getDiscount());

            System.out.println("Amount to pay: Rs. "
                    + selectedOption.getFinalPayable());

            System.out.print("\nConfirm applying this coupon? (Y/N): ");

            String confirmation = scanner.next();

            if (confirmation.equalsIgnoreCase("Y")) {

                totalSavings = selectedOption.getDiscount();
                finalPayable = selectedOption.getFinalPayable();

                System.out.println("\nCoupon successfully applied!");

            } else {

                System.out.println("\nCoupon not applied.");
                System.out.println("Original cart amount retained.");
            }
        }

        // Final bill
        System.out.println("\n======================================");
        System.out.println("              FINAL BILL");
        System.out.println("======================================");

        System.out.println("Cart Total: Rs. " + cartTotal);

        System.out.println("Coupon Savings: Rs. " + totalSavings);

        System.out.println("Final Payable: Rs. " + finalPayable);

        System.out.println("======================================");
        System.out.println("          THANK YOU FOR SHOPPING!");
        System.out.println("======================================");

        scanner.close();
    }
}
