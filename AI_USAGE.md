# AI usage

## Agent setup

A single agent: **Claude Code** (CLI) running in the repository. No sub-agents.

- Rules for the agent are in [`CLAUDE.md`](CLAUDE.md): don't touch `TimeDeposit` or the
  `updateBalance` signature, keep the characterization tests green, literal values in tests,
  exactly two endpoints, small commits with `./mvnw verify` before each one.
- I worked step by step and reviewed each step before moving on:
  1. analyse the existing calculator and list its edge cases;
  2. compare the Kotlin and Java calculators on the same inputs, then write characterization tests;
  3. design (layers, interest rules, schema, API) and list the unclear points in the brief;
  4. implement in small commits;
  5. docs.
- Checks I asked the agent to run, so I wasn't relying on its word:
  - a throwaway harness that ran the Java and Kotlin calculators on ~23k inputs and diffed the
    output (again after the refactoring);
  - breaking the calculator on purpose (boundaries, rounding mode, date condition) to confirm the
    tests fail;
  - starting the app and calling both endpoints.

## What the agent did vs. what I decided

The agent wrote most of the code, tests and first drafts of the docs. I read all of it and made
these calls myself:

- **Test first, with values from Java.** I asked for the cross-check against the Java reference
  before writing any test, and for inputs that actually tell half-up from half-even
  (an interest of exactly 0.125).
- **Keep the calculator's behaviour, including the odd parts.** Non-idempotent updates and the date
  being set when interest rounds to 0.00 stay as they are; see `ASSUMPTIONS.md`.
- **Simpler design than the first proposal.** The agent suggested use-case interfaces, a rule class
  hierarchy, mocked service tests and ArchUnit. I dropped those: one-implementation interfaces and
  mock tests add code without catching more bugs here. Kept the repository port and the
  `InterestRule` map because they are what makes persistence swappable and plans extensible.
- **JdbcClient instead of JPA**, PostgreSQL + Testcontainers instead of H2, and row locking on the
  update.
- **Decimal handling**: store 2 decimals and round once when saving.
- Commit boundaries and messages.

## Model(s)

- Claude Opus 5.5 (`claude-opus-5-5`) in Claude Code, for everything.

## Cost

- Used through a Claude subscription, so no separate API bill for this exercise.
- I didn't track token counts. The work was done over two sessions in one day.
