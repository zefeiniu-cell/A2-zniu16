# Arcana After Dark

PROG2004 Assessment 2

Zefei Niu (`zniu16`)

This project models one day at Arcana After Dark. Visitors get a wristband at the Fool's Reception and keep the same number if they flip it. The attraction codes use tarot card numbers. `12-R01` is the Hanged Man Roller Coaster.

## How to run it

Open the project folder in VS Code, then open `src/AssignmentTwo.java` and run `main`.

| Startup choice | Action |
| --- | --- |
| `1` | Open the park desk and choose an operation |
| `2` | Run the scripted examples for Parts 1–8 and return to the startup menu |
| `0` | Exit |

In the desk menus, use `0` to go back or cancel. To run the scripted examples directly, use these commands from the project folder. The project was checked with Java 21.

```text
javac -encoding UTF-8 -Xlint:all -d out -sourcepath src src/AssignmentTwo.java
java -cp out AssignmentTwo --demo
```

The `--demo` run needs no keyboard input. It prints 66 `[PASS]` checks and exits after Part 8.

## A first check at the park desk

Start with a fresh park. Open the desk and choose `1 Reception records`, then `1 Register visitor`. Enter `Elder`, age `70`, and choose `1` for Pumpkin Orange.

Go to `2 Attractions and queues`, then `4 Join a queue`. Pick `12-R01`, choose Elder, and confirm. The desk shows the coaster's 12–65 age limit and refuses to add Elder to the line. Choose `2 Attractions and queues` again, then `5 View a queue`, to check that the line is still empty.
