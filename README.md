# Java Terminal Todo List

A to-do list that runs in the terminal. You can add tasks, view them, mark them done, delete them, search them, and search them. Every change is saved straight away: to `todo.txt` if it exists, otherwise to a file you name when you add your first task. Files are kept in the folder you run the program from. The screen is cleared before the menu is shown; after each action the program waits for Enter so you can read the result first.

## Run it (JDK 17 or newer)

macOS / Linux:

```bash
./run.sh
```

Windows:

```bat
run.bat
```

## Run the unit tests

macOS / Linux:

```bash
./test.sh
```

Windows:

```bat
test.bat
```

The last line should say `26 passed, 0 failed`.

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
| `src/Task.java` | One task: private title and done, getters, `toString` | Week 7 |
| `src/TaskList.java` | Keeps the tasks in an array that grows when full; add, mark done, remove, search | Lecture 5, Lab 8 |
| `src/TaskFile.java` | Saves and loads the list with `FileWriter` and `Scanner` | Lecture 10 |
| `src/Main.java` | The menu: reads input and prints messages | Bootcamp, Weeks 1–3 |
| `src/TaskListTest.java` | Unit tests written like `CartCalculatorTest` | Week 6 |

`src/FilesClass.java` is a separate practice file from the Lecture 10 slides and is not used by the app.

## Design choices

- **Main only talks to the user.** All the work on tasks is in `TaskList`, so `TaskListTest` can test it without typing into the menu.
- **An array that grows** instead of a fixed size: it starts with room for 5 and doubles when full, copying the tasks across (Lab 8). An `ArrayList` would do this for you, but the array shows how it works.
- **One `Task` class, no subclasses.** Every task is the same kind of thing (a title and a done mark), so inheritance would add classes without adding anything. Its fields are private, so a task can only be marked done through `markDone()`.
- **Errors do not crash the program:** letters typed for a number are caught (`InputMismatchException`), and a file that cannot be saved or loaded gives a message and keeps the current list (`IOException`, `FileNotFoundException`, `finally` closes the file).
- **Automatic saving:** every add, mark done and delete saves the whole list at once, so the file always matches the screen and nothing is lost if the program is closed. There is no Save or Load option to forget.
- **Which file:** at start the program opens `todo.txt` if it exists. If not, the first added task asks for a file name. A name that already exists is loaded first, so saving adds to its tasks instead of wiping them; a file that is not a to-do list is refused, so it is never overwritten. `TaskFile` takes the file name as a parameter so the unit tests use their own file.
- **Save format:** 2 lines per task (title, then `true` or `false`), so loading only needs `nextLine()`. If the second line is not `true` or `false`, the file is rejected.
- **Clearing the screen** prints the terminal code `\033[H\033[2J` and then `System.out.flush()`. The "Press Enter to continue..." pause stops the result from being wiped before you read it.

## Code style

The same standard is used in every file, and the editor applies it automatically:

- **Formatting:** `.editorconfig` sets 4-space indents, no tabs, UTF-8, a newline at the end of each file and no trailing spaces. `.vscode/settings.json` turns on format-on-save with the Java formatter, so every saved file is formatted the same way. Opening braces stay on the same line (standard Java style). Lines are kept under 110 characters.
- **Naming (Java conventions):** classes are nouns in PascalCase (`TaskList`), methods are verbs in camelCase (`markTaskDone`, `readTaskIndex`), and yes/no methods start with `is` (`isDone`, `isValidIndex`). Variables say what they hold (`taskCount`, `matchingTasks`, `biggerArray`) and there are no abbreviations; the only short names are the loop counter `i` and the exception `e`, which are standard Java.
- **Comments:** every class and method has a `/** ... */` comment that says what it does and why it was done that way (for example why the array doubles, why search refuses an empty word, why `TaskFile` returns `true`/`false` instead of printing). Line comments are only used where a single line needs its reason explained.

## Requirements and tests

| Requirement | Test cases (TestCaseTemplate.xlsx) | Unit tests (TaskListTest) |
|---|---|---|
| R1 Add a task | TC-001, TC-002 | addsTask, taskShowsItsState |
| R2 View tasks | TC-001, TC-003 | |
| R3 Mark a task as done | TC-004, TC-006, TC-009 | marksTaskDone, rejectsInvalidPositions |
| R4 Delete a task | TC-005, TC-006, TC-009 | removesFromMiddle, rejectsInvalidPositions |
| R5 Wrong input does not crash the program | TC-007, TC-008 | |
| R6 The list holds more than 5 tasks | TC-010 | growsPastFiveTasks |
| R7 Search tasks by a word in the title | TC-011 | searchFindsMatches |
| R8 Save every change automatically, asking for a file name if there is none | TC-012, TC-013, TC-016, TC-017 | saveThenLoadKeepsTasks |
| R9 Open the saved list (todo.txt or a named file) | TC-014, TC-015, TC-017 | saveThenLoadKeepsTasks, loadMissingFileReturnsNull |
| R10 Exit | TC-019 | |
| R11 Clear the screen before the menu | TC-018 | |

## Version control

The project is a Git repository. Run `git log --stat` to see each stage of development: the first packaged version, the simplified year-one version, adding `TaskList`, file saving and tests, and the final clean-up. Compiled files (`out/`, `*.class`) and the files the program writes (`*.txt`) are listed in `.gitignore` so they are never committed.

## Known limits

- Search is case-sensitive ("milk" does not find "Milk").
- Clearing the screen needs a terminal that understands the clear code (macOS Terminal, Linux, Windows Terminal). An old Windows command prompt may print odd symbols instead.
- To use a file other than `todo.txt` when `todo.txt` exists, rename or move `todo.txt` first.
