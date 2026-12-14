## Known limitations
- **In-memory only.** Reservations live in memory and are lost when the application stops. There is no database.
- **Single instance.** Thread safety relies on one lock per car type, which works only within one JVM.
- **No cancellation or modification.** A confirmed reservation cannot be cancelled or changed.
- **Fixed fleet.** The fleet is immutable.
- **No cleanup.** Past reservations are never remove.
- **No specific car assignment.** The service guarantees that *some* car of the requested type is free for the whole period, but not which one.
- **Whole days only.** The rental length is a number of calendar days.

## Tradeoffs
- **Reserving a type, not a specific car.**
- **Sweep line instead of counting overlapping reservations.** More complex, but correct: two reservations that overlap the requested period but not each other do not block it.
- **Half-open intervals `[start, end)`.** A car returned at 10:00 can be rented again at 10:00.
- **Lock per car type instead of one global lock.** Requests for different types don't wait for each other.
