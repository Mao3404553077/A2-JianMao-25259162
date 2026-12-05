import java.util.concurrent.Callable;

/** Runs a fixed number of cycles for one attraction. */
public class AttractionCycleTask implements Callable<Integer> {

    private static final long PAUSE_MILLIS = 30;

    private final ThemePark park;
    private final Attraction attraction;
    private final int cycles;

    /** Creates a task for one attraction. */
    public AttractionCycleTask(ThemePark park, Attraction attraction, int cycles) {
        this.park = park;
        this.attraction = attraction;
        this.cycles = cycles;
    }

    /** Runs the cycles and returns the seats served. */
    @Override
    public Integer call() {
        int served = 0;
        for (int i = 0; i < cycles; i++) {
            int before = attraction.getServedCount();
            attraction.runCycle();
            int current = attraction.getServedCount() - before;
            park.addServedVisitors(current);
            served += current;
            try {
                Thread.sleep(PAUSE_MILLIS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return served;
    }
}
