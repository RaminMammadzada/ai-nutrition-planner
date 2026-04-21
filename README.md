# AI Nutrition Planner

Deterministic nutrition engine with an agentic interface.

## GitHub Pages (auto-published from `main`)

This repository now includes a GitHub Actions Pages deployment workflow:

- Workflow: `.github/workflows/deploy-pages.yml`
- Trigger: every push to `main`
- Published artifact: `src/main/resources/ui/confirmation-sheet.html` as site `index.html`

After merging to `main`, your live page will be available at:

- `https://<YOUR_GITHUB_USERNAME>.github.io/ai-nutrition-planner/`

> If your repository name is different, replace `ai-nutrition-planner` with your repo name.

## Implemented in this revision

- LangChain4j-backed parser/matcher integration with strict JSON schema validation and deterministic fallback.
- PostgreSQL migration layer and repository implementations for meals, tool calls, and safety events.
- USDA + Open Food Facts API clients.
- OpenTelemetry traces for `agent_path`, `tool_latency`, and `safety_flags`.
- Meal planning loop with deterministic validator and max iteration fail-safe.
- UI confirmation sheet with evidence drawer demo.

## Environment variables

- `ZAI_API_KEY`, `ZAI_BASE_URL`, `ZAI_MODEL`
- `USDA_API_KEY`
- `PG_URL`, `PG_USER`, `PG_PASSWORD`

## Run

```bash
mvn test
```

To serve confirmation UI demo locally (from code): start `SimpleUiServer.start(8080)`.
