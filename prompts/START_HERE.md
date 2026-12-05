# How to use this kit with Codex or Antigravity

1. Extract/copy this kit into the root of the existing SmartServe repository. Do not replace existing project files.
2. Keep `AGENTS.md` at the repository root. Current Codex and Antigravity documentation both recognize it as a project instruction file.
3. Keep the `docs/` and `prompts/` folders at the root.
4. Open the repository root (the folder containing `pom.xml`) in your coding agent.
5. Start with the prompt below. Ask the agent to inspect and report; do not ask it to generate all entities or the whole application at once.

## First prompt — repository audit only

Read `AGENTS.md` and all relevant files in `docs/`. Inspect the existing SmartServe repository, especially `pom.xml`, Java package structure, application configuration, `.gitignore`, and Git status.

Do not edit any files yet. Do not connect to, modify, migrate, or drop the database.

Report:
- detected Java and Spring Boot versions
- actual root package
- dependencies already present and missing relative to the project brief
- current datasource configuration (mask credentials)
- whether the app currently builds
- existing source files and package structure
- conflicts between the repository and the project documentation
- recommended next small task for Phase 2.2

Do not guess. Clearly distinguish verified facts from assumptions.

## Phase prompt template

For each later task, use a narrow prompt:

Implement only **[phase/task name]** for SmartServe.

Before editing:
1. Inspect existing code and follow `AGENTS.md`.
2. Summarize the intended design and list files to create/modify.
3. Identify unresolved business decisions relevant to this task.
4. Wait for my approval before substantial or destructive changes.

After approval:
- implement only the requested scope
- add/update focused tests
- run the Maven wrapper build/tests
- report exact commands and results
- explain the code and design choices in beginner-friendly terms
- provide Postman steps if an API is involved
- do not claim tests passed unless they actually ran and passed

Do not implement future phases or unrelated cleanup.
