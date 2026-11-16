# OVERVIEW.md

## Project: MoniTracker

### Description
Kotlin/Java Gradle project for monitoring purposes.

### Structure
- `.opencode/` - Agent configurations
  - `agents/` - Individual agent files
  - `AGENTS.md` - Agent registry and workflow
  - `OVERVIEW.md` - Project overview
- `app/` - Source code directory
- `build.gradle.kts` - Build configuration
- `settings.gradle.kts` - Gradle settings

### Agent System
Three-agent pattern:
1. **Architect** - Plans and coordinates
2. **Basic Coder** - Implements specific tasks
3. **Tester** - Builds and validates changes

### Quick Commands
| Action | Command |
|--------|---------|
| Build | `./gradlew build` |
| Test | `./gradlew test` |
| Clean | `./gradlew clean` |

### Agent Location
All agent configs are in `.opencode/` directory:
- `arch.md` - Architect agent
- `basic.md` - Basic coder agent  
- `tester.md` - Tester agent