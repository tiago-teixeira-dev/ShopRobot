package com.example.appone.ui;

import java.time.Clock;
import java.util.Optional;
import java.util.Scanner;

import javax.sql.DataSource;

import com.example.dao.DaoException;
import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcCartDao;
import com.example.dao.JdbcCustomerDao;
import com.example.dao.JdbcDeliverySpotDao;
import com.example.dao.JdbcLevelDao;
import com.example.dao.JdbcOrderDao;
import com.example.dao.JdbcProductDao;
import com.example.dao.JdbcRobotDao;
import com.example.dao.JdbcShopDao;
import com.example.domain.CartService;
import com.example.domain.CheckoutService;
import com.example.domain.Customer;
import com.example.domain.CustomerService;
import com.example.domain.DeliverySpotService;
import com.example.notification.FileEmailSender;

/**
 * Text-based user interface for the ShopRobot application.
 *
 * <p>Provides a simple console menu for users to interact with the system.
 * Implements the requirements for USLP03 (Shopping Front-Office).
 * Before the menu, the customer is identified by the email (USLP10).</p>
 */
public class ShoppingConsoleUI {

    /**
     * Feature flag for USLP04 (list the stores of a level). Can be disabled with
     * {@code -Dfeature.listShops=false}.
     */
    private static final boolean LIST_SHOPS_ENABLED =
            Boolean.parseBoolean(System.getProperty("feature.listShops", "true"));

    /** Feature flag for USLP11 (browse products); disabled with -Dfeature.browseProducts=false. */
    private static final boolean BROWSE_PRODUCTS_ENABLED =
            Boolean.parseBoolean(System.getProperty("feature.browseProducts", "true"));

    /**
     * Name of the feature flag for USLP10 (identify the customer before the menu).
     * Can be disabled with {@code -Dfeature.registerCustomer=false}; the menu then opens
     * at once, as in Sprint 1.
     */
    static final String REGISTER_CUSTOMER_FLAG = "feature.registerCustomer";

    /** Name of the feature flag for USLP12 (view the cart); disabled with {@code -Dfeature.viewCart=false}. */
    static final String VIEW_CART_FLAG = "feature.viewCart";

    /**
     * Name of the feature flag for USLP13 (default delivery spot); disabled with
     * {@code -Dfeature.deliverySpot=false}. Read when the option is chosen (D10).
     */
    static final String DELIVERY_SPOT_FLAG = "feature.deliverySpot";

    /**
     * Name of the feature flag for USLP16 (check out the cart); disabled with
     * {@code -Dfeature.checkout=false}. Read when the option is chosen (D1).
     */
    static final String CHECKOUT_FLAG = "feature.checkout";

    /**
     * Customer identified at the start, kept for the session (used by USLP11, USLP12 and USLP13).
     */
    private Customer customer;

    /**
     * Starts the interactive console loop.
     * Identifies the customer, then displays the main menu and processes user input
     * until the exit option (0) is chosen.
     */
    public void start() {
        Scanner scanner = new Scanner(System.in);
        int option = -1;

        System.out.println("=========================================");
        System.out.println("       WELCOME TO SHOPROBOT            ");
        System.out.println("=========================================");

        if (isRegisterCustomerEnabled()) {
            Optional<Customer> identified = identifyCustomer(scanner);
            if (identified.isEmpty()) {
                System.out.println("\nThank you for using ShopRobot. See you soon!");
                scanner.close();
                return;
            }
            customer = identified.get();
        }

        while (option != 0) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. View Stores");
            System.out.println("2. Place Order");
            System.out.println("3. Browse products");
            System.out.println("4. View cart");
            System.out.println("5. Delivery location");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            try {
                option = Integer.parseInt(scanner.nextLine().trim());
                processOption(option, scanner);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }

        scanner.close();
    }

    /**
     * Returns the customer identified at the start.
     *
     * @return the customer, or null if the identification is disabled
     */
    Customer getCustomer() {
        return customer;
    }

    /**
     * Reads the USLP10 flag when the application starts, so it can be changed by the tests.
     *
     * @return true unless {@code -Dfeature.registerCustomer=false}
     */
    private static boolean isRegisterCustomerEnabled() {
        return Boolean.parseBoolean(System.getProperty(REGISTER_CUSTOMER_FLAG, "true"));
    }

    /**
     * Identifies the customer by the email (USLP10).
     *
     * @param scanner the scanner used to read the user input
     * @return the customer, or empty if the customer left or the database cannot be used
     */
    private Optional<Customer> identifyCustomer(Scanner scanner) {
        try {
            CustomerService service =
                    new CustomerService(new JdbcCustomerDao(DatabaseConfig.getDataSource()));
            return new IdentificationUI(service, scanner, System.out).identify();
        } catch (DaoException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("The application will close.");
            return Optional.empty();
        }
    }

