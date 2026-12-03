import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the whole collection of attractions in the park.
 *
 * <p>Attractions are held in a {@link HashMap} keyed by their identifier, so a
 * lookup by ID is a single step instead of a search through every attraction.
 * The park also reports how many seats each attraction has served and how many
 * distinct visitors have been admitted across the whole day. Distinct visitors
 * are counted with a {@link HashSet}, which uses the visitor's
 * {@code equals}/{@code hashCode} pair to keep only one object per person.</p>
 *
 * <p>For Part 8 the park can run its attractions concurrently on a fixed thread
 * pool. Each task updates one shared {@link AtomicInteger}, so the park-wide
 * total is correct even when several attractions finish at the same time.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class ThemePark {

    private final String name;
    private final Map<String, Attraction> attractionsById;
    private final AtomicInteger totalVisitorsServed;

    /**
     * Creates an empty park.
     *
     * @param name the park name; cannot be blank
     * @throws IllegalArgumentException if the name is blank
     */
    public ThemePark(String name) {
        String trimmed = (name == null) ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("A park must have a name.");
        }
        this.name = trimmed;
        this.attractionsById = new HashMap<>();
        this.totalVisitorsServed = new AtomicInteger();
    }

    /**
     * Registers an attraction under its identifier.
     *
     * @param attraction the attraction to add
     * @return {@code true} if it was registered
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("Warning: a null attraction cannot be registered.");
            return false;
        }
        if (attractionsById.containsKey(attraction.getId())) {
            System.out.println("Warning: attraction ID " + attraction.getId()
                    + " is already registered; registration refused.");
            return false;
        }
        attractionsById.put(attraction.getId(), attraction);
        System.out.println("Registered attraction: " + attraction.getName()
                + " (ID " + attraction.getId() + ", " + attraction.getAttractionType() + ").");
        return true;
    }

    /**
     * Restores an attraction without logging, used when a backup is loaded.
     *
     * @param attraction the restored attraction
     */
    void restoreAttraction(Attraction attraction) {
        if (attraction != null) {
            attractionsById.put(attraction.getId(), attraction);
        }
    }

    /**
     * Finds an attraction by identifier and prints the result.
     *
     * @param id the identifier to look up
     * @return the attraction, or {@code null} when no attraction has that ID
     */
    public Attraction findAttraction(String id) {
        if (id == null || id.trim().isEmpty()) {
            System.out.println("Warning: an attraction ID is required for a lookup.");
            return null;
        }
        Attraction found = attractionsById.get(id.trim());
        if (found == null) {
            System.out.println("Lookup failed: no attraction has ID " + id.trim() + ".");
        } else {
            System.out.println("Lookup succeeded: ID " + id.trim() + " is "
                    + found.getName() + " (" + found.getAttractionType() + ").");
        }
        return found;
    }

    /**
     * Returns an attraction without printing anything.
     *
     * @param id the identifier
     * @return the attraction, or {@code null}
     */
    public Attraction getAttraction(String id) {
        if (id == null) {
            return null;
        }
        return attractionsById.get(id.trim());
    }

    /**
     * Returns how many seats one attraction has served.
     *
     * @param id the attraction identifier
     * @return the seat count, or -1 when the attraction is not registered
     */
    public int getSeatCount(String id) {
        Attraction attraction = getAttraction(id);
        return (attraction == null) ? -1 : attraction.getServedSeatCount();
    }

    /**
     * Counts the distinct visitors across every attraction history.
     *
     * <p>A visitor who attended several attractions, or the same attraction
     * several times, appears once because {@link HashSet} uses the visitor's
     * {@code equals} and {@code hashCode}.</p>
     *
     * @return the number of different people the park has served
     */
    public int getDistinctVisitorCount() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractionsById.values()) {
            distinct.addAll(attraction.getVisitHistory());
        }
        return distinct.size();
    }

    /**
     * Returns the total number of seats served by all attractions.
     *
     * @return the sum of every attraction's served count
     */
    public int getTotalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractionsById.values()) {
            total += attraction.getServedSeatCount();
        }
        return total;
    }

    /**
     * Returns the park-wide total maintained by the concurrent tasks.
     *
     * @return the current atomic total
     */
    public int getTotalVisitorsServed() {
        return totalVisitorsServed.get();
    }

    /**
     * Adds the visitors served by one cycle to the park-wide total.
     *
     * <p>The increment is atomic, so concurrent attractions cannot lose an
     * update through a read-modify-write race.</p>
     *
     * @param served the number of visitors served in the cycle
     */
    public void addServedVisitors(int served) {
        if (served > 0) {
            totalVisitorsServed.addAndGet(served);
        }
    }

    /**
     * Returns every attraction sorted by identifier.
     *
     * @return an unmodifiable list in ID order
     */
    public List<Attraction> getAttractions() {
        List<Attraction> copy = new ArrayList<>(attractionsById.values());
        Collections.sort(copy, new Comparator<Attraction>() {
            @Override
            public int compare(Attraction first, Attraction second) {
                return first.getId().compareTo(second.getId());
            }
        });
        return Collections.unmodifiableList(copy);
    }

    /**
     * Returns the number of registered attractions.
     *
     * @return the attraction count
     */
    public int getAttractionCount() {
        return attractionsById.size();
    }

    /**
     * Returns the park name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Prints every registered attraction in identifier order.
     */
    public void displayAttractions() {
        System.out.println("Attractions registered in " + name + ": " + attractionsById.size() + ".");
        for (Attraction attraction : getAttractions()) {
            System.out.println("   " + attraction);
        }
    }

    /**
     * Runs every attraction concurrently for a fixed number of cycles.
     *
     * <p>A fixed thread pool is created with one worker per attraction (up to
     * four). {@link ExecutorService#invokeAll} hands out the tasks and returns
     * only when all of them have finished, so the park-wide total printed
     * afterwards includes every cycle.</p>
     *
     * @param cyclesPerAttraction how many cycles each attraction should run
     * @return the park-wide total after the run
     */
    public int runConcurrently(int cyclesPerAttraction) {
        if (cyclesPerAttraction < 1) {
            System.out.println("Warning: at least one cycle per attraction is required.");
            return totalVisitorsServed.get();
        }
        List<Attraction> attractions = getAttractions();
        if (attractions.isEmpty()) {
            System.out.println("Warning: there are no attractions to run.");
            return totalVisitorsServed.get();
        }

        int poolSize = Math.min(4, attractions.size());
        System.out.println("Starting " + attractions.size() + " attraction(s) on a fixed pool of "
                + poolSize + " worker thread(s), " + cyclesPerAttraction + " cycle(s) each.");
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (Attraction attraction : attractions) {
            tasks.add(new AttractionCycleTask(this, attraction, cyclesPerAttraction, 40));
        }

        int taskReportedTotal = 0;
        try {
            List<Future<Integer>> results = pool.invokeAll(tasks);
            for (Future<Integer> result : results) {
                taskReportedTotal += result.get();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Warning: the concurrent run was interrupted.");
        } catch (ExecutionException exception) {
            System.out.println("Warning: a concurrent task failed: " + exception.getCause());
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                    System.out.println("Warning: tasks did not finish in time; forcing shutdown.");
                    pool.shutdownNow();
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                pool.shutdownNow();
            }
        }

        System.out.println("All tasks finished. Task-reported seats: " + taskReportedTotal
                + "; park-wide atomic counter: " + totalVisitorsServed.get() + ".");
        return totalVisitorsServed.get();
    }

    /**
     * Returns a description of the park.
     *
     * @return the park name and attraction count
     */
    @Override
    public String toString() {
        return name + " (" + attractionsById.size() + " attraction(s), "
                + getTotalSeatsServed() + " seat(s) served)";
    }
}
