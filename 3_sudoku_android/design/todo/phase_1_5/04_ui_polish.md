# Step 4: Polish the UI

Note: More conversational with AI tools about the UX polish in the app.

- [x] (bug found) Reset Notes input mode when loading a default board.
- [x] (bug found) Decouple instrumented tests from app flow.
- [x] Use a restrained accent for Notes mode instead of magenta with black boxes.
- [x] Improve popup strings.
- [x] Emphasize the main game-progressing button (e.g. "Lock in Givens").
- [x] (Idea) Use smaller buttons, possibly a grid other than circles.
- [x] (Idea) Change the feel of the control buttons.
- [x] (Idea) Add a "Game phase: X" label between the grid and the buttons, with an "Input: Notes" line.
- [x] (Idea) Make the Notes button visibly selected when Notes mode is on.
- [x] (idea) Reposition blank-board reset and sample-board loading into a "New puzzle" menu near the top.
- [x] (Idea) Add emojis to the control buttons.
- [x] (Idea) Lighten the gray given cells so the board feels less heavy.
- [x] (Idea) Revisit strings of sample boards.
- [ ] (Stretch) Offer Reset game in the impossible-state popup and warn before replacing a puzzle in progress with a blank or sample board, allowing cancellation.
- [ ] (stretch) Revisit app theme.
- [x] (Stretch) Clear conflict highlights when a cell is updated, avoiding stale highlights on other cells.

## Deferred

- Distinct selection, given, and conflict indicators, including overlapping states: [Phase 4, Step 1](../phase_4/01_future_enhancement_ideas.md).

## Rejected/abandoned

- Show a conflict count in the conflict popup (e.g. "2 conflicts found").
- Use different keypad states for givens, playing, and notes phases.
