# PROG2004 Assessment 2 - Theme Park Management System

A Java console application modelling one day at a theme park: its people, its
attractions, the visitors waiting for them and the visitors already served, a backup and
restore of the whole park, and a concurrent run of several attractions at once.

There is no user interface, so the console output is the only window into the system:
every method that changes state prints an `[INFO]` or `[WARNING]` line.

## Run it

```bat
javac -d out src\*.java
java -cp out AssignmentTwo
```

Part 7 writes `park_backup.txt` and `park_backup_damaged.txt` into the working directory
(both are in `.gitignore`). A full run prints about 430 lines and ends with
`END OF DEMONSTRATION - all eight parts completed`.

## Classes (12)

```
Person (abstract)               id (digits only), name, age; validating setters; toString()
 |-- Staff                      + jobTitle; performInspection(Inspectable, String)
 |-- Visitor                    + ticketType; Comparable<Visitor>; equals/hashCode by ID
                                + Comparator BY_NAME_THEN_TICKET

Inspectable (interface)         closeForInspection, recordInspectionResult,
 |-- Ride extends Attraction    reopenAfterInspection, isClosed, getInspectionStatus
 |-- Toilet

Attraction (abstract)           id, name, maxVisitorsPerCycle, operator,
 |-- Ride    implements Inspectable   Queue<Visitor> waitingLine, List<Visitor> visitHistory,
 |-- Show                             int cycleCount; abstract runCycle()

Park                            HashMap<String, Attraction> + HashSet<Visitor>
ParkFileManager                 savePark / loadPark, tolerant of bad files
ParkCounter                     synchronized park-wide served total
AssignmentTwo                   main(): the eight demonstrations
```

## The four OOP pillars

| Pillar | Where | Why there |
| --- | --- | --- |
| Encapsulation | `Person`, `Attraction`, `Park` - private fields, validating setters, copies returned by `getWaitingLine()` / `getVisitHistory()` | outside code can read everything but can never create an invalid visitor or corrupt a queue |
| Inheritance | `Staff`/`Visitor extends Person`; `Ride`/`Show extends Attraction` | the waiting line, history, operator and cycle counter are written once and shared |
| Abstraction | abstract `Person`/`Attraction` with abstract `getRole()` / `runCycle()`; `Inspectable` interface | nobody can create a "generic person" or "generic attraction"; code works through the shared concept |
| Polymorphism | `Ride.runCycle()` refuses when empty/closed/unmanned, `Show.runCycle()` performs to an empty house; `Staff.performInspection` accepts a ride or a toilet | one call behaves correctly for every kind of object, with no `if (kind == ...)` tests |

## Collections and why

| Collection | Used for | Reason |
| --- | --- | --- |
| `Queue<Visitor>` (`LinkedList`) | waiting line | strictly first-in-first-out; `offer` back, `poll` front, iteration is queue order, no capacity limit |
| `List<Visitor>` (`ArrayList`) | visit history | one visitor may be served many times, so repeats must be kept; also sortable |
| `Map<String, Attraction>` (`HashMap`) | the park | find an attraction directly from its ID in one step |
| `Set<Visitor>` (`HashSet`) | distinct visitors | a visitor attending three attractions counts once; needs `equals`/`hashCode` by ID |
| `Comparable<Visitor>` | `compareTo` | natural order by age, so `Collections.sort(list)` needs no argument |
| `Comparator<Visitor>` | `BY_NAME_THEN_TICKET` | second, independent order (name, then ticket type) |

Two counts that must not be confused: **seats served** (`visitHistory.size()`, repeats
count again) and **distinct visitors** (the `HashSet` union, repeats count once).

## Parts, and where they live

