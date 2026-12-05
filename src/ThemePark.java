import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Holds all attractions, reports totals and runs them concurrently. */
public class ThemePark {

    private final String name;
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();
    private int servedTotal;

    /** Creates an empty park. */
    public ThemePark(String name) {
        this.name = Attraction.text(name, "Park name");
    }

    /** Registers an attraction; duplicate IDs are refused. */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null || attractions.containsKey(attraction.getId())) {
            System.out.println("Warning: null or duplicate attraction.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("Registered " + attraction.getName() + " (" + attraction.getId() + ").");
        return true;
    }

    /** Restores an attraction without logging. */
    void restoreAttraction(Attraction attraction) {
        if (attraction != null) {
            attractions.put(attraction.getId(), attraction);
        }
    }

    /** Looks up an attraction and prints the result. */
    public Attraction findAttraction(String id) {
        Attraction found = getAttraction(id);
        System.out.println(found == null
                ? "Lookup failed: " + id
                : "Lookup: " + id + " -> " + found.getName() + ".");
        return found;
    }

    /** Returns an attraction without logging. */
    public Attraction getAttraction(String id) {
        return id == null ? null : attractions.get(id.trim());
    }

    /** Returns one attraction's seat count, or -1. */
    public int getSeatCount(String id) {
        Attraction attraction = getAttraction(id);
        return attraction == null ? -1 : attraction.getServedCount();
    }

    /** Counts distinct visitors across all histories. */
    public int getDistinctVisitorCount() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getVisitHistory());
        }
        return distinct.size();
    }

    /** Returns total seats served, counting repeat visits. */
    public int getTotalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getServedCount();
        }
        return total;
    }

    /** Returns the synchronized park-wide total. */
    public synchronized int getTotalVisitorsServed() {
        return servedTotal;
    }

    /** Adds one cycle's seats; synchronized prevents a lost update. */
    public synchronized void addServedVisitors(int served) {
        if (served > 0) {
            servedTotal += served;
        }
    }

    /** Returns attractions in registration order. */
    public List<Attraction> getAttractions() {
        return Collections.unmodifiableList(new ArrayList<>(attractions.values()));
    }

    /** Returns the number of attractions. */
    public int getAttractionCount() {
        return attractions.size();
    }

    /** Returns the park name. */
    public String getName() {
        return name;
    }

    /** Prints every attraction. */
    public void displayAttractions() {
        System.out.println("Park " + name + " (" + attractions.size() + "):");
        for (Attraction attraction : attractions.values()) {
            System.out.println("  " + attraction);
        }
    }

    /** Runs every attraction on a fixed thread pool and returns the total. */
    public int runConcurrently(int cyclesPerAttraction) {
        if (cyclesPerAttraction < 1 || attractions.isEmpty()) {
            return getTotalVisitorsServed();
        }
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (Attraction attraction : attractions.values()) {
            tasks.add(new AttractionCycleTask(this, attraction, cyclesPerAttraction));
        }

        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, tasks.size()));
        try {
            for (Future<Integer> result : pool.invokeAll(tasks)) {
                result.get();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
            System.out.println("Warning: task failed: " + exception.getCause());
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                pool.shutdownNow();
            }
        }
        int total = getTotalVisitorsServed();
        System.out.println("Park-wide total after concurrent run: " + total);
        return total;
    }

    @Override
    public String toString() {
        return name + " (" + attractions.size() + " attractions, "
                + getTotalSeatsServed() + " seats)";
    }
}
