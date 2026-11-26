package utils;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Trains whose seat-booking run reached the payment step (nothing is paid). The Book-a-Seat scenarios fill it first;
 * the Flows scenarios then check live status only for trains found here, so "book first, then check the flows" is enforced.
 */
public final class BookedTrains {
    private static final Set<String> TRAINS = ConcurrentHashMap.newKeySet();

    private BookedTrains() { }

    public static void add(String trainNumber) { TRAINS.add(trainNumber); }

    public static boolean contains(String trainNumber) { return TRAINS.contains(trainNumber); }

    public static String all() { return TRAINS.toString(); }
}
