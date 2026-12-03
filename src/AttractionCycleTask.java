import java.util.concurrent.Callable;

/**
 * Runs a fixed number of cycles for one attraction on a worker thread.
 *
 * <p>The task measures how many visitors the attraction actually served during
 * each cycle and adds that number to the park's shared atomic counter. This is
 * the only place where the park-wide total is updated, so every attraction
 * contributes exactly once per cycle.</p>
 *
 * <p>The short pause between cycles is a simulation device: it keeps the
 * worker threads alive long enough for their console output to interleave, which
 * shows that the attractions really are running at the same time rather than
 * one after another.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class AttractionCycleTask implements Callable<Integer> {

    private final ThemePark park;
    private final Attraction attraction;
    private final int cycles;
    private final long pauseMillis;

    /**
     * Creates a task.
     *
     * @param park        the park that owns the shared total
     * @param attraction  the attraction to run
     * @param cycles      how many cycles to run, at least 1
     * @param pauseMillis a short pause between cycles in milliseconds
     * @throws IllegalArgumentException if a value is not valid
     */
    public AttractionCycleTask(ThemePark park, Attraction attraction, int cycles, long pauseMillis) {
        if (park == null || attraction == null) {
            throw new IllegalArgumentException("A task needs a park and an attraction.");
        }
        if (cycles < 1) {
            throw new IllegalArgumentException("A task must run at least one cycle.");
        }
        if (pauseMillis < 0) {
            throw new IllegalArgumentException("The pause cannot be negative.");
        }
        this.park = park;
        this.attraction = attraction;
        this.cycles = cycles;
        this.pauseMillis = pauseMillis;
    }

    /**
     * Runs the cycles and returns the number of seats this task served.
     *
     * @return the total seats served by this task
     */
    @Override
    public Integer call() {
        int servedByThisTask = 0;
        for (int cycle = 1; cycle <= cycles; cycle++) {
            int before = attraction.getServedSeatCount();
            attraction.runCycle();
            int served = attraction.getServedSeatCount() - before;
            park.addServedVisitors(served);
            servedByThisTask += served;

            if (pauseMillis > 0) {
                try {
                    Thread.sleep(pauseMillis);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    System.out.println("[" + attraction.getId() + "] task interrupted; stopping.");
                    break;
                }
            }
        }
        return servedByThisTask;
    }
}
