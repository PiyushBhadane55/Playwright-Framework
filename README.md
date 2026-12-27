# Playwright Java Test Automation Framework

A Java 21, Playwright, TestNG, and Maven automation framework with a centralized, thread-safe runtime configuration architecture and decoupled Page Object Model.

## Configuration Architecture

```text
src/test/
├── java/
│   ├── config/
│   │   ├── ConfigManager.java       # Thread-safe, immutable runtime config resolver
│   │   ├── Environment.java         # Validated enum: internal, beta, uat
│   │   └── SupportedBrowser.java    # Validated enum: chromium (chrome), firefox, webkit (safari)
│   ├── fixtures/
│   │   ├── BrowserFactory.java      # ThreadLocal Playwright & Browser lifecycle for parallel runs
│   │   └── PageManager.java         # Lazy, test-scoped Page Object factory
│   ├── data/                        # Immutable test data records (no secrets in VCS)
│   ├── pages/                       # Decoupled Page Objects (private final locators + actions)
│   └── tests/                       # BaseTest + UI/API/unit tests
└── resources/
    ├── config/
    │   ├── default.properties       # Tier 5: global baseline defaults
    │   ├── internal.properties      # Tier 4: Internal environment overrides
    │   ├── beta.properties          # Tier 4: Beta environment overrides
    │   └── uat.properties           # Tier 4: UAT environment overrides
    └── suites/
        ├── smoke.xml
        ├── sanity.xml
        └── regression.xml
```

### Key Design Principles
- **No accidental override:** Root `pom.xml` intentionally does **not** define defaults for `env`, `browser`, or `headless`. Maven profiles write to `profile.*` properties (Tier 3) so they never mask CLI flags (Tier 1) or OS/CI environment variables (Tier 2). Unresolved Maven placeholders (`${browser}`, etc.) are ignored automatically by `ConfigManager`.
- **Fail-fast validation:** Invalid `env`, `browser`, `headless` (strict `true`/`false`), URLs, or numeric timeouts fail immediately with actionable errors. Missing mandatory values fail on startup; missing credentials fail immediately on access.
- **Parallel safety:** `ConfigManager` is immutable and thread-safe. `BrowserFactory` isolates `Playwright` and `Browser` per worker thread via `ThreadLocal`, and `BaseTest` isolates `BrowserContext`, `Page`, and `PageManager` per test method.
- **No secrets in VCS:** Credentials (`user.email`, `user.password`) are never stored in property files. Supply them via `-Duser.email` / `-Duser.password` or `USER_EMAIL` / `USER_PASSWORD` environment variables. See `.env.example` for supported variables.

## Configuration Resolution Priority

Highest priority wins:

1. **Maven command-line properties (`-D`)** — e.g. `-Denv=beta -Dbrowser=firefox -Dheadless=false`
2. **OS / CI environment variables** — e.g. `ENV`, `BROWSER`, `HEADLESS`, `BASE_URL`, `API_BASE_URL`, `USER_EMAIL`, `USER_PASSWORD`
3. **Maven profile properties (`profile.*`)** — e.g. `-Pbeta`, `-Pheaded`
4. **Environment-specific property file** — `src/test/resources/config/<env>.properties`
5. **Default configuration file** — `src/test/resources/config/default.properties`

### Supported Keys

| Property Key | CLI (`-D`) | OS / CI Env Var | Default |
|---|---|---|---|
| Environment | `-Denv` | `ENV` / `TEST_ENV` | `internal` |
| Browser | `-Dbrowser` | `BROWSER` | `chrome` |
| Headless | `-Dheadless` | `HEADLESS` | `true` |
| Base URL | `-DbaseUrl` | `BASE_URL` | *(from env file)* |
| Admin Events URL | `-DadminEventsUrl` | `ADMIN_EVENTS_URL` | *(from env file)* |
| API Base URL | `-DapiBaseUrl` | `API_BASE_URL` | *(from env file)* |
| Default Timeout (ms) | `-Dtimeout.defaultMs` | `TIMEOUT_DEFAULT_MS` | `8000` |
| Assertion Timeout (ms) | `-Dtimeout.assertionMs` | `TIMEOUT_ASSERTION_MS` | `7000` |
| Slow Motion (ms) | `-DslowMoMs` | `SLOW_MO_MS` | `0` |
| Viewport Width | `-Dviewport.width` | `VIEWPORT_WIDTH` | `1280` |
| Viewport Height | `-Dviewport.height` | `VIEWPORT_HEIGHT` | `720` |
| User Email | `-Duser.email` | `USER_EMAIL` | *(required at runtime)* |
| User Password | `-Duser.password` | `USER_PASSWORD` | *(required at runtime)* |

> **Note:** In this demo repository, `internal.properties`, `beta.properties`, and `uat.properties` currently point to the shared EventHub demo endpoints (`https://eventhub.rahulshettyacademy.com` / `https://api.eventhub.rahulshettyacademy.com`) with distinct environment timeout settings. Replace the URLs with dedicated hosts when available.

## Maven Profiles

Profiles are orthogonal and can be combined freely:

