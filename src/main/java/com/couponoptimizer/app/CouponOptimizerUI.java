package com.couponoptimizer.app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.couponoptimizer.model.Product;
import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponType;
import com.couponoptimizer.model.CouponOption;
import com.couponoptimizer.model.RecommendationResult;
import com.couponoptimizer.service.ProductCatalog;
import com.couponoptimizer.service.CouponRecommendationService;

public class CouponOptimizerUI extends JFrame {

    private ProductCatalog catalog;
    private CouponRecommendationService recommendationService;

    private List<CartItem> cart;
    private List<Coupon> coupons;

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JPanel cartPanel;
    private JPanel checkoutPanel;
    private JPanel confirmationPanel;

    private JLabel cartLabel;
    private CouponOption selectedOption;

    // Details retained while the confirmation page is displayed.
    private String currentOrderId;
    private BigDecimal completedCartTotal;
    private BigDecimal completedDiscount;
    private BigDecimal completedFinalPayable;
    private String completedCouponCode;
    private List<CartItem> completedItems;

    public CouponOptimizerUI() {

        catalog = new ProductCatalog();
        recommendationService = new CouponRecommendationService();

        cart = new ArrayList<>();
        coupons = new ArrayList<>();

        // SAMPLE COUPONS
        coupons.add(new Coupon(
                "SAVE10",
                CouponType.PERCENTAGE,
                new BigDecimal("10"),
                new BigDecimal("500"),
                null, null, null, false
        ));

        coupons.add(new Coupon(
                "FLAT100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("500"),
                null, null, null, false
        ));

        coupons.add(new Coupon(
                "GROCERY20",
                CouponType.PERCENTAGE,
                new BigDecimal("20"),
                new BigDecimal("300"),
                "Grocery", null, null, false
        ));

        coupons.add(new Coupon(
                "EXPIRED50",
                CouponType.FLAT,
                new BigDecimal("50"),
                new BigDecimal("100"),
                null, null,
                LocalDate.of(2026, 12, 10),
                false
        ));

        setTitle("CouponOptimizer - Smart Shopping");
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        createShoppingPage();
        createCartPage();
        createCheckoutPage();
        createOrderConfirmationPage();

        add(mainPanel);
        cardLayout.show(mainPanel, "SHOPPING");
    }

    // ==================================================
    // SHOPPING PAGE
    // ==================================================

