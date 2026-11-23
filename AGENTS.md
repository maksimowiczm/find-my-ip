# Find My IP AGENTS.md

## Working style
- Assume the project setup and toolchain work. Do not verify them.
- Do the requested work first. Don't build, compile, or run commands to "check the environment".
- Keep exploration minimal. Read only the files you need for the task.

## Toolchain
- Use the `kotlin` toolchain instead of Gradle. Do not run `gradle` or `./gradlew` commands.

## Modules
- `core`: Generic, app-agnostic utilities. Code here must be shareable across different applications
  and must not depend on Find My IP specifics.
- `app`: Find My IP business logic and UI, split internally into:
    - `src/core`: Domain models, use cases, and infrastructure specific to Find My IP.
    - `src/app`: Find My IP code that doesn't belong in `src/core`, such as UI and navigation.
- Entry points: platform-specific modules named `*App`

## Testing
- Write tests only when they add real value. Don't test trivial code.
- The developer must be able to review every test case. Avoid exhaustive, AI-generated suites that nobody will read.
- Before writing any test, ask the developer first and explain what you want to cover and why.
