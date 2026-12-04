# Final Report

## 1. Tests

```text
mvn -q clean test
→ exit 0
Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Suites: CliFlowTranscript (1), CartAndProduct (2), Money (3), OrderPaymentReview (3),
CheckoutSmoke (1), InventoryAndSessionFix (4), PasswordHasher (1), PaymentConfirm (4),
UserStoryScenarios (12).

## 2. Consistency audit

```text
python scripts/full-signature-audit.py
Types checked: 69
Fields checked: 159
Enum constants checked: 14
Methods checked: 372
Missing: 0
Extra: 0
Mismatched: 0
AUDIT RESULT: ALL MATCHED
Extra: 0
Missing: 0
Mismatched: 0
```

CliMessages fields are intentionally not audited field-by-field (Domain_Model one-liner).

## 3. Checkstyle + coding-rule greps

```text
mvn -q checkstyle:check
→ exit 0
```

`scripts/proof-rules.ps1`:

| Check | Result |
|---|---|
| Lines > 100 in `src/` | `(none)` |
| TAB characters in `src/` | `(none)` |
| Empty catch blocks | `(none)` |
| `import org.example.(service\|cli)` in model | `(none)` |
| `import org.example.cli` in service | `(none)` |
| Boolean flag params (non-private heuristic) | `(none)` |
| `return null;` | only private `UserService.parseOptionalEmail/Phone` |

## 4. User-story coverage + run transcript

- Coverage: [`USER_STORY_COVERAGE.md`](USER_STORY_COVERAGE.md) (US 1–36)
- Transcript: [`CLI_SMOKE_TRANSCRIPT.txt`](CLI_SMOKE_TRANSCRIPT.txt) from `CliFlowTranscriptTest`

```text
Login successful.
Payment failed: Card declined by simulated gateway
Payment successful.
Review submitted.
Logged out.
Stock adjusted.
Product deactivated.
... | Clean Code | stock=40 | active=false
Goodbye.
```

## 5. Changes in this task

### Domain_Model.md
- `confirmPayment` flow: non-PENDING → `InvalidOperationException`; fail / amount mismatch /
  out-of-stock → `markFailed`; else deduct stock then success + `markAsPaid` + clear cart
- CQS return contract: only `register*`, `create*`, `login`, `addAddress`, `placeOrder`,
  `payOrder`, `requestPasswordReset` return created objects
- CLI note: no business rules; reads input, calls services, prints results/errors
- Nullable getters → `Optional` (`User.getEmail/getPhone`, `UserSession.getEndedAt`,
  `Payment.getGatewayReference/getFailureReason/getCompletedAt`)
- CliMessages: one-liner, not audited field-by-field
- Constructor note: also exempts `service.request` DTOs and `ProductDraft`/`Address` builders

### Code
- `PaymentService.confirmPayment` rewritten to match the model flow
- `CliMessages` slimmed to messages/prompts/menus/`String.format` templates
- Optional getters on `User`, `Payment`, `UserSession`; callers updated
- Audit script skips CliMessages fields
- `PaymentConfirmTest` (confirm twice, out-of-stock, failed result, amount mismatch)

## 6. Deviations

None.
