# Eclipse Game Suite (EGS)

Eclipse Game Suite (EGS) is a revolutionary open-source, pure-Java, fully modular game development system that transforms Eclipse IDE into the most powerful game engine suite in history.

## Features

- **Pure Java Implementation**: Built entirely in Java for maximum portability and performance
- **Modular Architecture**: OSGi-based modular design allowing flexible component management
- **Eclipse RCP Integration**: Leverages the Eclipse Rich Client Platform for a powerful development environment
- **Cross-Platform**: Runs on Windows, macOS, and Linux

## Project Structure

The project is organized into the following modules:

### Core Modules
- `core/api` - Core API interfaces defining contracts between all EGS components
- `core/impl` - Core implementation providing game engine services

### Business Logic
- `ecs/model` - Entity Component System model for game entity management

### Assets System
- `assets` - Asset management system for loading and managing game resources

### UI Foundation
- `ui/app` - Eclipse RCP application shell for EGS
- `ui/theme` - UI theming system

### Editor Modules
- `ui/views/scene` - Scene editor view
- `ui/views/properties` - Properties view for editing game object properties
- `ui/views/hierarchy` - Hierarchy view showing the game object tree
- `ui/views/assets` - Asset browser view

### Runtime Bridge
- `runtime/bridge` - Bridge between Eclipse runtime and game engine
- `runtime/libgdx` - LibGDX runtime integration

### Testing
- `ui/tests` - UI tests for the application

## Build Requirements

- Java 21 or higher
- Maven 3.9 or higher
- Eclipse Platform 2024-12 or compatible

## Building the Project

To build the entire project, run:

```bash
mvn clean install -DskipTests
```

To run with tests:

```bash
mvn clean install
```

To skip certain checks:

```bash
mvn clean install -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true -Djacoco.skip=true
```

## Configuration

The build is configured to use the following Eclipse repositories:
- Eclipse 2024-12 Release Repository
- Eclipse 4.34 Updates Repository

A Maven settings file is provided at `settings.xml` which configures:
- Eclipse repository URL
- Mirror configuration for Maven Central
- Nexus server credentials (via environment variables)

## Dependencies

Key third-party libraries include:
- **LibGDX** - Game development framework
- **LWJGL** - Lightweight Java Game Library
- **Ashley** - Entity Component System library
- **jMonkeyEngine** - 3D game engine
- **JUnit 5** - Testing framework
- **SWTBot** - UI testing framework

## Development

### IDE Setup

This project is designed to work with Eclipse IDE. Import the project into Eclipse:
1. File > Import > Maven > Existing Maven Projects
2. Select the EGS root directory
3. Import all modules

### Running the Application

To run the Eclipse RCP application:
```bash
mvn clean verify -DskipTests -Prun
```

## License

Eclipse Game Suite is licensed under the Eclipse Public License 2.0 and Apache License 2.0.

## Contributing

Contributions are welcome! Please read the contributing guidelines before submitting pull requests.

## Links

- Project Website: https://egs.dev
- Issue Tracker: https://github.com/egs-dev/egs/issues
- Source Code: https://github.com/egs-dev/egs