| Category | Profile | Effect |
|---|---|---|
| Environment | `internal` | Sets `profile.env=internal` |
| Environment | `beta` | Sets `profile.env=beta` |
| Environment | `uat` | Sets `profile.env=uat` |
| Suite / Group | `smoke` | Runs TestNG group `smoke` |
| Suite / Group | `sanity` | Runs TestNG group `sanity` |
| Suite / Group | `regression` | Runs TestNG group `regression` |
| Execution Mode | `headless` | Sets `profile.headless=true` |
| Execution Mode | `headed` | Sets `profile.headless=false` |
| Execution Mode | `parallel` | Sets `parallel.mode=methods`, `thread.count=2` |

## Common Maven Commands

```bash
# Default execution (internal env, chrome, headless from default.properties)
mvn clean test

# Combined environment + suite profiles
mvn clean test -Pbeta,smoke -Duser.email=<email> -Duser.password=<password>
mvn clean test -Puat,regression -Duser.email=<email> -Duser.password=<password>

# Combine environment, suite, execution mode, and parallel runs
mvn clean test -Pbeta,sanity,headed,parallel -Duser.email=<email> -Duser.password=<password>

# CLI overrides (always highest priority)
mvn clean test -Denv=beta -Dbrowser=firefox -Duser.email=<email> -Duser.password=<password>
mvn clean test -Dheadless=false -Dtest=FrameworkBasicsTests

# Single test class or method
mvn clean test -Dtest=ConfigManagerTest
mvn clean test -Dtest=FrameworkBasicsTests#DemoTest -Duser.email=<email> -Duser.password=<password>

# TestNG XML suite file
mvn clean test -DsuiteXmlFile=src/test/resources/suites/smoke.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/regression.xml -Puat,parallel

# Parallel tuning via CLI
mvn clean test -Pregression -Dparallel.mode=classes -Dthread.count=4
```

> Surefire writes standard JUnit/TestNG XML and HTML reports to `target/surefire-reports/` on every run.

### Allure Reports

Allure TestNG writes raw results to `target/allure-results/`. Generate and open the HTML report from the project root (requires the Allure CLI on `PATH`):

```bash
mvn clean test
allure generate target/allure-results --clean --output target/allure-reports
allure open target/allure-reports
```

The generated static report is stored in `target/allure-reports/`.

## Adding a New Environment

1. Add the enum constant in [Environment.java](src/test/java/config/Environment.java) (e.g., `STAGING("staging")`).
2. Create `src/test/resources/config/staging.properties` with `env`, `baseUrl`, `adminEventsUrl`, `apiBaseUrl`, and any timeout overrides. **Do not add credentials.**
3. Add a matching Maven profile in [pom.xml](pom.xml):
   ```xml
   <profile>
       <id>staging</id>
       <properties>
           <profile.env>staging</profile.env>
       </properties>
   </profile>
   ```
4. Run with `mvn clean test -Pstaging,smoke` or `mvn clean test -Denv=staging`.

## CI/CD Integration (GitHub Actions)

This repository includes a complete GitHub Actions pipeline in [.github/workflows/ci.yml](.github/workflows/ci.yml) and weekly dependency updates in [.github/dependabot.yml](.github/dependabot.yml).

### One-Time GitHub Setup
Add the following **Repository Secrets** under **GitHub → Settings → Secrets and variables → Actions → New repository secret**:

| Secret Name | Purpose |
|---|---|
| `USER_EMAIL` | Test account email used by UI/API tests |
| `USER_PASSWORD` | Test account password used by UI/API tests |

*(The `e2e-tests` job validates these secrets upfront and prints a clear error if either is missing.)*

### Pipeline Stages & Triggers

| Trigger | Environment | Suite | Browser | Parallel |
|---|---|---|---|---|
| `push` / `pull_request` to `main` (ignores `*.md`) | `internal` | `smoke` | `chromium` | Yes (`2` threads) |
| Nightly `schedule` (`02:00 UTC`) | `internal` | `regression` | `chromium` | Yes (`2` threads) |
| Manual `workflow_dispatch` | Choice (`internal`/`beta`/`uat`) | Choice (`smoke`/`sanity`/`regression`) | Choice (`chromium`/`firefox`/`webkit`) | Configurable |

1. **`unit-and-build`** — Fast gate on JDK 21 (Temurin) with Maven caching. Compiles and runs `ConfigManagerTest` and `DataProviderDemoTest` (no browser or secrets required), posts a summary table to the Job Summary, and uploads `unit-surefire-reports`.
2. **`e2e-tests`** — Runs after `unit-and-build` passes. Caches Playwright browsers (`~/.cache/ms-playwright`), installs OS dependencies for the selected browser, runs the selected Maven profiles (`-DexcludedGroups=unit` so unit tests are not duplicated), generates an **Allure 3 HTML report** via Node.js 22 (`npx allure generate target/allure-results -o target/allure-report`), writes a pass/fail table to the Job Summary, and uploads Surefire, Allure results, Allure HTML report, and failure debug artifacts.

### Local Allure 3 Report
```powershell
npx allure generate target/allure-results -o target/allure-report
npx allure open target/allure-report
```
