# Java Adventure Game

A flexible, extensible text-based adventure game engine built with Java, featuring a Swing GUI, persistent game states, and a modular architecture for creating custom worlds.

## 🎮 Overview

This project represents a journey into classic game design patterns and modern Java development practices. What started as an exploration of text-based adventure games evolved into a robust framework that balances nostalgic gameplay with clean, maintainable code architecture.

The engine allows players to explore interactive worlds, collect items, solve puzzles, and make meaningful choices—all while maintaining their progress through JSON-based persistence.

## ✨ Features

- **Rich GUI Interface**: Built with JSwing for an intuitive, responsive user experience
- **Persistent Game State**: Save and resume your adventures using JSON serialization
- **MVC Architecture**: Clean separation of concerns for maintainable, testable code
- **Custom World Creation**: Extensible design allows developers to create unique adventures
- **Interactive Gameplay**: Navigate rooms, manage inventory, interact with objects, and make impactful decisions
- **Flexible Game Logic**: Modular components that can be extended and customized

## 🏗️ Architecture

The project follows the Model-View-Controller (MVC) pattern:

- **Model**: Game state, world data, player information, and business logic
- **View**: JSwing-based UI components for rendering game information
- **Controller**: Handles user input and coordinates between model and view

Game worlds and states are serialized to JSON, enabling:
- Save/load functionality
- Easy world definition and modification
- Portable game state management
- Custom adventure creation without code changes

## 🚀 Getting Started

### Prerequisites

- Java JDK 8 or higher
- A Java IDE (Eclipse, IntelliJ IDEA, or NetBeans recommended)

### Running the Game

1. Clone the repository
```bash
git clone https://github.com/tom-howes/Java-Adventure-Game.git
cd Java-Adventure-Game
```

2. Compile and run
```bash
javac -d bin src/**/*.java
java -cp bin Main
```

### Creating Custom Worlds

The game supports custom world creation through JSON configuration files. Define rooms, items, connections, and narrative elements to build your own adventures.

## 🎯 The Journey

This project emerged from a desire to understand how classic adventure games work under the hood. The development process involved:

- **Learning MVC Patterns**: Implementing a clean architecture that separates concerns
- **GUI Development**: Crafting an interface that makes text adventures accessible
- **State Management**: Building robust save/load systems with JSON persistence
- **Extensibility**: Designing for customization and community-created content
- **Object-Oriented Design**: Applying inheritance, polymorphism, and encapsulation throughout

The result is not just a game, but a framework that demonstrates solid software engineering principles while paying homage to the text adventure genre.

## 🛠️ Technologies Used

- **Java**: Core programming language
- **JSwing**: GUI framework
- **JSON**: Game state serialization and world definitions
- **MVC Pattern**: Architectural pattern for code organization

## 🤝 Contributing

Contributions are welcome! Whether you want to:
- Add new features to the engine
- Create custom worlds
- Improve the UI/UX
- Fix bugs or optimize code

Feel free to fork the repository and submit pull requests.

## 📝 License

This project is open source and available for educational and personal use.

## 🙏 Acknowledgments

Inspired by classic text adventure games like Zork and Colossal Cave Adventure, this project celebrates the genre while bringing it into modern Java development practices.

---

*Built with curiosity and a love for adventure games* 🗺️