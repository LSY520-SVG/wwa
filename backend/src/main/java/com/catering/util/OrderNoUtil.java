package com.catering.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class OrderNoUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoUtil() {
    }

    public static String nextOrderNo() {
        String time = LocalDateTime.now().format(FORMATTER);
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "O" + time + rand;
    }
}
