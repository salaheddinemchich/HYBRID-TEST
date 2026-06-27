package com.example.orders;

/** Minimal order payload published to Kafka as pipe-delimited text — same wire format as kb-test. */
public record Order(String id, String product, int quantity) {

    public String toMessage() {
        return id + "|" + product + "|" + quantity;
    }

    public static Order fromMessage(String message) {
        String[] parts = message.split("\\|");
        return new Order(parts[0], parts[1], Integer.parseInt(parts[2]));
    }
}
