# Pokémon Game

A Pokémon-inspired game developed in Java, using Object-Oriented Programming principles. The project features Pokémon creation and management, turn-based battles, and a move shop, all accessible through a graphical user interface.

## Features

- **Pokémon Management:** Create and manage your Pokémon collection.
- **Pokémon Gallery:** Browse the Pokémon available in your collection.
- **Turn-Based Battles:** Battle against opponents using Pokémon moves and type advantages.
- **Move Shop:** Purchase new moves using in-game currency.
- **Experience System:** Earn XP through battles and progress with your Pokémon.
- **Save System:** Store and load game data using external files.
- **Graphical User Interface:** Navigate the game through interactive menus and screens.

## Technologies

- Java (JDK 14 or later)
- Java Swing for the graphical user interface
- Object-Oriented Programming
- File handling for data persistence

No external libraries are required.

## Project Structure

| Package | Description |
|---|---|
| `pokemon` | Pokémon classes, types and related attributes. |
| `battle` | Battle mechanics and damage calculations. |
| `moves` | Move definitions and move-related functionality. |
| `menu` | Graphical interface, menus and game navigation. |
| `external_memory` | Data storage and loading functionality. |

`PokemonGame.java` is the main entry point.

## Requirements

- Java Development Kit (JDK), version 14 or later.
- No additional dependencies are required.

## How to Run

1. Clone the repository:

   ```bash
   git clone https://github.com/beatrizalvess6/pokemons.git
   ```
2. Navigate to the project root directory:

   ```bash
   cd pokemons
   ```
3. Compile the source files:

   ```bash
   mkdir -p out
   javac -encoding UTF-8 -d out PokemonGame.java external_memory/*.java menu/*.java battle/*.java moves/*.java pokemon/*.java
   ```
4. Run the game:

   ```bash
   java -cp out PokemonGame
   ```
Alternatively, the project can be opened and executed using an IDE that supports Java, such as IntelliJ IDEA.

## Authors
Developed as a university project by:
- Ana Marta Silva
- Beatriz Alves
- Inês Claro