    /**
     * Processes the selected menu option.
     *
     * @param option  the numeric option chosen by the user
     * @param scanner the scanner to read further input if needed
     */
    private void processOption(int option, Scanner scanner) {
        switch (option) {
            case 1:
                if (LIST_SHOPS_ENABLED) {
                    listShops(scanner);
                } else {
                    System.out.println("\nThis feature is not available yet.");
                }
                break;
            case 2:
                placeOrder(scanner);
                break;
            case 3:
                if (BROWSE_PRODUCTS_ENABLED) {
                    browseProducts(scanner);
                } else {
                    System.out.println("\nThis feature is not available yet.");
                }
                break;
            case 4:
                viewCart(scanner);
                break;
            case 5:
                deliveryLocation(scanner);
                break;
            case 0:
                System.out.println("\nThank you for using ShopRobot. See you soon!");
                break;
            default:
                System.out.println("\nInvalid option! Please try again.");
        }
    }

    /**
     * Shows the levels and the shops of the chosen level (USLP04).
     *
     * @param scanner the scanner used to read the user input
     */
    private void listShops(Scanner scanner) {
        try {
            new ListShopsUI(
                    new JdbcLevelDao(DatabaseConfig.getDataSource()),
                    new JdbcShopDao(DatabaseConfig.getDataSource())
            ).run(scanner);
        } catch (DaoException e) {
            System.out.println("\nError: could not read the stores from the database.");
        }
    }

    /**
     * Opens the shopping cart of the identified customer (USLP12). The flag is read when the option
     * is chosen, not once at the start, so a test can switch it on and off (D12).
     */
    private void viewCart(Scanner scanner) {
        if (!Boolean.parseBoolean(System.getProperty(VIEW_CART_FLAG, "true"))) {
            System.out.println("\nThis feature is not available yet.");
            return;
        }
        if (customer == null) {
            System.out.println("\nYou must identify yourself first.");
            return;
        }
        try {
            DataSource dataSource = DatabaseConfig.getDataSource();
            CartService service = new CartService(new JdbcCartDao(dataSource), new JdbcRobotDao(dataSource));
            new CartUI(service, customer.getCustomerId(), scanner, System.out).run();
        } catch (DaoException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    /**
     * Opens the default delivery spot of the identified customer (USLP13). The flag is read when
     * the option is chosen, not once at the start, so a test can switch it on and off (D10).
     *
     * @param scanner the scanner used to read the user input
     */
    private void deliveryLocation(Scanner scanner) {
        if (!Boolean.parseBoolean(System.getProperty(DELIVERY_SPOT_FLAG, "true"))) {
            System.out.println("\nThis feature is not available yet.");
            return;
        }
        if (customer == null) {
            System.out.println("\nYou must identify yourself first.");
            return;
        }
        try {
            DeliverySpotService service =
                    new DeliverySpotService(new JdbcDeliverySpotDao(DatabaseConfig.getDataSource()));
            new DeliverySpotUI(service, customer.getCustomerId(), scanner, System.out).run();
        } catch (DaoException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    /**
     * Checks out the cart of the identified customer (USLP16). The flag is read when the option
     * is chosen, not once at the start, so a test can switch it on and off (D1).
     *
     * @param scanner the scanner used to read the user input
     */
    private void placeOrder(Scanner scanner) {
        if (!Boolean.parseBoolean(System.getProperty(CHECKOUT_FLAG, "true"))) {
            System.out.println("\nThis feature is not available yet.");
            return;
        }
        if (customer == null) {
            System.out.println("\nYou must identify yourself first.");
            return;
        }
        try {
            DataSource dataSource = DatabaseConfig.getDataSource();
            CheckoutService service = new CheckoutService(
                    new CartService(new JdbcCartDao(dataSource), new JdbcRobotDao(dataSource)),
                    new JdbcDeliverySpotDao(dataSource), new JdbcOrderDao(dataSource),
                    new FileEmailSender(FileEmailSender.DEFAULT_OUTBOX), Clock.systemDefaultZone());
            new CheckoutUI(service, customer, scanner, System.out).run();
        } catch (DaoException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    /** Opens the product browser of USLP11 for the identified customer. */
    private void browseProducts(Scanner scanner) {
        if (customer == null) {
            System.out.println("\nIdentify yourself first to add products to the cart.");
            return;
        }
        try {
            new ProductBrowserUI(new JdbcProductDao(DatabaseConfig.getDataSource()),
                    customer, scanner, System.out).run();
        } catch (DaoException e) {
            System.out.println("\nError: ".concat(e.getMessage()));
        }
    }
}