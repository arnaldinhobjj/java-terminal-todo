# Java Terminal Todo List

A simple to-do list that runs in the terminal. Tasks are kept in an array while the program runs. Option 5 saves the list to a `.txt` file with a name you choose (`.txt` is added if you leave it off); saving again with the same name replaces the file.

## Files

- `src/Task.java` – a task: its title and whether it is done
- `src/Main.java` – the menu and the actions (add, view, mark done, delete, save to file)

## Run it (JDK 17 or newer)

macOS / Linux:

```bash
./run.sh
```

Windows:

```bat
run.bat
```

Or by hand:

```bash
javac -d out src/*.java
java -cp out Main
```

## Menu

```text
=== TODO LIST ===
1. Add task
2. View tasks
3. Mark task as done
4. Delete task
5. Save to file
0. Exit
```

The list holds up to 10 tasks.
