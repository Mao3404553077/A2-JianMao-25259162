# PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System

Jian Mao | 25259162 | PROG2004 Object Oriented Programming

## What it is

This is the console-only backbone of a theme park system. It models the park's
people, its rides, shows and toilet facilities, the waiting line in front of each
attraction, the history of visitors already served, the collection of all
attractions, a text-file backup and restore facility, and concurrent operation
of several attractions.

There is no user interface, login or database, because the brief does not ask
for one. Everything is demonstrated by `AssignmentTwo`, whose `main` method is
split into eight clearly marked parts. Every operation that changes the state of
the system prints a message, so the console output is a complete trace of the
simulation.

The source is deliberately compact: about 1,700 lines across 15 classes, with
one-line Javadoc and shared helpers instead of duplicated code.

## How to run

The project needs JDK 17 or later (tested on JDK 21). It uses only the standard
Java library.

- VS Code: `Ctrl+Shift+B` builds and `F5` runs `AssignmentTwo`.
- PowerShell, if local scripts are allowed: `.\scripts\build.ps1` then
  `.\scripts\run.ps1`.
- If script execution is restricted, use
  `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1`, or
  just double-click `run.bat` (it applies the bypass for you).

The Part 7 demonstration writes `data/park-backup.txt` and
`data/corrupt-backup.txt` relative to the project root. The folder is created
automatically.

`sample-output.txt` is one complete run, so the output can be inspected without
running the program.

## Project layout

All classes are in `src`, in the default package, because the brief asks for
`AssignmentTwo` directly in `src`.

| File | What it is |
| --- | --- |
| `Person` | abstract base class: digits-only ID, name and age |
| `Visitor` | a person with a ticket type; `Comparable` by age |
| `Staff` | a person with a job role, an attraction assignment and the inspection workflow |
| `Inspectable` | interface shared by a ride and a toilet |
| `InspectionLog` | reusable inspection state (closed, inspector, last result) |
| `Attraction` | abstract shared machinery: queue, history, operator, capacity, cycles |
| `Ride` | an attraction that needs a non-empty queue and can be inspected |
| `Show` | an attraction that runs even to an empty house |
| `Toilet` | an inspectable facility that is not an attraction; use is refused while closed |
| `VisitorNameAgeComparator` | second history order: name first, then age |
| `ThemePark` | `LinkedHashMap` of attractions, seat counts, distinct visitors, concurrent run |
| `AttractionCycleTask` | one attraction's work on a worker thread |
| `ParkStorage` | save and load a pipe-delimited text file with error handling |
| `ParkLoadResult` | restored park, success flag and warnings |
| `AssignmentTwo` | the eight-part demonstration |

## Design decisions

### The four pillars

**Encapsulation.** Every field in `Person`, `Attraction`, `Ride`, `Show` and
`Toilet` is private. The shared identity fields are also final. Constructors
validate IDs, names, ages, capacities, heights and durations, and there are no
setters that could put an object into an invalid state. `getWaitingVisitors()`
and `getVisitHistory()` hand out unmodifiable copies, so a caller cannot reach
into an attraction's collection and change it without going through the methods
that log what happened.

**Inheritance.** `Staff` and `Visitor` extend `Person` and reuse its validation,
`equals`, `hashCode` and shared `toString`. `Ride` and `Show` extend `Attraction`
and reuse the waiting line, visit history, operator link, capacity and cycle
count. `Doctor`-style duplication from A1 is avoided in the same way here: the
shared machinery is written once.

**Polymorphism.** `AssignmentTwo` keeps a `List<Attraction>` and prints every
object through one loop; each object's own `toString()` adds its type-specific
details. `Attraction.runCycle()` is a template method that calls the abstract
`canRunCycle()` and `getRefusalReason()`, so one loop produces a ride's rule and a
show's different rule. `Staff.performInspection(Inspectable, String)` accepts a
ride or a toilet and calls the same interface methods.

