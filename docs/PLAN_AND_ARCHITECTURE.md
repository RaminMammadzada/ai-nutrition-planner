# AI Nutrition Planner - Deterministic + Agentic Architecture

## Completed in this iteration

1. **LangChain4j parser/matcher with strict JSON schemas**
   - `IntakeParserAgent` and `FoodMatcherAgent` now call an OpenAI-compatible model provider (z.ai compatible), then enforce JSON schema validation with deterministic fallback.
2. **PostgreSQL + migration layer**
   - Added Flyway migration for `foods`, `meals`, `tool_calls`, and `safety_events`.
   - Added PostgreSQL repositories for meal logs, tool calls, and safety events.
3. **USDA + Open Food Facts adapters**
   - Added HTTP clients and integrated them into `FoodSearchService` remote fallback search.
4. **OpenTelemetry traces**
   - Added tracing around `agent_path`, `tool_latency`, and `safety_flags`.
5. **UI confirmation sheet + evidence drawer**
   - Added static confirmation/evidence UI and a lightweight Java HTTP server to serve it.
6. **Meal planning loop with deterministic validator**
   - Added planner loop with max-iteration fail-safe and deterministic plan validation.

## Design constraints in code

- Nutrition values are computed only by deterministic code.
- Allergen and policy checks are deterministic and blocking.
- Agent layer does not write directly to persistence.
- Persisted outputs include confidence and assumptions/source provenance.
