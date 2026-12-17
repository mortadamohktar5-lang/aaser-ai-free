# AASER AI Free

AASER AI Free is a free-first AI development workspace with a mobile-friendly GitHub Codespaces control panel.

## AASER Cloud Studio

AASER Cloud Studio is a Progressive Web App (PWA) for managing GitHub Codespaces directly from a phone or browser.

- Create a Codespace for a repository and branch.
- List the signed-in user's Codespaces.
- Start, stop, refresh, and open Codespaces in the browser-based VS Code environment.
- Install the panel on Android as a PWA.
- No application server: the browser talks directly to the GitHub REST API over HTTPS.
- GitHub access tokens are held in page memory only; they are not written to localStorage, sessionStorage, cookies, or logs.

### Open the app

After the GitHub Pages deployment is enabled, open:

`https://mortadamohktar5-lang.github.io/aaser-ai-free/`

### GitHub token permissions

Create a fine-grained personal access token for this repository with:

- **Metadata:** Read-only
- **Codespaces:** Read and write
- **Codespaces lifecycle admin:** Read and write

The token is kept only in the current page's memory and is cleared on reload or disconnect. Do not paste it into chats, issues, or source files.

### Important limitations

- GitHub requires an authenticated token and may enforce plan quotas, policy restrictions, and billing limits.
- Creating a Codespace provisions a remote development environment and may consume included monthly quota.
- Opening a Codespace launches GitHub's browser-based VS Code experience. Terminal commands and code editing happen there; the panel does not secretly execute arbitrary shell commands.
- GitHub Pages must be enabled with **Settings → Pages → Build and deployment → GitHub Actions** for the deployment workflow to publish the app.

## Agent Toolkit

The Codespaces development container provisions FFmpeg, project-scoped Codex skills, CLI-Anything Hub, context-mode, and design references.

- Agent Toolkit setup and usage: docs/AGENT_TOOLKIT.md
- Cloud Studio setup and security: docs/CLOUD_STUDIO.md
- Installation report: reports/agent-toolkit-install-report.md (generated after Codespaces setup)
- Setup script: scripts/setup-agent-toolkit.sh
