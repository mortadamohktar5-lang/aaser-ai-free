# AASER AI Free — Agent Toolkit for Codespaces

This repository provisions a free-first, project-scoped toolkit for the AASER AI Free Codespace.

## Included by default

- FFmpeg and the ffmpeg-skill editing workflow.
- Blender Skills: specialist workflow skills are copied into the Codex skill directory; the Blender desktop binary is optional because it is large.
- Superpowers: planning, TDD, debugging, review and implementation workflow skills.
- last30days: research skill. Some social sources require the user's own credentials/API keys; public sources may work without them.
- context-mode: local context tooling and Codex setup when Codex CLI is present.
- CLI-Anything Hub: isolated install via pipx.
- awesome-design-md: design-system reference library under .tools/awesome-design-md.

## First launch

1. Open this repository in GitHub Codespaces.
2. Choose Rebuild Container if the Codespace already exists; otherwise create a new Codespace.
3. Wait for the post-create setup to finish.
4. Check reports/agent-toolkit-install-report.md and reports/agent-toolkit-install.log.
5. Open a new Codex session in the repository so it discovers project skills under .agents/skills.

## Optional heavier tools

Run only when needed:

```bash
INSTALL_BLENDER=1 bash scripts/setup-agent-toolkit.sh
INSTALL_PLANNOTATOR=1 bash scripts/setup-agent-toolkit.sh
INSTALL_T3_CODE=1 bash scripts/setup-agent-toolkit.sh
```

Blender's binary and Plannotator/T3 Code are optional because they add dependencies or need a running authenticated agent. Orca is a desktop application and is not installed inside a headless Codespaces container; install it on a supported desktop and connect it to a persistent remote machine if desired.

## Notes

- This setup does not install paid APIs, create API keys, or store credentials in Git.
- The setup script is repeatable and keeps cloned upstream sources under .tools/.
- Codex plugin marketplace installations may require an interactive trust/approval step. Project skills are installed separately so their instructions remain available in Codex.
- The installer does not claim that a service is running. Check the generated report and run ffmpeg -version, cli-hub --help, and context-mode doctor --agents codex after setup.
