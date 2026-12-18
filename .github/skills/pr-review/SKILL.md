---
name: pr-review
description: Review a pull request or branch diff for actionable bugs, regressions, and missing tests. Use when asked to review a PR or code changes. Read-only; do not modify files.
---

# PR review

Review the proposed changes, not the whole repository. Keep the review read-only.

## Review steps

1. Identify the PR or compare the current branch with its actual target branch. Do not assume the target is `main`; inspect available PR metadata or repository branches.
2. Read the complete diff, then inspect the affected code and nearby call sites to understand expected behavior.
3. Look for defects introduced by the changes: incorrect behavior, edge cases, authorization or data handling issues, compatibility breaks, and missing validation or tests.
4. Run focused existing tests or checks when useful. Do not edit files, commit changes, or run unrelated, expensive checks.
5. Report only actionable findings supported by the code. Do not report style preferences, speculative risks, or pre-existing issues as PR findings.

## Output

List findings first, ordered by severity. For each finding include:

- Severity: **Critical**, **High**, **Medium**, or **Low**
- The affected file and line
- What can go wrong and the conditions that trigger it
- A concise explanation of why the proposed change causes the problem

If there are no actionable findings, say so explicitly. Then summarize checks run and note any validation that could not be completed.