**Abstraction.** `Person` and `Attraction` are abstract: there is no such thing
as a generic person or a generic attraction, and the abstract methods force each
subclass to supply its own type and rule. `Inspectable` abstracts only what every
inspectable thing can do, not waiting lines or visitor serving, so a toilet can
honour the same contract as a ride without pretending to be an attraction.

### One shared cycle with two different rules

`Attraction.runCycle()` is `final`. It performs the steps that never change:
check the rule, take up to `visitorsPerCycle` visitors from the front of the
queue, move them into the history, increment the cycle count and log the result.
The differences are isolated in two protected methods:

- `Ride.canRunCycle()` requires an operator, a non-empty queue and no open
  inspection.
- `Show.canRunCycle()` requires only an operator; an empty performance still
  increments the cycle count.

This is the template-method pattern. A future third attraction would add one
subclass and would not need to copy the queue or history code.

### Inspection without a common ancestor

A ride is an attraction; a toilet is not. They share no useful superclass, so
the shared ability is expressed with the `Inspectable` interface. The state that
both need is written once in `InspectionLog`, and each class owns one instance.
That is composition: `Ride` and `Toilet` delegate `startInspection`,
`recordInspectionResult`, `finishInspection`, `isClosedForInspection` and
`getInspectionStatus` to the helper.

`Staff.performInspection` closes the object, records the outcome while it is
closed, then reopens it. A ride checks `isClosedForInspection()` in
`canRunCycle()`, so it cannot dispatch during an inspection.

### Collections and why

| Collection | Where | Why |
| --- | --- | --- |
| `Queue<Visitor>` backed by `LinkedList` | each attraction's waiting line | FIFO is the required behaviour; a linked list has no fixed capacity and removes from the front cheaply. An `ArrayList` would need shifting; a `Stack` would serve the wrong end. |
| `List<Visitor>` backed by `ArrayList` | each attraction's visit history | The history grows without a fixed size, keeps service order, and may legitimately contain the same visitor more than once. |
| `LinkedHashMap<String, Attraction>` | `ThemePark` | Direct lookup by attraction ID in one step while keeping registration order for displays. |
| `HashSet<Visitor>` | `ThemePark.getDistinctVisitorCount()` | Unites every history and keeps one entry per person, using `Visitor.equals`/`hashCode`. |
| `LinkedHashSet<Staff>` / `LinkedHashSet<Visitor>` | `ParkStorage.save` | Builds each person once, in a stable order, before writing records. |
| `ArrayList` plus `Collections.sort` | history views | Sorting a copy preserves the stored service order; `Comparable` handles age and `VisitorNameAgeComparator` handles name-then-age. |

`Visitor.equals` uses the concrete class and the digits-only ID, so two
different objects for the same person are equal. That is what lets the history
membership check and the park-wide distinct count work.

### Backup format

One record per line, values separated by `|`:

```text
PARK|1|Backup Test Park
STAFF|1401|Marco Silva|30|Ride Operator
VISITOR|5001|Alice Chen|24|DAY_PASS
ATTRACTION|RIDE|R20|Thunder Coaster|3|Roller coaster|120|1401|1
ATTRACTION|SHOW|S20|Dolphin Discovery|5|Aquatic show|25|1402|1
QUEUE|R20|5005
HISTORY|R20|5003
```

Staff and visitors are written once, then attractions, then queue and history
records that refer to people by ID. On load the people are rebuilt first, so the
same visitor in two queues is one object again. The loader accepts records in
any order because queue and history records are applied after the file has been
read.

Every reader and writer is opened in a try-with-resources block. A missing or
unreadable file returns a failed `ParkLoadResult` and the program continues. A
malformed line produces a warning and is skipped; unknown visitor or attraction
IDs in queue/history records are warned about and skipped. The demonstration
tests both a missing file and a deliberately corrupted file, and prints the
warnings.

A single file was chosen instead of one file per attraction because the park is
restored as one snapshot and the queue/history records cross-reference both
attractions and people. One file per attraction would need a directory, a
manifest, and repeated copies of the same visitor in several files.

### Concurrency

