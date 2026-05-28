<div align="center">

# 🎩 Java Monopoly
### A Two-Player Monopoly-Style Board Game with JavaFX GUI

A Java implementation of Monopoly featuring **property buying**, **rent collection**, **house and hotel building**, **jail mechanics**, and **save/load** — playable through both a console interface and a fully interactive **JavaFX GUI**.

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-GUI-0078D7?style=for-the-badge&logo=java&logoColor=white)
![OOP](https://img.shields.io/badge/Paradigm-OOP-6A0DAD?style=for-the-badge&logo=buffer&logoColor=white)
![Serializable](https://img.shields.io/badge/Save%2FLoad-Java_Serialization-FF6600?style=for-the-badge&logo=files&logoColor=white)

<img width="680" alt="MonopolyFX Game Board" src="https://github.com/user-attachments/assets/a7a2755a-78ba-4aca-b980-3ca8cce37929" />

</div>

---

## How It Works

1. Two players start with **$1,500** each and take turns rolling two dice
2. Players land on properties and can **buy them** if unowned, or **pay rent** if owned by the other player
3. Once a player owns a full color set they can **build houses** ($100 each) and upgrade to a **hotel** ($200) — rent scales up with each building
4. Rolling **doubles** grants an extra turn — rolling doubles **3 times in a row** sends you to jail
5. In jail, you pay **$50** to get out or wait it out
6. A player who runs out of money goes **bankrupt** — all their properties are released
7. Use **Save** to write the game state to `monopolySave.dat` and **Load** to resume it any time

**Game features:** 🎲 Dice rolling · 🏠 Houses & hotels · 🚔 Jail · 💾 Save/load · 💸 Rent scaling

---

## Setup

**Requirements:** Java 17+ · JavaFX SDK

**1. Clone & compile**
```bash
git clone https://github.com/aminabk99/Java_Monopoly
cd Java_Monopoly
javac --module-path /path/to/javafx/lib --add-modules javafx.controls Monopoly.java MonopolyApp.java
```

**2. Run the JavaFX GUI**
```bash
java --module-path /path/to/javafx/lib --add-modules javafx.controls MonopolyApp
```

**3. Or run the console version**
```bash
javac Monopoly.java
java Monopoly
```

---

## Files

- `Monopoly.java` — core game engine: `Player`, `Property`, `Board` classes with all game logic and console interface
- `MonopolyApp.java` — JavaFX GUI wrapping the same `Board` engine with buttons, property list, player stats, and log output

---

## Hardest Part
**The doubles mechanic** — tracking consecutive doubles across recursive turns without an infinite loop required careful state management on the `Player` object. Three doubles in a row must jail the player and stop the recursion, while one or two doubles must keep the turn going cleanly.

## Most Interesting
**Java Serialization for save/load** — the entire `Board` object graph (players, properties, ownership state) serializes to a single `.dat` file with `ObjectOutputStream`. The only catch is that `Random` is `transient` so it had to be re-initialized on load — a small but important detail.

---

## Future Improvements
- Full 40-space board with all classic Monopoly properties
- Chance and Community Chest cards
- 3–4 player support
- Animated player tokens on a visual board

---

<div align="center">
  <sub>Built by <a href="https://github.com/aminabk99">Amina Bilal</a> · <a href="https://linkedin.com/in/amina-bilal-926340382">LinkedIn</a></sub>
</div>
