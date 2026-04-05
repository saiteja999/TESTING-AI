# Locator pipeline (POC)

Java + Selenium proof of concept: extract interactive elements from the **live** page, send a small JSON batch to **LM Studio** (OpenAI-compatible local server), print suggested locators, and optionally probe the first XPath.

## Implemented

1. **Maven project** ([`pom.xml`](pom.xml)) — Java 17, Selenium, Jackson, Jsoup (optional later), JUnit 5.
2. **In-browser extraction** — [`extract-page-elements.js`](src/main/resources/extract-page-elements.js), [`PageElementExtractor`](src/main/java/dev/testingai/extract/PageElementExtractor.java), [`ExtractedElement`](src/main/java/dev/testingai/model/ExtractedElement.java).
3. **LM Studio client** — [`LlmConfig`](src/main/java/dev/testingai/llm/LlmConfig.java), [`ChatCompletionsClient`](src/main/java/dev/testingai/llm/ChatCompletionsClient.java), [`LocatorGenerator`](src/main/java/dev/testingai/llm/LocatorGenerator.java), system prompt [`locator-system.txt`](src/main/resources/prompts/locator-system.txt).
4. **POC runner** — [`PocMain`](src/main/java/dev/testingai/PocMain.java): Chrome → URL → extract → **close browser** → LM Studio → **writes a timestamped folder** under `output/runs/` (see below) → prints JSON to stdout. Optional second session: `-Dpoc.probe=true` to try the first XPath on the same URL.
5. **LLM smoke** — [`LlmSmokeMain`](src/main/java/dev/testingai/llm/LlmSmokeMain.java): no Selenium; checks JVM → LM Studio HTTP only.
6. **Tests** — extract JSON DTO tests, script guardrails, [`AssistantJsonExtractorTest`](src/test/java/dev/testingai/llm/AssistantJsonExtractorTest.java), [`LlmConfigTest`](src/test/java/dev/testingai/llm/LlmConfigTest.java).

### Run tests

```bash
mvn test
```

### Run the POC (LM Studio + Chrome)

1. Start **LM Studio**, load a model, turn on **Local Server** (UI shows `http://127.0.0.1:1234`; the client appends `/v1` and calls `.../v1/chat/completions`).
2. Ensure Chrome / ChromeDriver are available (Selenium 4 resolves the driver in many setups).
3. Run (recommended — avoids `exec:java` + Selenium thread quirks):

```bash
mvn -q -DskipTests compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -DincludeScope=compile
java -cp "target/classes:$(cat target/cp.txt)" dev.testingai.PocMain https://example.com 5
```

Optional: `mvn -q exec:java -Dexec.args="https://example.com 5"` (pom sets `cleanupDaemonThreads` to reduce hangs).

LLM-only check: same `java -cp …` line but `dev.testingai.llm.LlmSmokeMain` (no URL args).

Optional environment variables:

| Variable | Default | Purpose |
|----------|---------|---------|
| `LLM_BASE_URL` | `http://127.0.0.1:1234` | Origin or full `/v1` base; `/v1` is added automatically when missing |
| `LLM_MODEL` | `qwen/qwen3-4b` | Model id as shown in LM Studio |
| `LLM_API_KEY` | *(empty)* | Set if your server requires `Bearer` |
| `LLM_MAX_TOKENS` | `8192` | Completion token budget (raise if JSON is truncated mid-array) |
| `LOCATOR_OUTPUT_ROOT` | `output/runs` | Parent directory for each run folder |

Each successful run creates **`output/runs/<yyyy-MM-dd_HH-mm-ss_SSS>/`** containing:

- **`meta.json`** — ISO time, page URL, batch size, LLM model/base URL  
- **`extracted.json`** — elements sent to the LLM  
- **`locators.json`** — generated locator suggestions  

The `output/` tree is listed in [`.gitignore`](.gitignore).

Programmatic extract only:

```java
var extractor = new PageElementExtractor();
List<ExtractedElement> elements = extractor.extract(driver);
```

## Why the extractor is JavaScript

Selenium Java does not expose the full live DOM efficiently. One `JavascriptExecutor` script using browser APIs (`querySelectorAll` on targeted selectors, `labels`, `fieldset`/`legend`, etc.) returns JSON in a single round-trip. See earlier sections in this file for the file-vs-inline tradeoff.

## Optional next steps

- Light Java post-processing (strip noisy ids) if needed  
- Stronger prompts or one-element-per-call for small models  
- In-page validation of XPath before actions  

---

*Cursor plan file may track additional backlog.*
