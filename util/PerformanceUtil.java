package jcash.util;

public class PerformanceUtil {
    private static final long RESPONSE_TIME_GOAL = 500;

    public static void printJvmInfo() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory   = runtime.maxMemory()   / (1024 * 1024);
        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory  = runtime.freeMemory()  / (1024 * 1024);
        long usedMemory  = totalMemory - freeMemory;

        System.out.println("  === JVM Runtime Info ===");
        System.out.println("  Max Heap Memory  : " + maxMemory   + " MB");
        System.out.println("  Total Memory     : " + totalMemory + " MB");
        System.out.println("  Used Memory      : " + usedMemory  + " MB");
        System.out.println("  Free Memory      : " + freeMemory  + " MB");
        System.out.println("  Available CPUs   : " + runtime.availableProcessors());
        System.out.println("  Response Goal    : < " + RESPONSE_TIME_GOAL + "ms per operation");
    }

    public static long startTimer() {
        return System.currentTimeMillis();
    }

    public static void stopTimer(long startTime, String operation) {
        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("  " + operation + " completed in: " + elapsed + "ms");
        if (elapsed > RESPONSE_TIME_GOAL) {
            System.out.println("  Warning: exceeded " + RESPONSE_TIME_GOAL + "ms goal.");
        }
    }

    public static void suggestGc() {
        System.gc();
        System.out.println("  Garbage collection suggested.");
    }
}
