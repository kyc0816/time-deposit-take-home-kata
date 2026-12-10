# CLAUDE.md

Context for Claude Code while working on this take-home. The brief is in `README.md`.
I'm doing the Kotlin version, so all the work happens in `kotlin/`.

## Hard rules

- Don't change `TimeDeposit` or the signature of `TimeDepositCalculator.updateBalance`.
- The calculator's results must not change. `TimeDepositCalculatorTest` pins the current behaviour;
  it has to stay green after every change. If it goes red, stop and tell me, don't "fix" the test.
- Java (`java/`) is the reference. If Kotlin ever disagrees with Java, tell me before changing anything.
- Exactly two endpoints: get all deposits, update all balances (optional `date`, defaults to today).
  Don't add more (swagger/health don't count).
- Assumptions go in `ASSUMPTIONS.md` only, not in code comments or the README.

## Tests

- Assert literal expected values. Never re-implement the interest formula in a test.
- Test behaviour and outcomes; avoid mocks unless there's no reasonable alternative.
- Integration tests use Testcontainers (PostgreSQL), not H2.
- No redundant tests: each one should be able to catch a real defect.

## Code

- Hexagonal-ish layout: domain (`org.ikigaidigital`) -> `application` -> `adapter.web` / `adapter.persistence`.
  The domain and application packages must not depend on Spring web or JDBC.
- Keep it simple. No interfaces with a single implementation unless they are a port.
- Don't leave dead code or unused stuff behind.
- English for code, comments, docs and commit messages.

## Workflow

- Small steps. Run `./mvnw verify` from `kotlin/` before every commit.
- Commits: short imperative subject, small and focused. No AI co-author trailers.
- Show me the plan before big changes, and explain the why.

## Commands

```bash
cd kotlin
./mvnw verify            # all tests (needs Docker for Testcontainers)
./mvnw spring-boot:run   # run the app locally
```
