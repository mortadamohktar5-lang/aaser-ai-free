#!/usr/bin/env bash
set -Eeuo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
mkdir -p .tools .agents/skills reports
LOG="reports/agent-toolkit-install.log"
exec > >(tee -a "$LOG") 2>&1
echo "== AASER AI Free: Codespaces Agent Toolkit =="
echo "Started: $(date -u +%FT%TZ)"

install_apt() {
  if ! command -v ffmpeg >/dev/null 2>&1 || ! command -v jq >/dev/null 2>&1 || ! command -v pipx >/dev/null 2>&1; then
    sudo apt-get update
    sudo apt-get install -y --no-install-recommends ffmpeg jq pipx python3-venv python3-dev build-essential curl ca-certificates
  fi
}
clone_sparse() {
  local repo="$1" dir="$2"; shift 2
  if [[ ! -d "$dir/.git" ]]; then
    git clone --depth 1 --filter=blob:none --sparse "https://github.com/$repo.git" "$dir"
  else
    git -C "$dir" fetch --depth 1 origin
  fi
  git -C "$dir" sparse-checkout set "$@"
  git -C "$dir" checkout
}
copy_skill_dirs() {
  local source_dir="$1"
  [[ -d "$source_dir" ]] || return 0
  find "$source_dir" -mindepth 2 -maxdepth 2 -name SKILL.md -print0 | while IFS= read -r -d '' skill_file; do
    local skill_dir name
    skill_dir="$(dirname "$skill_file")"
    name="$(basename "$skill_dir")"
    mkdir -p ".agents/skills/$name"
    cp -a "$skill_dir/." ".agents/skills/$name/"
    echo "Installed skill: $name"
  done
}
install_apt

# Design references are kept as source material, not executed.
if [[ ! -d .tools/awesome-design-md/.git ]]; then
  git clone --depth 1 https://github.com/VoltAgent/awesome-design-md.git .tools/awesome-design-md
fi

# Install project-scoped skills in the standard Codex discovery directory.
clone_sparse "obra/superpowers" ".tools/superpowers" "skills"
copy_skill_dirs ".tools/superpowers/skills"
clone_sparse "arjun988/blender-skills" ".tools/blender-skills" ".claude/skills"
copy_skill_dirs ".tools/blender-skills/.claude/skills"
clone_sparse "mvanhorn/last30days-skill" ".tools/last30days-skill" "skills/last30days"
mkdir -p .agents/skills/last30days
cp -a .tools/last30days-skill/skills/last30days/. .agents/skills/last30days/
clone_sparse "kajisho5/ffmpeg-skill" ".tools/ffmpeg-skill" "skills/ffmpeg-skill"
mkdir -p .agents/skills/ffmpeg-skill
cp -a .tools/ffmpeg-skill/skills/ffmpeg-skill/. .agents/skills/ffmpeg-skill/
clone_sparse "mksglu/context-mode" ".tools/context-mode" "skills"
copy_skill_dirs ".tools/context-mode/skills"

# CLI-Hub is isolated from the system Python installation.
if ! command -v cli-hub >/dev/null 2>&1; then
  pipx install cli-anything-hub || echo "WARN: CLI-Hub installation failed; see log."
fi

# Install Codex CLI in the Codespace; authentication remains in the user's control.
if ! command -v codex >/dev/null 2>&1; then
  npm install --global @openai/codex || echo "WARN: Codex CLI installation failed; see log."
fi

# Context Mode is local and free; configure its Codex hooks only when Codex exists.
if ! command -v context-mode >/dev/null 2>&1; then
  npm install --global context-mode || echo "WARN: context-mode npm installation failed; see log."
fi
if command -v codex >/dev/null 2>&1 && command -v context-mode >/dev/null 2>&1; then
  context-mode setup --agents codex || echo "WARN: context-mode Codex setup needs manual review."
fi

# Optional tools: opt in explicitly to avoid unnecessary image/runtime downloads.
if [[ "${INSTALL_PLANNOTATOR:-0}" == "1" ]]; then
  curl -fsSL https://plannotator.ai/install.sh | bash
fi
if [[ "${INSTALL_BLENDER:-0}" == "1" ]] && ! command -v blender >/dev/null 2>&1; then
  sudo apt-get install -y blender
fi
if [[ "${INSTALL_T3_CODE:-0}" == "1" ]] && ! command -v t3 >/dev/null 2>&1; then
  curl -fsSL https://t3.codes/install.sh | sh
fi

if command -v blender >/dev/null 2>&1; then
  BLENDER_STATUS="$(command -v blender)"
else
  BLENDER_STATUS="not installed (skills are installed; binary is opt-in)"
fi

{
  echo "# AASER AI Free — Agent Toolkit installation report"
  echo
  echo "- Completed: $(date -u +%FT%TZ)"
  echo "- FFmpeg: $(ffmpeg -version 2>/dev/null | head -n1 || echo unavailable)"
  echo "- Node: $(node --version 2>/dev/null || echo unavailable)"
  echo "- Python: $(python3 --version 2>/dev/null || echo unavailable)"
  echo "- CLI-Hub: $(command -v cli-hub || echo unavailable)"
  echo "- context-mode: $(command -v context-mode || echo unavailable)"
  echo "- Codex CLI: $(command -v codex || echo not installed in this container)"
  echo "- Blender: $BLENDER_STATUS"
  echo "- Project skills: $(find .agents/skills -mindepth 2 -maxdepth 2 -name SKILL.md | wc -l)"
  echo
  echo "Optional: INSTALL_BLENDER=1 bash scripts/setup-agent-toolkit.sh"
  echo "Optional: INSTALL_PLANNOTATOR=1 bash scripts/setup-agent-toolkit.sh"
  echo "Optional: INSTALL_T3_CODE=1 bash scripts/setup-agent-toolkit.sh"
} > reports/agent-toolkit-install-report.md
echo "Setup finished. See reports/agent-toolkit-install-report.md"
