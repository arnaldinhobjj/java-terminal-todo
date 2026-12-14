# Java Terminal Todo List

A to-do list that runs in the terminal. You can add normal or important tasks, view them, mark them done, delete them and search them. Every change is saved straight away to `todo.txt`. Files are kept in the folder you run the program from. The screen is cleared before the menu is shown; after each action the program waits for Enter so you can read the result first.

## Run it (JDK 17 or newer)

Open a terminal in the project folder (the one that holds `src`). First compile the code, then run it.
The same commands work on macOS, Linux and Windows:

```bash
javac -d out src/*.java
java -cp out Main
```

`javac` turns the `.java` files in `src` into `.class` files in `out`; `java` then runs the `Main` class from `out`.

## Run the unit tests

```bash
javac -d out src/*.java
java -cp out TaskListTest
```

The last line should say `32 passed, 0 failed`.

## Menu

```text
=== TODO LIST ===
1. Add task
2. View tasks
3. Mark task as done
4. Delete task
5. Search tasks
0. Exit
```

## Classes

| File | What it does | Lecture |
|---|---|---|
| `src/Task.java` | Abstract parent class for every task: private title and done, getters, `markDone`, `toString`, abstract `getType` | Weeks 7 and 9 |
| `src/NormalTask.java` | An everyday task (`extends Task`) | Week 9 |
| `src/ImportantTask.java` | A task shown with "(important)" (`extends Task`, overrides `toString`) | Week 9 |
| `src/TaskList.java` | Keeps the tasks in an array that grows when full; add, mark done, remove, search | Lecture 5, Lab 8 |
| `src/TaskFile.java` | Saves and loads the list with `FileWriter` and `Scanner` | Lecture 10 |
| `src/Main.java` | The menu: reads input and prints messages | Bootcamp, Weeks 1–3 |
| `src/TaskListTest.java` | Unit tests written like `CartCalculatorTest` | Week 6 |

## Design choices

- **Main only talks to the user.** All the work on tasks is in `TaskList`, so `TaskListTest` can test it without typing into the menu.
- **An array that grows** instead of a fixed size: it starts with room for 5 and doubles when full, copying the tasks across (Lab 8). An `ArrayList` would do this for you, but the array shows how it works.
- **An abstract `Task` with two subclasses (Week 9).** There are two real kinds of task: a normal task and an important one, which is shown differently. Each passes the "is-a" test (an ImportantTask is a Task). The shared code (title, done mark, `markDone`, `toString`) is written once in `Task`; `ImportantTask` only adds its label by reusing `super.toString()`. `Task` is abstract because a task is always one of the two kinds, so a plain `Task` is never made.
- **Polymorphism instead of if/else.** `TaskList` keeps both kinds in one `Task[]` array. Printing a task runs its own `toString`, and saving runs its own `getType`, so `TaskList`, `viewTasks` and `TaskFile.save` never check which kind a task is. The only place that checks the type is `TaskFile.createTask`, when a word in the file has to become an object again.
- **Why not one class with a `boolean important` field?** That would also work, but every place that shows a task would need an `if (important)`. With a subclass, the difference lives in one class, and another kind of task could be added later without changing `TaskList` or `Main`.
- **Private fields:** a task can only be marked done through `markDone()`, and its title can never change.
- **Errors do not crash the program:** letters typed for a number are caught (`InputMismatchException`), and a file that cannot be saved or loaded gives a message and keeps the current list (`IOException`, `FileNotFoundException`, `finally` closes the file).
- **Automatic saving:** every add, mark done and delete saves the whole list at once, so the file always matches the screen and nothing is lost if the program is closed. Selecting Add task creates `todo.txt` automatically if it does not exist. There is no Save or Load option to forget.
- **Which file:** at start the program opens `todo.txt` if it exists. Every add, mark done and delete saves to `todo.txt`; the program never asks the user to name a file. `TaskFile` takes the file name as a parameter so the unit tests use their own file.
- **A file that is not a to-do list is never overwritten.** If `todo.txt` cannot be read, `fileIsUsable` is set to false and `saveToFile` refuses to save. This was a real bug found by TC-017: adding a task used to wipe out the file.
- **Save format:** 3 lines per task (`normal` or `important`, then the title, then `true` or `false`), so loading only needs `nextLine()`. The type comes first so loading knows which class to create. If the type or the done line is anything else, the file is rejected.
- **Clearing the screen** prints the terminal code `\033[H\033[2J` and then `System.out.flush()`. The "Press Enter to continue..." pause stops the result from being wiped before you read it.

## Code style

The same standard is used in every file, and the editor applies it automatically:

- **Formatting:** `.editorconfig` sets 4-space indents, no tabs, UTF-8, a newline at the end of each file and no trailing spaces. `.vscode/settings.json` turns on format-on-save with the Java formatter, so every saved file is formatted the same way. Opening braces stay on the same line (standard Java style). Lines are kept under 110 characters.
- **Naming (Java conventions):** classes are nouns in PascalCase (`TaskList`), methods are verbs in camelCase (`markTaskDone`, `readTaskIndex`), and yes/no methods start with `is` (`isDone`, `isValidIndex`). Variables say what they hold (`taskCount`, `matchingTasks`, `biggerArray`) and there are no abbreviations; the only short names are the loop counter `i` and the exception `e`, which are standard Java.
- **Comments:** every class and method has a `/** ... */` comment that says what it does and why it was done that way (for example why the array doubles, why search refuses an empty word, why `TaskFile` returns `true`/`false` instead of printing). Line comments are only used where a single line needs its reason explained.

## Requirements and tests

| Requirement | Test cases (TodoTestCase.xlsx) | Unit tests (TaskListTest) |
|---|---|---|
| R1 Add a task | TC-001, TC-002 | addsTask, taskShowsItsState |
| R2 View tasks | TC-001, TC-003 | |
| R3 Mark a task as done | TC-004, TC-006, TC-009 | marksTaskDone, rejectsInvalidPositions |
| R4 Delete a task | TC-005, TC-006, TC-009 | removesFromMiddle, rejectsInvalidPositions |
| R5 Wrong input does not crash the program | TC-007, TC-008 | |
| R6 The list holds more than 5 tasks | TC-010 | growsPastFiveTasks |
| R7 Search tasks by a word in the title | TC-011 | searchFindsMatches |
| R8 Save every change automatically to todo.txt, never over a file that is not a to-do list | TC-012, TC-013, TC-016, TC-017 | saveThenLoadKeepsTasks |
| R9 Open the saved todo.txt list | TC-014, TC-015, TC-016, TC-017, TC-023 | saveThenLoadKeepsTasks, loadMissingFileReturnsNull, loadUnknownTypeReturnsNull |
| R10 Exit | TC-019 | |
| R11 Clear the screen before the menu | TC-018 | |
| R12 Mark a task as important when it is added | TC-021, TC-022, TC-023 | importantTaskShowsLabel, saveThenLoadKeepsTasks |

## Version control

The project is a Git repository. Run `git log --stat` to see each stage of development: the first packaged version, the simplified year-one version, adding `TaskList`, file saving and tests, and the final clean-up. Compiled files (`out/`, `*.class`) and the files the program writes (`*.txt`) are listed in `.gitignore` so they are never committed.

## Known limits

- Search is case-sensitive ("milk" does not find "Milk").
- Clearing the screen needs a terminal that understands the clear code (macOS Terminal, Linux, Windows Terminal). An old Windows command prompt may print odd symbols instead.
