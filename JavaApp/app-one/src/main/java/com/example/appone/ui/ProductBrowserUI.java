package com.example.appone.ui;

import com.example.dao.ProductDao;
import com.example.domain.Customer;

import java.io.PrintStream;
import java.util.Scanner;

/** Screen of USLP11: browse the products of a shop and add them to the cart. */
public class ProductBrowserUI {

    private final ProductDao productDao;
    private final Customer customer;
    private final Scanner scanner;
    private final PrintStream out;

    public ProductBrowserUI(ProductDao productDao, Customer customer, Scanner scanner, PrintStream out) {
        this.productDao = productDao;
        this.customer = customer;
        this.scanner = scanner;
        this.out = out;
    }

    public void run() {
        throw new UnsupportedOperationException("USLP11: implemented in #151 and #152");
    }
}
