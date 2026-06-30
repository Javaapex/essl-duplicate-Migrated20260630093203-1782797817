# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: auth.setup.ts >> create authenticated session
- Location: auth.setup.ts:7:6

# Error details

```
Error: Auth setup failed: still on the login page after submitting credentials.
Backend /api/ activity observed during this run:
  REQUEST-FAILED POST http://localhost:9090/api/v1/user/add :: net::ERR_ABORTED
Interpretation:
  - REQUEST-FAILED ...ERR_CONNECTION_REFUSED  -> backend not running on that port.
  - REQUEST-FAILED ...(CORS / blocked)        -> backend up but CORS rejects this origin.
  - RESPONSE 401/409 / no 2xx on /user/get    -> user not registered or wrong credentials.
```

# Page snapshot

```yaml
- generic [ref=e3]:
  - generic [ref=e5]:
    - heading "Sign in to your account" [level=2] [ref=e6]
    - textbox "Enter email" [ref=e8]: playwright_test_user@example.com
    - textbox "Enter password" [ref=e10]: PlaywrightTest123!
    - button "Login" [active] [ref=e11] [cursor=pointer]
  - paragraph [ref=e13]:
    - text: Don't have an account?
    - link "Click here to register" [ref=e14] [cursor=pointer]:
      - /url: /register
```

# Test source

```ts
  1  | import { test as setup, expect } from '@playwright/test';
  2  | import path from 'path';
  3  | 
  4  | const baseUrl = process.env.BASE_URL || 'http://localhost:56442';
  5  | export const authFile = path.join(__dirname, 'auth.json');
  6  | 
  7  | setup('create authenticated session', async ({ page }) => {
  8  | 
  9  |   // Capture backend API activity so failures report the REAL cause
  10 |   // (connection refused = backend down, CORS = blocked, 401/409 = rejected).
  11 |   const apiEvents: string[] = [];
  12 |   page.on('requestfailed', (req) => {
  13 |     if (/\/api\//.test(req.url())) {
  14 |       apiEvents.push(`REQUEST-FAILED ${req.method()} ${req.url()} :: ${req.failure()?.errorText}`);
  15 |     }
  16 |   });
  17 |   page.on('response', (res) => {
  18 |     if (/\/api\//.test(res.url())) {
  19 |       apiEvents.push(`RESPONSE ${res.status()} ${res.request().method()} ${res.url()}`);
  20 |     }
  21 |   });
  22 | 
  23 |   // Register the test user (safe to fail if already registered)
  24 |   try {
  25 |     await page.goto(`${baseUrl}/register`);
  26 |     await page.waitForLoadState('networkidle');
  27 |   await page.locator('[placeholder="Firstname"]').fill('TestUser');
  28 |   await page.locator('[placeholder="Lastname"]').fill('Playwright');
  29 |   await page.locator('[placeholder="Email"]').fill('playwright_test_user@example.com');
  30 |   await page.locator('[placeholder="Password"]').fill('PlaywrightTest123!');
  31 |   await page.locator('[placeholder="Birthdate"]').fill('1990-01-15');
  32 |   await page.locator('[placeholder="Phone"]').fill('1234567890');
  33 |   await page.locator('[placeholder="Address"]').fill('123 Test Street');
  34 |     await page.locator('button:has-text("Register"), input[type=submit], button').click();
  35 |     await page.waitForLoadState('networkidle');
  36 |   } catch (_) {}
  37 | 
  38 |   // Login with the dynamically detected locators for this application
  39 |   await page.goto(`${baseUrl}/`);
  40 |   await page.waitForLoadState('networkidle');
  41 |   await page.locator('[placeholder="Enter email"]').fill('playwright_test_user@example.com');
  42 |   await page.locator('[placeholder="Enter password"]').fill('PlaywrightTest123!');
  43 |   await page.locator('button:has-text("Login"), input[type=submit], button').click();
  44 | 
  45 |   // Wait for API response — networkidle ensures the auth request completes
  46 |   await page.waitForLoadState('networkidle');
  47 | 
  48 |   // Verify login succeeded; on failure report the actual backend activity.
  49 |   const stillOnLogin = await page.locator('[placeholder="Enter email"]').isVisible().catch(() => false);
  50 |   if (stillOnLogin) {
> 51 |     throw new Error(
     |           ^ Error: Auth setup failed: still on the login page after submitting credentials.
  52 |       'Auth setup failed: still on the login page after submitting credentials.\n' +
  53 |       'Backend /api/ activity observed during this run:\n  ' +
  54 |       (apiEvents.length ? apiEvents.join('\n  ')
  55 |         : 'NONE — the frontend made no /api/ calls, or they never resolved. ' +
  56 |           'The backend API server is almost certainly NOT running/reachable on its port.') +
  57 |       '\nInterpretation:\n' +
  58 |       '  - REQUEST-FAILED ...ERR_CONNECTION_REFUSED  -> backend not running on that port.\n' +
  59 |       '  - REQUEST-FAILED ...(CORS / blocked)        -> backend up but CORS rejects this origin.\n' +
  60 |       '  - RESPONSE 401/409 / no 2xx on /user/get    -> user not registered or wrong credentials.'
  61 |     );
  62 |   }
  63 | 
  64 |   // Save cookies + localStorage so all tests in the "tests" project reuse this session
  65 |   await page.context().storageState({ path: authFile });
  66 | });
  67 | 
```