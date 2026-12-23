# Library Management System

A general lending library in Java: members borrow, return, wait for and extend loans of books, e-books and journals. The library rules are plain Java with no framework, and eight design patterns each solve a real problem in them.

**Status:** stage 1 of 4 is done, the core with tests and a console demo. Data lives in memory and is gone when the program ends. Next come a database (2), a REST API with login (3) and web pages (4).

## Run it

You need JDK 25 and Maven.

```
mvn package
java -jar target/library.jar
```

The first command also runs the tests. The second plays a scripted month at the library. If the ₹ sign looks wrong on Windows, run `chcp 65001` first.

## How it is organised

| Package | Holds | May use |
| --- | --- | --- |
| `domain.item` | Items, copies and their states, sections, the waitlist | `domain` |
| `domain.member` | Members, borrowing policies, fine rules | `domain` |
| `domain.loan` | Loans, fines, extension requests and who approves them | `domain` |
| `service` | One class per job (catalog, desk, holds, extensions), events, repository interfaces | `domain` |
| `persistence.memory` | In-memory versions of the repositories | `service`, `domain` |
| `demo` | The console demo | everything |

`Library` connects the pieces. The rules' numbers, such as loan limits and fines, are in `src/main/resources/library.properties`.

## Design patterns

| Pattern | Where | Problem it solves |
| --- | --- | --- |
| Simple Factory | `ItemFactory` | One place checks a request and picks Book, EBook or Journal |
| Composite | `CatalogNode`, `Section`, `LibraryItem` | Counting works the same on one item or a whole section |
| Iterator | `CatalogIterator` | Walks nested sections without exposing how they are stored |
| State | `CopyState`: `Available`, `OnHold`, `Issued`, `Lost` | Illegal moves are refused without long if-else chains |
| Strategy | `FineStrategy`: `DailyFine`, `GracePeriodFine`, `NoFine` | Fine rules vary by member without touching `Loan` |
| Decorator | `ExtraLoans`, `LongerLoans` around a `BorrowingPolicy` | Membership perks stack in any combination |
| Observer | `LibraryEventListener`: `MemberNotifier`, `AuditLog` | The desk does not know who reacts to a return |
| Chain of Responsibility | `ExtensionHandler` and its three approvers | A request goes to the lowest level allowed to approve it |

`SearchQuery` also uses a small Builder for its optional filters.

## Rules worth knowing

- A copy that comes back, is found or is newly added goes to the longest-waiting member first. `Copy.shelve` is the only route to the shelf, so no caller can skip the waitlist.
- Extension limits apply to a loan's total: 7 days are automatic if nobody is waiting, a librarian can approve up to 21 and an admin up to 60.
- A late fine never exceeds the item's replacement price. Losing a borrowed copy costs that price.
