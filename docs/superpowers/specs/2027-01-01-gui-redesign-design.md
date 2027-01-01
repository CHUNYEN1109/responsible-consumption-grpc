# GUI redesign: cards

Status: approved and built

## Why

The screens are hard to read and hard to change. Every feature prints into one shared text box, and the layout is generated code. The new GUI should be simple, readable and maintainable.

## Approaches

| Style | Trade-off |
|---|---|
| **A. Cards (chosen)** | Everything visible at once and the least code, but the plainest look |
| B. Sidebar | Focused pages, but more clicks and navigation code for three features |
| C. Pet first | Feels like a game, but highlights the pet, whose values are fixed |

## Screens

**Login:** a centred white card with User ID, Password and Log in.
- Enter in either field logs in.
- While waiting, the button is disabled and reads "Logging in...".
- On failure, a message appears in the card: "Couldn't log in. Check your details and that the server is running." The client returns the same `false` for both causes, so the message names both.
- On failure the password is cleared and the user ID stays. Today both are cleared.

**Main:** a title and three cards. Each card shows its own results and errors.

| Card | Controls | Result |
|---|---|---|
| Product impact | Product ID, Look up (or Enter) | Manufacturer, material, carbon, impact points; or "Product X not found." |
| Today's trips | Walk, Metro, Bus, Finish day | Trips so far; after Finish day, the date, total credit and total carbon |
| Your pet | Refresh | Level and credit, also loaded when the screen opens |

- Finish day is disabled until a trip is logged.
- The next trip after Finish day starts a new list.
- If the trip stream fails, the card shows the error and the next trip starts a new stream. A late error from an old stream must not clear a newer one, as today.

## Code

All in `dissys.ca1dis`:

- `Theme`: colours, fonts, spacing, FlatLaf setup, and small helpers for cards, buttons and labelled values. The only place styling lives.
- `ProductPanel`, `TripsPanel`, `PetPanel`: one card each, taking an `RCPgameClient`.
- `GuiCallbacks`: moves gRPC callbacks onto the GUI thread and turns gRPC errors into readable text.
- `LoginSystemGui`, `MainServerGui`: keep their names and constructors, so `RCPgameClient` needs no change. `MainServerGui` only arranges the panels.

Both `.form` files are deleted and the layouts are handwritten, so the NetBeans visual designer no longer works for these screens.

## Constraints

- Java 8 source level.
- One new dependency: `com.formdev:flatlaf:3.8.1`.
- Server, `.proto` files and `RCPgameClient` are unchanged.
- gRPC callbacks update the GUI only through `SwingUtilities.invokeLater`.

## Testing

JUnit tests drive each panel against the in-process server already used by `ServicesTest`. The existing 10 tests must still pass. The real windows are checked by running the server and client.

README.md and CLAUDE.md are updated to match.

## Not included

Log out, sign-up, dark mode, linking the pet to real activity, and any server change.
