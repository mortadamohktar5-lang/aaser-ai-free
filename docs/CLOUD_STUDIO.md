# AASER Cloud Studio

## Capabilities

The app is a static Progressive Web App. It calls GitHub's REST API directly to:

- Verify the current GitHub identity.
- List the authenticated user's Codespaces.
- Create a Codespace for an owner/repository and branch.
- Start and stop an existing Codespace.
- Open a Codespace using its GitHub-provided `web_url`.

## Authentication

Use a fine-grained personal access token restricted to the target repository. Grant:

| Permission | Access |
| --- | --- |
| Metadata | Read-only |
| Codespaces | Read and write |
| Codespaces lifecycle admin | Read and write |

The app does not persist the token. It exists in JavaScript memory until the page is reloaded or the user disconnects. The app does not send it to an AASER server, analytics provider, or any other host. Requests are sent to `https://api.github.com` over HTTPS.

## Publish with GitHub Pages

1. Open repository Settings.
2. Select Pages.
3. Set Build and deployment source to GitHub Actions.
4. Run the **Deploy AASER Cloud Studio** workflow, or push a change to one of the app files.
5. Open `https://mortadamohktar5-lang.github.io/aaser-ai-free/`.

The workflow publishes the static repository root. No build service or paid hosting is required.

## Android installation

Open the published URL in Chrome, open the browser menu, and choose **Install app** or **Add to Home screen**. HTTPS is required for service-worker and PWA installation support.

## Cost and safety

Codespaces usage is subject to the user's GitHub plan quota and billing settings. The app does not select a larger machine type; it leaves machine selection to GitHub's default. A Codespace is a remote development environment, not an unlimited free compute service.

The app intentionally does not expose a remote shell endpoint. Use the **Open environment** action to work in GitHub's authenticated VS Code web interface. Never place a GitHub token in source code, repository secrets, screenshots, or chat messages.
