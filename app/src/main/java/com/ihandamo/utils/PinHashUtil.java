package com.ihandamo.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PinHashUtil {

    public static String hash(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(pin.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean verify(String inputPin, String storedHash) {
        String inputHash = hash(inputPin);
        return inputHash != null && inputHash.equals(storedHash);
    }

    // Prevent rapid double clicks
    private static long lastClickTime = 0;
    public static boolean isFastClick() {
        long now = System.currentTimeMillis();
        if (now - lastClickTime < 600) return true;
        lastClickTime = now;
        return false;
    }
}