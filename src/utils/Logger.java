package src.utils;

import java.text.SimpleDateFormat;
import java.util.*;

public class Logger {
    private static String timestamp() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "[" + df.format(new Date()) + "]";
    }
    public static void info(String msg) { System.out.println(timestamp() + " INFO: " + msg); }
    public static void error(String msg) { System.err.println(timestamp() + " ERROR: " + msg); }
}