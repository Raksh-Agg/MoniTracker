# AGENTS.md

## Available Agents

### Tester (`tester.md`)
- Builds and tests the project
- Reports pass/fail concisely
- Commands: `./gradlew build`, `./gradlew test`

### Architect (`arch.md`)
- Coordinates and calls other agents
- Defines task decomposition
- Handles agent handoffs

### Basic Coder (`basic.md`)
- Executes hyper-specific code tasks
- Makes minimal, precise changes
- Follows existing code patterns

## Agent Workflow
1. Architect breaks down features
2. Assigns subtasks to Basic Coder
3. Verifies via Tester
4. Iterates until satisfied