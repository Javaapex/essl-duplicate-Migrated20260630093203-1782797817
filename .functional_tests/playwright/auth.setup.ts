import { test as setup, expect } from '@playwright/test';
import path from 'path';

const baseUrl = process.env.BASE_URL || 'http://localhost:56442';
export const authFile = path.join(__dirname, 'auth.json');

setup('create authenticated session', async ({ page }) => {

  // Capture backend API activity so failures report the REAL cause
  // (connection refused = backend down, CORS = blocked, 401/409 = rejected).
  const apiEvents: string[] = [];
  page.on('requestfailed', (req) => {
    if (/\/api\//.test(req.url())) {
      apiEvents.push(`REQUEST-FAILED ${req.method()} ${req.url()} :: ${req.failure()?.errorText}`);
    }
  });
  page.on('response', (res) => {
    if (/\/api\//.test(res.url())) {
      apiEvents.push(`RESPONSE ${res.status()} ${res.request().method()} ${res.url()}`);
    }
  });

  // Register the test user (safe to fail if already registered)
  try {
    await page.goto(`${baseUrl}/register`);
    await page.waitForLoadState('networkidle');
  await page.locator('[placeholder="Firstname"]').fill('TestUser');
  await page.locator('[placeholder="Lastname"]').fill('Playwright');
  await page.locator('[placeholder="Email"]').fill('playwright_test_user@example.com');
  await page.locator('[placeholder="Password"]').fill('PlaywrightTest123!');
  await page.locator('[placeholder="Birthdate"]').fill('1990-01-15');
  await page.locator('[placeholder="Phone"]').fill('1234567890');
  await page.locator('[placeholder="Address"]').fill('123 Test Street');
    await page.locator('button:has-text("Register"), input[type=submit], button').click();
    await page.waitForLoadState('networkidle');
  } catch (_) {}

  // Login with the dynamically detected locators for this application
  await page.goto(`${baseUrl}/`);
  await page.waitForLoadState('networkidle');
  await page.locator('[placeholder="Enter email"]').fill('playwright_test_user@example.com');
  await page.locator('[placeholder="Enter password"]').fill('PlaywrightTest123!');
  await page.locator('button:has-text("Login"), input[type=submit], button').click();

  // Wait for API response — networkidle ensures the auth request completes
  await page.waitForLoadState('networkidle');

  // Verify login succeeded; on failure report the actual backend activity.
  const stillOnLogin = await page.locator('[placeholder="Enter email"]').isVisible().catch(() => false);
  if (stillOnLogin) {
    throw new Error(
      'Auth setup failed: still on the login page after submitting credentials.\n' +
      'Backend /api/ activity observed during this run:\n  ' +
      (apiEvents.length ? apiEvents.join('\n  ')
        : 'NONE — the frontend made no /api/ calls, or they never resolved. ' +
          'The backend API server is almost certainly NOT running/reachable on its port.') +
      '\nInterpretation:\n' +
      '  - REQUEST-FAILED ...ERR_CONNECTION_REFUSED  -> backend not running on that port.\n' +
      '  - REQUEST-FAILED ...(CORS / blocked)        -> backend up but CORS rejects this origin.\n' +
      '  - RESPONSE 401/409 / no 2xx on /user/get    -> user not registered or wrong credentials.'
    );
  }

  // Save cookies + localStorage so all tests in the "tests" project reuse this session
  await page.context().storageState({ path: authFile });
});
