# AGENTS.md

## Commit guidelines

Follow these commit standards for every change:

- Use Conventional Commits.
- Format: `<type>(optional-scope): <short summary>`
- Keep the subject line under 72 characters.
- Use lowercase commit types.
- Write commit messages in imperative mood.
- Do not end the subject with a period.
- Include a body when the change needs explanation.
- Reference related issue numbers when available.
- Make commits small, focused, and logically grouped.

Allowed commit types:

- `feat`: new feature
- `fix`: bug fix
- `docs`: documentation-only change
- `style`: formatting, whitespace, lint-only change
- `refactor`: code change that does not add a feature or fix a bug
- `perf`: performance improvement
- `test`: adding or updating tests
- `build`: build system or dependency changes
- `ci`: CI/CD changes
- `chore`: maintenance tasks
- `revert`: revert a previous commit

Examples:

```txt
feat(auth): add email verification flow
fix(api): handle expired access tokens
test(payments): add checkout failure cases
refactor(ui): extract reusable modal component
docs(readme): update setup instructions