# Java Terminal Todo List

A to-do list that runs in the terminal. You can add tasks (with or without a due date), view them, mark them done, delete them, search them, and save or load the list as a `.txt` file.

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

The last line should say `28 passed, 0 failed`.

## Menu

```text
=== TODO LIST ===
1. Add task
2. View tasks
3. Mark task as done
4. Delete task
5. Search tasks
6. Save to file
7. Load from file
0. Exit
```

## Classes

| File | What it does | Lecture |
|---|---|---|
| `src/Task.java` | Abstract class for every task: title, done, `toString` | Week 7, Week 9 |
| `src/SimpleTask.java` | A task with only a title (`extends Task`) | Week 9 |
| `src/DeadlineTask.java` | A task with a due date; adds the date to `toString` | Week 9 |
| `src/TaskList.java` | Keeps the tasks in an array that grows when full; add, mark done, remove, search | Lecture 5, Lab 8 |
| `src/TaskFile.java` | Saves and loads the list with `FileWriter` and `Scanner` | Lecture 10 |
| `src/Main.java` | The menu: reads input and prints messages | Bootcamp, Weeks 1–3 |
| `src/TaskListTest.java` | Unit tests written like `CartCalculatorTest` | Week 6 |

`src/FilesClass.java` is a separate practice file from the Lecture 10 slides and is not used by the app.

## Design choices

- **Main only talks to the user.** All the work on tasks is in `TaskList`, so `TaskListTest` can test it without typing into the menu.
- **An array that grows** instead of a fixed size: it starts with room for 5 and doubles when full, copying the tasks across (Lab 8). An `ArrayList` would do this for you, but the array shows how it works.
- **`Task` is abstract** because a plain "task" is never created: it is always a `SimpleTask` or a `DeadlineTask`. The shared code is written once in `Task`.
- **Polymorphism:** `viewTasks` prints every task the same way (`list.get(i)`), but a `DeadlineTask` adds its date because it has its own `toString`. `TaskFile` asks each task for `getType()` and `getDueDate()` instead of checking which class it is.
- **Errors do not crash the program:** letters typed for a number are caught (`InputMismatchException`), and a file that cannot be saved or loaded gives a message and keeps the current list (`IOException`, `FileNotFoundException`, `finally` closes the file).
- **Save format:** 4 lines per task (type, title, done, due date), so loading only needs `nextLine()`.

## Requirements and tests

| Requirement | Test cases (TestCaseTemplate.xlsx) | Unit tests (TaskListTest) |
|---|---|---|
| R1 Add a task, with an optional due date | TC-001, TC-002, TC-003 | addsTask, taskTypesDescribeThemselves |
| R2 View tasks | TC-001, TC-004 | |
| R3 Mark a task as done | TC-005, TC-007, TC-010 | marksTaskDone, rejectsInvalidPositions |
| R4 Delete a task | TC-006, TC-007, TC-010 | removesFromMiddle, rejectsInvalidPositions |
| R5 Wrong input does not crash the program | TC-008, TC-009 | |
| R6 The list holds more than 5 tasks | TC-011 | growsPastFiveTasks |
| R7 Search tasks by a word in the title | TC-012 | searchFindsMatches |
| R8 Save the list to a named .txt file | TC-013 to TC-016 | saveThenLoadKeepsTasks |
| R9 Load a saved list | TC-017 to TC-019 | saveThenLoadKeepsTasks, loadMissingFileReturnsNull |
| R10 Exit | TC-020 | |

## Known limits

- Search is case-sensitive ("milk" does not find "Milk").
- Due dates are free text and are not checked.
- Saving with a file name that already exists replaces that file.