`ThemePark.runConcurrently` creates a fixed thread pool with one worker per
attraction (up to four), submits one `AttractionCycleTask` per attraction and
uses `invokeAll`, which returns only when every task has finished. Each task
measures the seats served in a cycle and calls `ThemePark.addServedVisitors`,
which is `synchronized`; the plain `int` total therefore cannot lose an update
through a read-modify-write race. The final total is reported by the
synchronized getter.

Only the printing of one cycle record is synchronised, so records do not
interleave halfway through a line. The cycles themselves still run at the same
time; the interleaved records in `sample-output.txt` show that.

## Part-by-part coverage

| Part | Main evidence in the demo |
| --- | --- |
| 1 - People | Staff and visitor objects printed; visitors sorted by age; duplicate ID recognised; invalid ID and under-age staff rejected; default ticket constructor |
| 2 - Attractions | Ride, show and toilet created; operator assigned, removed and reassigned; ride and toilet inspected through `Inspectable`; toilet use refused while closed; show is not inspectable; toilet is not an attraction |
| 3 - Waiting line | Four arrivals queued and displayed; front visitor removed; line displayed again; empty line and null visitor refused |
| 4 - Visit history | Five visits recorded (Alice twice); membership checked with a different object; count reported; service, age and name/age orders displayed |
| 5 - Operating | Ride refuses with no operator, empty queue and closed inspection; two dispatches respect capacity; show runs empty and with visitors; counts before and after |
| 6 - Managing the park | Three attractions registered; duplicate ID refused; lookup by ID succeeds and fails correctly; per-attraction seats, total seats and distinct visitors reported |
| 7 - Backup | Park with queues and histories saved; fresh park restored; operators, queue order, history order and cycle counts compared; missing and corrupt files handled |
| 8 - Concurrency | Ride and show run three cycles each on a fixed pool; interleaved output; synchronized park-wide total matches the expected 12 |

## Verification

- `javac --release 17 -encoding UTF-8 -Xlint:all` compiles all 15 source files
  with no warnings. The compact implementation is about 1,700 lines.
- `java -cp out AssignmentTwo` completes with exit code 0 and produces the full
  eight-part trace in `sample-output.txt`.
- The Part 7 run reports `MATCH` for the attraction count, operator, queue,
  history and cycle count of both attractions.
- The missing-file test reports a failed load without stopping the program.
- The corrupt-file test keeps the one valid attraction, skips four bad records
  and reports four warnings.
- A separate JVM that only called `ParkStorage.load` on `data/park-backup.txt`
  restored 2 attractions with the same operators, queue sizes, history sizes and
  cycle counts, which confirms the data survives a real restart rather than only
  a second object in the same process.
- The Part 8 run reports 12 seats and matches the expected value; the
  synchronized counter and the attraction histories agree.

## Assumptions and limitations

- The park models a single day, so there are no dates or opening hours.
- People IDs are digits only, as required. Attraction and facility IDs are
  letters and digits (for example `R1`), which keeps the IDs readable in logs.
- Ticket types are `DAY_PASS`, `ANNUAL_PASS` and `VIP`; an unknown type is
  rejected.
- Only attractions are backed up. Toilets are inspectable facilities, not
  attractions, so they are outside the Part 7 file. Staff who are not operating
  an attraction are not written either. Inspection logs are not restored because
  the brief's backup requirement covers attractions, operators, queues and
  histories, not inspection history.
- One process runs the park. Each attraction is run by one task at a time; the
  shared total is protected by a synchronized method, but the queue and history
  themselves are not designed for several threads mutating the same attraction.
- The 30 ms pause in `AttractionCycleTask` is only there to make the overlap
  visible on the console; it is not part of the domain model.

## Submission notes

- Repository: <https://github.com/Mao3404553077/A2-JianMao-25259162> (private;
  invite the tutor and unit assessor as collaborators before submitting).
- The WakaTime report, video link and GenAI declaration are added through the
  MySCU submission comments. See `SUBMISSION-CHECKLIST.md` for the remaining
  steps and `docs/RISK-REVIEW.md` for a point-by-point risk review.
  `docs/VIDEO-PLAN.md` contains a five-minute structure and talking points for
  the required video.
