package com.supershop.exception;

/** An order for more units than the product has in stock (HTTP 409). */
public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String productName, int stock, int requested) {
        super("Only " + stock + " of " + productName + " in stock, " + requested + " requested");
    }
}
