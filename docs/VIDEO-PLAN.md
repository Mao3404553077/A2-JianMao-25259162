# Five-minute video plan

The video must be at most five minutes. Rehearse it once with a timer. Show the
code on screen and run the program, rather than only reading slides.

## 0:00 - 0:30 Opening

- Name, unit, assessment.
- One sentence: "This is a console simulation of a theme park's attraction and
  visitor backbone; it models people and attractions, a FIFO waiting line, a
  visit history, a park-wide collection, text-file backup and concurrent
  operation."
- Show the project tree and `src/AssignmentTwo.java`.

## 0:30 - 1:40 The four pillars (with code on screen)

**Encapsulation - `Person.java`, `Attraction.java`**

- All fields private; identity fields final; constructors validate.
- `getWaitingVisitors()` and `getVisitHistory()` return unmodifiable copies.
- Why: a caller cannot put an object into an invalid state or change a queue
  without the logging method.

**Inheritance - `Person` -> `Staff` / `Visitor`; `Attraction` -> `Ride` / `Show`**

- Shared validation and `toString` are written once.
- `Ride` and `Show` reuse queue, history, operator, capacity and cycle count.

**Polymorphism - `List<Attraction>` and `Attraction.runCycle()`**

- One loop prints every attraction and calls its own `toString()`.
- `runCycle()` is a template method: it calls `canRunCycle()` and
  `getRefusalReason()`, which each subclass implements. Show the ride refusing
  an empty queue and the show running to an empty house.

**Abstraction - abstract `Person` / `Attraction`, interface `Inspectable`**

- No generic person or attraction can be created.
- `Inspectable` is the contract shared by `Ride` and `Toilet`, which have no
  common superclass. `Staff.performInspection` accepts either.

## 1:40 - 3:00 Collections and why

Open the relevant declarations and explain the choice, not just the name:

1. `Queue<Visitor> waitingLine = new LinkedList<>()` in `Attraction`
   - FIFO is required; linked list has no fixed capacity and cheap front
     removal. Contrast with `ArrayList` (shifting) and `Stack` (wrong end).
2. `List<Visitor> visitHistory = new ArrayList<>()`
   - Grows without a fixed size; service order; duplicates are legitimate.
3. `Map<String, Attraction> attractionsById = new HashMap<>()` in `ThemePark`
   - Direct lookup by ID in one step.
4. `Set<Visitor> distinct = new HashSet<>()` in `getDistinctVisitorCount()`
   - One entry per person, using `Visitor.equals`/`hashCode`; contrast with the
     history, where duplicates are allowed.
5. `Visitor implements Comparable<Visitor>` and
   `VisitorNameAgeComparator implements Comparator<Visitor>`
   - Natural age order inside the class; a second independent name-then-age
     order as a separate comparator.
6. `LinkedHashSet` in `ParkStorage.save`
   - Writes each staff member and visitor once, in a stable order.

Run Part 3, Part 4 and Part 6 while explaining the output.

## 3:00 - 3:50 Part 5 and Part 7

- Run Part 5: show the ride refusing for no operator, empty queue and closed
  inspection, then running after reopening; show the show's empty cycle.
- Run Part 7: point at `data/park-backup.txt`, then show the restore comparison
  (`MATCH` lines). Show the missing-file failure and the corrupt-file warnings.
- Mention try-with-resources and that one bad line does not discard the park.

## 3:50 - 4:35 Part 8 concurrency

- `ThemePark.runConcurrently`: `Executors.newFixedThreadPool`, `invokeAll`.
- `AttractionCycleTask`: each task calls `ThemePark.addServedVisitors`.
- Explain the race on a plain `int` and why the `synchronized` method prevents
  a lost update.
- Point at the interleaved cycle records in the console, then at the final
  total (12) matching the expected value.

## 4:35 - 5:00 Limitations and close

- Single day, no dates/opening hours.
- Only attractions are backed up; toilets are facilities, not attractions.
- One task per attraction; the synchronized total is safe, the queue itself is
  not designed for several writers.
- Close with the design principle: shared behaviour in one place, each subclass
  supplies only what differs.

## Recording checklist

- 1080p or 720p, clear console font (at least 14 pt).
- Close notifications and unrelated windows.
- Show the code, not only the output.
- Do not exceed five minutes.