    private void createShoppingPage() {

        JPanel shoppingPage = new JPanel(new BorderLayout(15, 15));
        shoppingPage.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("CouponOptimizer");
        heading.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Smart Shopping. Better Savings.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        titlePanel.add(heading);
        titlePanel.add(subtitle);

        JButton cartButton = new JButton("View Cart");

        cartLabel = new JLabel("Cart: 0 items");
        cartLabel.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel cartControls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cartControls.add(cartLabel);
        cartControls.add(cartButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titlePanel, BorderLayout.WEST);
        topPanel.add(cartControls, BorderLayout.EAST);
        shoppingPage.add(topPanel, BorderLayout.NORTH);

        // PRODUCT CARDS
        JPanel productPanel = new JPanel(new GridLayout(0, 3, 18, 18));
        productPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        for (Product product : catalog.getProducts()) {

            JPanel card = new JPanel(new BorderLayout(10, 12));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220)),
                    new EmptyBorder(18, 15, 18, 15)
            ));

            JLabel name = new JLabel(product.getName());
            name.setFont(new Font("Arial", Font.BOLD, 19));

            JLabel category = new JLabel(product.getCategory());
            category.setForeground(Color.GRAY);

            JLabel price = new JLabel("Rs. " + product.getPrice());
            price.setFont(new Font("Arial", Font.BOLD, 17));

            JPanel details = new JPanel(new GridLayout(3, 1, 5, 5));
            details.setBackground(Color.WHITE);
            details.add(name);
            details.add(category);
            details.add(price);

            // QUANTITY SELECTOR
            final int[] quantity = {0};

            JLabel quantityLabel = new JLabel("0", SwingConstants.CENTER);
            JButton minusButton = new JButton("−");
            JButton plusButton = new JButton("+");
            JButton addButton = new JButton("+ Add to Cart");
            addButton.setEnabled(false);

            JPanel quantityPanel = new JPanel(
                    new FlowLayout(FlowLayout.CENTER, 12, 5));
            quantityPanel.setBackground(Color.WHITE);

            minusButton.addActionListener(e -> {
                if (quantity[0] > 0) {
                    quantity[0]--;
                    quantityLabel.setText(String.valueOf(quantity[0]));
                    addButton.setEnabled(quantity[0] > 0);
                }
            });

            plusButton.addActionListener(e -> {
                quantity[0]++;
                quantityLabel.setText(String.valueOf(quantity[0]));
                addButton.setEnabled(true);
            });

            quantityPanel.add(minusButton);
            quantityPanel.add(quantityLabel);
            quantityPanel.add(plusButton);

            // ADD TO CART
            addButton.addActionListener(e -> {

                if (quantity[0] <= 0) {
                    JOptionPane.showMessageDialog(
                            this, "Please select a quantity first!");
                    return;
                }

                int selectedQuantity = quantity[0];
                addProductToCart(product, selectedQuantity);

                JOptionPane.showMessageDialog(
                        this,
                        selectedQuantity + " x " + product.getName()
                                + " added to cart!"
                );

                // Reset quantity to zero after adding.
                quantity[0] = 0;
                quantityLabel.setText("0");
                addButton.setEnabled(false);
            });

            JPanel bottomPanel = new JPanel(new BorderLayout(5, 8));
            bottomPanel.setBackground(Color.WHITE);
            bottomPanel.add(quantityPanel, BorderLayout.CENTER);
            bottomPanel.add(addButton, BorderLayout.SOUTH);

            card.add(details, BorderLayout.NORTH);
            card.add(bottomPanel, BorderLayout.SOUTH);
            productPanel.add(card);
        }

        JScrollPane scrollPane = new JScrollPane(productPanel);
        scrollPane.setBorder(null);
        shoppingPage.add(scrollPane, BorderLayout.CENTER);

        cartButton.addActionListener(e -> {
            refreshCartPage();
            cardLayout.show(mainPanel, "CART");
        });

        mainPanel.add(shoppingPage, "SHOPPING");
    }

    // ==================================================
    // ADD PRODUCT TO CART
    // ==================================================

    private void addProductToCart(Product product, int quantity) {

        for (int i = 0; i < cart.size(); i++) {

            CartItem item = cart.get(i);

            if (item.getName().equals(product.getName())) {

                CartItem updatedItem = new CartItem(
                        item.getName(),
                        item.getCategory(),
                        item.getUnitPrice(),
                        item.getQuantity() + quantity
                );

                cart.set(i, updatedItem);
                updateCartLabel();
                return;
            }
        }

        cart.add(new CartItem(
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                quantity
        ));

        updateCartLabel();
    }

    // ==================================================
    // CART PAGE
    // ==================================================

    private void createCartPage() {

        cartPanel = new JPanel(new BorderLayout(15, 15));
        cartPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        mainPanel.add(cartPanel, "CART");
    }

    private void refreshCartPage() {

        cartPanel.removeAll();

        JLabel heading = new JLabel("Your Shopping Cart");
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        JButton backButton = new JButton("← Back to Shopping");
        backButton.addActionListener(e ->
                cardLayout.show(mainPanel, "SHOPPING"));

        JPanel header = new JPanel(new BorderLayout());
        header.add(heading, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);
        cartPanel.add(header, BorderLayout.NORTH);

        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));

        if (cart.isEmpty()) {

            JLabel emptyLabel = new JLabel("Your cart is empty!");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 20));
            itemsPanel.add(emptyLabel);

        } else {

            for (int i = 0; i < cart.size(); i++) {

                final int index = i;
                CartItem item = cart.get(i);

                JPanel itemPanel = new JPanel(new BorderLayout(15, 10));
                itemPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220)),
                        new EmptyBorder(15, 15, 15, 15)
                ));
                itemPanel.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 100));

                JLabel name = new JLabel(item.getName());
                name.setFont(new Font("Arial", Font.BOLD, 17));

                JLabel category = new JLabel(item.getCategory());
                JLabel unitPrice = new JLabel(
                        "Unit Price: Rs. " + item.getUnitPrice());

                JPanel details = new JPanel(new GridLayout(3, 1, 3, 3));
                details.add(name);
                details.add(category);
                details.add(unitPrice);

                JButton minus = new JButton("−");
                JButton plus = new JButton("+");

                JLabel quantityLabel = new JLabel(
                        String.valueOf(item.getQuantity()));

                JButton removeButton = new JButton("Remove");

                JPanel controls = new JPanel(
                        new FlowLayout(FlowLayout.RIGHT));
                controls.add(minus);
                controls.add(quantityLabel);
                controls.add(plus);
                controls.add(removeButton);

                minus.addActionListener(e -> {
                    if (item.getQuantity() > 1) {
                        cart.set(index, new CartItem(
                                item.getName(),
                                item.getCategory(),
                                item.getUnitPrice(),
                                item.getQuantity() - 1
                        ));
                        refreshCartPage();
                        updateCartLabel();
                    }
                });

                plus.addActionListener(e -> {
                    cart.set(index, new CartItem(
                            item.getName(),
                            item.getCategory(),
                            item.getUnitPrice(),
                            item.getQuantity() + 1
                    ));
                    refreshCartPage();
                    updateCartLabel();
                });

                removeButton.addActionListener(e -> {
                    cart.remove(index);
                    refreshCartPage();
                    updateCartLabel();
                });

                JLabel subtotal = new JLabel(
                        "Subtotal: Rs. " + item.getSubtotal());
                subtotal.setFont(new Font("Arial", Font.BOLD, 15));

                itemPanel.add(details, BorderLayout.WEST);
                itemPanel.add(controls, BorderLayout.CENTER);
                itemPanel.add(subtotal, BorderLayout.EAST);

                itemsPanel.add(itemPanel);
                itemsPanel.add(Box.createVerticalStrut(12));
            }
        }

        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setBorder(null);
        cartPanel.add(scrollPane, BorderLayout.CENTER);

        BigDecimal total = calculateCartTotal();

        JLabel totalLabel = new JLabel("Cart Total: Rs. " + total);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 21));

        JButton checkoutButton = new JButton("Proceed to Checkout");
        checkoutButton.setEnabled(!cart.isEmpty());
        checkoutButton.addActionListener(e -> showCheckoutPage());

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(checkoutButton, BorderLayout.EAST);

        cartPanel.add(bottomPanel, BorderLayout.SOUTH);

        cartPanel.revalidate();
        cartPanel.repaint();
    }

    // ==================================================
    // CHECKOUT PAGE
    // ==================================================

    private void createCheckoutPage() {

        checkoutPanel = new JPanel(new BorderLayout(15, 15));
        checkoutPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        mainPanel.add(checkoutPanel, "CHECKOUT");
    }

    private void showCheckoutPage() {

        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Your cart is empty. Add products before checkout.");
            refreshCartPage();
            cardLayout.show(mainPanel, "CART");
            return;
        }

        checkoutPanel.removeAll();
        selectedOption = null;

        JLabel heading = new JLabel("Choose Your Coupon");
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        JButton backButton = new JButton("← Back to Cart");
        backButton.addActionListener(e -> {
            refreshCartPage();
            cardLayout.show(mainPanel, "CART");
        });

        JPanel header = new JPanel(new BorderLayout());
        header.add(heading, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);
        checkoutPanel.add(header, BorderLayout.NORTH);

        RecommendationResult result =
                recommendationService.recommendCoupons(
                        cart,
                        coupons,
                        LocalDate.now()
                );

        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(
                new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        ButtonGroup group = new ButtonGroup();
        List<CouponOption> options = result.getCouponOptions();

        if (options.isEmpty()) {

            JLabel noCouponLabel =
                    new JLabel("No eligible coupons found.");
            noCouponLabel.setFont(new Font("Arial", Font.PLAIN, 17));
            optionsPanel.add(noCouponLabel);

        } else {

            JLabel instruction =
                    new JLabel("Select one coupon to apply:");
            instruction.setFont(new Font("Arial", Font.BOLD, 17));
            optionsPanel.add(instruction);
            optionsPanel.add(Box.createVerticalStrut(15));

            for (CouponOption option : options) {

                Coupon coupon = option.getCoupon();

                JRadioButton choice = new JRadioButton(
                        coupon.getCode()
                                + "  |  Discount: Rs. " + option.getDiscount()
                                + "  |  Payable: Rs. " + option.getFinalPayable()
                );

                choice.setFont(new Font("Arial", Font.PLAIN, 16));
                choice.addActionListener(e -> selectedOption = option);

                group.add(choice);
                optionsPanel.add(choice);
                optionsPanel.add(Box.createVerticalStrut(12));
            }
        }

        // REJECTED COUPONS
        Map<String, String> rejected = result.getRejectedCoupons();

        if (!rejected.isEmpty()) {

            optionsPanel.add(Box.createVerticalStrut(20));

            JLabel rejectedHeading =
                    new JLabel("Unavailable Coupons");
            rejectedHeading.setFont(new Font("Arial", Font.BOLD, 17));
            optionsPanel.add(rejectedHeading);

            for (Map.Entry<String, String> entry : rejected.entrySet()) {

                JLabel rejectedLabel = new JLabel(
                        entry.getKey() + " - " + entry.getValue());
                rejectedLabel.setForeground(Color.GRAY);
                optionsPanel.add(rejectedLabel);
            }
        }

        JScrollPane scrollPane = new JScrollPane(optionsPanel);
        scrollPane.setBorder(null);
        checkoutPanel.add(scrollPane, BorderLayout.CENTER);

        JButton confirmButton = new JButton(
                options.isEmpty()
                        ? "Continue Without Coupon"
                        : "Confirm Coupon");

        confirmButton.addActionListener(e -> {

            if (!options.isEmpty() && selectedOption == null) {
                JOptionPane.showMessageDialog(
                        this, "Please select a coupon first.");
                return;
            }

            if (selectedOption == null) {
                int confirmation = JOptionPane.showConfirmDialog(
                        this,
                        "Continue without applying a coupon?",
                        "Confirm Order",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmation == JOptionPane.YES_OPTION) {
                    showOrderConfirmation(null);
                }
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Apply " + selectedOption.getCoupon().getCode()
                            + "?\n\nDiscount: Rs. " + selectedOption.getDiscount()
                            + "\nFinal Payable: Rs. "
                            + selectedOption.getFinalPayable(),
                    "Confirm Coupon",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                showOrderConfirmation(selectedOption);
            }
        });

        checkoutPanel.add(confirmButton, BorderLayout.SOUTH);
        checkoutPanel.revalidate();
        checkoutPanel.repaint();

        cardLayout.show(mainPanel, "CHECKOUT");
    }

    // ==================================================
    // ORDER CONFIRMATION PAGE
    // ==================================================

    private void createOrderConfirmationPage() {

        confirmationPanel = new JPanel(new BorderLayout(15, 15));
        confirmationPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        mainPanel.add(confirmationPanel, "CONFIRMATION");
    }

    private void showOrderConfirmation(CouponOption option) {

        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Your cart is empty. Please add products first.");
            cardLayout.show(mainPanel, "SHOPPING");
            return;
        }

        // Create and retain order details before displaying the page.
        currentOrderId = "ORD-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase();

        completedItems = new ArrayList<>(cart);
        completedCartTotal = calculateCartTotal();

        completedDiscount = option == null
                ? BigDecimal.ZERO
                : option.getDiscount();

        completedCouponCode = option == null
                ? "No coupon applied"
                : option.getCoupon().getCode();

        completedFinalPayable = completedCartTotal.subtract(completedDiscount);

        if (option != null) {
            completedFinalPayable = option.getFinalPayable();
        }

        refreshOrderConfirmationPage();
        cardLayout.show(mainPanel, "CONFIRMATION");
    }

    private void refreshOrderConfirmationPage() {

        confirmationPanel.removeAll();

        // SUCCESS HEADER
        JLabel successLabel = new JLabel(
                "✓  ORDER CONFIRMED", SwingConstants.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 28));
        successLabel.setForeground(new Color(30, 130, 70));

        JLabel thankYouLabel = new JLabel(
                "Thank you for shopping with CouponOptimizer!",
                SwingConstants.CENTER);
        thankYouLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 8));
        headerPanel.add(successLabel);
        headerPanel.add(thankYouLabel);

        confirmationPanel.add(headerPanel, BorderLayout.NORTH);

        // ORDER DETAILS
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JLabel orderIdLabel = new JLabel("Order ID: " + currentOrderId);
        orderIdLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel statusLabel = new JLabel("Status: Confirmed");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(new Color(30, 130, 70));

        contentPanel.add(orderIdLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(20));

        JLabel itemsHeading = new JLabel("Purchased Products");
        itemsHeading.setFont(new Font("Arial", Font.BOLD, 19));
        contentPanel.add(itemsHeading);
        contentPanel.add(Box.createVerticalStrut(10));

        JPanel itemsPanel = new JPanel(new GridLayout(0, 3, 10, 8));
        itemsPanel.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel productHeader = new JLabel("Product");
        JLabel quantityHeader = new JLabel("Quantity");
        JLabel amountHeader = new JLabel("Amount");

        productHeader.setFont(new Font("Arial", Font.BOLD, 14));
        quantityHeader.setFont(new Font("Arial", Font.BOLD, 14));
        amountHeader.setFont(new Font("Arial", Font.BOLD, 14));

        itemsPanel.add(productHeader);
        itemsPanel.add(quantityHeader);
        itemsPanel.add(amountHeader);

        for (CartItem item : completedItems) {
            itemsPanel.add(new JLabel(item.getName()));
            itemsPanel.add(new JLabel(String.valueOf(item.getQuantity())));
            itemsPanel.add(new JLabel("Rs. " + item.getSubtotal()));
        }

        contentPanel.add(itemsPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        JLabel totalLabel =
                new JLabel("Original Cart Total: Rs. " + completedCartTotal);
        JLabel couponLabel =
                new JLabel("Coupon Applied: " + completedCouponCode);
        JLabel discountLabel =
                new JLabel("Discount Received: Rs. " + completedDiscount);
        JLabel payableLabel =
                new JLabel("FINAL PAYABLE: Rs. " + completedFinalPayable);

        totalLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        couponLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        discountLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        payableLabel.setFont(new Font("Arial", Font.BOLD, 21));

        contentPanel.add(totalLabel);
        contentPanel.add(Box.createVerticalStrut(7));
        contentPanel.add(couponLabel);
        contentPanel.add(Box.createVerticalStrut(7));
        contentPanel.add(discountLabel);
        contentPanel.add(Box.createVerticalStrut(12));
        contentPanel.add(payableLabel);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        confirmationPanel.add(scrollPane, BorderLayout.CENTER);

        // RETURN HOME BUTTON
        JButton homeButton = new JButton("Back to Homepage");
        homeButton.setFont(new Font("Arial", Font.BOLD, 16));

        homeButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Your order " + currentOrderId
                            + " has been confirmed.\n"
                            + "Return to the homepage?",
                    "Order Completed",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                cart.clear();
                selectedOption = null;
                updateCartLabel();
                cardLayout.show(mainPanel, "SHOPPING");
            }
        });

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(homeButton);

        confirmationPanel.add(buttonPanel, BorderLayout.SOUTH);

        confirmationPanel.revalidate();
        confirmationPanel.repaint();
    }

    // ==================================================
    // CART TOTAL
    // ==================================================

    private BigDecimal calculateCartTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    // ==================================================
    // UPDATE CART COUNT
    // ==================================================

    private void updateCartLabel() {

        int totalItems = 0;

        for (CartItem item : cart) {
            totalItems += item.getQuantity();
        }

        cartLabel.setText("Cart: " + totalItems
                + (totalItems == 1 ? " item" : " items"));
    }

    // ==================================================
    // MAIN METHOD
    // ==================================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            CouponOptimizerUI ui = new CouponOptimizerUI();
            ui.setVisible(true);
        });
    }
}
