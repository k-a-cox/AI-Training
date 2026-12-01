# AI-Training

A collection of programming assignments and projects developed with AI assistance.

## General knowledge building / takeaways

### For daily use - 
- GPT is useful for setting up a new IDE or fetching a program. It will do the "basic but tedious thoughts" in the background so you can remain productive elsewhere in parallel.
- Sometimes its easier to type the changes directly instead of hoping the GPT model will get what you want to update a file somewhere... Plus manual work is free while GPT work needs credits...

### For development - 
- Keep todo lists split into small files that close.
- Swap to a new thread when you finish a todo section. Otherwise the thread context will quickly snowball away,
- Different IDEs have different model preferences.
  - Visual Studio Community latched onto GPT-6 Luna.
  - Android Studio seems to latch onto a more expensive Claude Sonnet 5.5 model. (Doing Phase 1 todo steps 4 & 5 in Sudoku ate 900 credits before I restructured my prompt engineering)

**AI-assisted documentation:** Used Claude Sonnet 5.5 (for logic) and GPT-6 Luna (for minor tasks) to rewrite directives in an attempt to minimize credit usage going forward. I attempted to take advantage of tokens by forking the progress constantly after the previous content got stale.

## Projects

### [1_python_homework](1_python_homework/)

Personal expense tracker assignment, with Python, C#, and Java examples.
See the [project README](1_python_homework/README.md) for details and instructions.

**AI-assisted development:** VS Code Copilot was used to help generate the assignment and write the expense-tracker code. The implementation was tested with valid, invalid, and edge-case inputs and compared with the assignment requirements.

### [2_chess](2_chess/)

A local two-player chess game for Windows, built with C# and Windows Forms.
See the [project README](2_chess/README.md) for features, run instructions, and project status.

**AI-assisted development:** GPT models were used to plan and implement the application, primarily GPT-6 Luna in Agent mode, with some Plan mode usage. The workflow is to prompt for next steps, have the model generate the development plan and changes, sanity-check those changes, and then ask GPT to make the commits.

### [3_sudoku_android](3_sudoku_android/)

A native Android Sudoku app built with Kotlin and Jetpack Compose. The manual game is playable end to end, with on-screen entry, givens validation and locking, candidate notes, solution verification, and conflict highlighting. The core UI updates are complete; planned work includes an automatic solver and camera-based clue entry as a stretch goal.

See the [project README](3_sudoku_android/README.md) for setup and run instructions, the [Sudoku design document](3_sudoku_android/design/SODUKO_DESIGN.md) for scope and architecture, and the [TODO index](3_sudoku_android/design/todo/index.md) for implementation progress.

**AI-assisted development:** GPT models are used primarily as interactive assistants for local development, helping refine the overall design and patterns, explain options, review focused changes, and suggest tests or next steps. Claude Sonnet 5.5 also helped update the UI and generate sample boards for testing. Development is not fully automated: changes are implemented and reviewed locally, with the playable manual workflow exercised in the Android emulator and checked with a build and unit tests. Project documentation summarizes the completed conflict-feedback, instrumentation, and UI-polish work. GPT-6 Luna in Agent mode has been used most often, with some Plan mode usage.

### [4_fullstack](4_fullstack/)

OrderOps is a learner-led orders-and-inventory project that starts as a modular ASP.NET Core .NET 10 API with SQL Server persistence and a responsive React/TypeScript frontend styled with SCSS. After the core project, an optional Phase 4 adds one independent Product Catalog microservice and carries it through SQL/BI and React. Two separate warehouses on one SQL Server instance compare classic SSIS/SSAS/SSRS with T-SQL loads, Power Query, and Power BI using identical data and metric definitions.

See the [project README](4_fullstack/README.md), [design](4_fullstack/design/DESIGN.md), and [TODO index](4_fullstack/design/todo/index.md), including the indexed Phase 4 microservice tasks. The documentation and directory foundation are captured; application scaffolding and installations have not started. The intended Windows host and existing Visual Studio/.NET setup are inventoried; the development topology is same-host with BI services staged.

**AI-assisted development:** GitHub Copilot is intended primarily as a chat-based tutor and guide for design choices, IDE workflows, service boundaries, and focused reviews. The learner authors and validates the implementation; Copilot edits, scaffolds, installs, and runs commands only when explicitly asked for the specific action. Documentation updates are batched at milestones.