| Part | Demo method | Classes / methods |
| --- | --- | --- |
| 1 people | `demoPartOne` | `Person`, `Staff`, `Visitor`, `Collections.sort` |
| 2 attractions | `demoPartTwo` | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `performInspection` |
| 3 waiting line | `demoPartThree` | `joinWaitingLine`, `serveNextVisitor`, `peekNextVisitor`, `displayWaitingLine` |
| 4 visit history | `demoPartFour` | `recordServedVisitor`, `hasServed`, `displayVisitHistory`, `displayHistoryByAge`, `displayHistoryByName` |
| 5 operating | `demoPartFive` | `Ride.runCycle`, `Show.runCycle`, `takeVisitorsFromQueue`, `completeCycle` |
| 6 park | `demoPartSix` | `registerAttraction`, `lookup`, `getSeatCount`, `displaySummary` |
| 7 backup | `demoPartSeven` | `ParkFileManager.savePark` / `loadPark`, `samePark` / `sameAttraction` / `sameStaff` / `sameVisitor` / `sameVisitorList` |
| 8 concurrency | `demoPartEight` | `ParkCounter`, `AttractionTask`, `ExecutorService.submit`, `Future.get()` |

## Backup file

One file, one record per line, `|` separated, `#` for comments:

```
STAFF  |10001|John|30|Ride Operator
VISITOR|20001|Alice|18|Premium
ATTR   |RIDE|R001|Roller Coaster|3|10001|1|90
ATTR   |SHOW|S001|Magic Show|10|10002|1|25
WAITING|R001|20004
SERVED |R001|20001
```

`ATTR` fields: type, id, name, max per cycle, operator id (`-` for none), cycles run,
ride top speed or show duration. Restore order is people, then attractions, then
operators, then waiting lines, then histories; waiting and served lines keep their order,
so queue order and repeat visits survive.

Failure handling: a missing or unreadable file is reported and the program carries on. Each
record type has an expected field count (STAFF 5, VISITOR 5, ATTR 8, WAITING/SERVED 3), and a
record with the wrong count, a value that is not a number (`NumberFormatException`), an
unknown record type, an empty field, a duplicate ID, or a `WAITING`/`SERVED` line that points
at an unknown attraction or visitor is reported and skipped, so one bad line never costs the
rest of the park's data. The operator field of an `ATTR` record must be `-` (nobody) or a
staff ID: an empty value is treated as a corrupt record and skipped, not as "no operator".
An `ATTR` record with an unknown operator ID is a softer case: the attraction is restored
without an operator and a warning is displayed, because the attraction itself is still valid.
An attraction is only registered after every field has been converted and validated, so a bad
record can never leave a half-built attraction in the park. Every reader and writer uses
try-with-resources, and each restore is verified field by field (`samePark` compares the
attraction data, the subclass field, the operator and the full waiting-line and history
lists in order).

## Concurrency

`Executors.newFixedThreadPool(3)` runs three attractions at once; each attraction's work is
a `Runnable` (`AttractionTask`) that runs its cycles and adds what it served to the one
shared `ParkCounter`. `Future.get()` is called on every submitted task and only then is the
final total printed. A failing or interrupted wait does not end the waiting: the exception
is handled inside the per-task loop, so every attraction is still allowed to finish before
the totals are read, and an interrupt is restored on the main thread afterwards.
`ParkCounter.addVisitorsServed` is `synchronized`, so two threads cannot read-add-write the
same old value; an empty-house show adds 0, because it finished a cycle but served nobody.
The demo prints one park-wide total and checks it against the sum of the attractions' own
histories. The interleaving of the console lines varies between runs, because thread
scheduling is not deterministic.

## What to say in the video

1. `Attraction` holds the shared machinery; `runCycle()` is the only thing each subclass
   supplies - abstraction, inheritance and polymorphism in one place.
2. `Inspectable` is an interface because `Ride` and `Toilet` share no ancestor; that is why
   one `performInspection` covers both, and why `Show` is excluded.
3. `Queue`/`List`/`Map`/`Set` each answer a different question: order, repeats, lookup by
   key, uniqueness. A set can never replace the histories.
4. Part 7 keeps reading after a bad line; Part 8 waits on the futures and uses
   `synchronized`, so the final total is always correct.