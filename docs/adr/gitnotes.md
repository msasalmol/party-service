## About the message format

**example** feat: … follows the Conventional Commits format, <type>: <what changed>:

- **feat** : adds a new feature or capability
- **fix**: fixes a bug
- **docs**: changes documentation only
- **chore**: covers setup and tooling, e.g. chore: bootstrap party-service
- **refactor**: changes code without changing behaviour


git log -S "party_user_pass" --oneline
No output means you're safe.
If it shows a commit and the repo is public, change the password in PostgreSQL (ALTER ROLE party_user PASSWORD '...') and update your IntelliJ environment variable. Changing the password matters more than rewriting Git history.