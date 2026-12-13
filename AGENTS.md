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
- `app`: Find My IP app, split internally into:
    - `src/core`: Core business logic of the app.
    - `src/capabilities`: Code shared between features (e.g. common UI components, shared helpers). Put code here when two or more features need it.
    - `src/features`: Separate features of the app. Each feature orchestrates the core business logic for one area. Features MUST NOT depend on each other. If a feature needs something from another feature, move it to `src/capabilities` or `src/core`.
    - `src/app`: Entry point for the multiplatform app: wiring of features, navigation, and app-level setup.
- Entry points: platform-specific modules named `*App`

## Testing
- Write tests only when they add real value. Don't test trivial code.
- The developer must be able to review every test case. Avoid exhaustive, AI-generated suites that nobody will read.
- Before writing any test, ask the developer first and explain what you want to cover and why.
