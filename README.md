# monoflow

Extra triggers, conditions and steps for Keycloak workflows (Keycloak 26.7+).

Keycloak's built-in workflows only match exact values and have a small set of steps. monoflow adds the pieces I kept missing, so most rules can be written as JSON instead of code.

## Triggers (`on`)

| Trigger | Fires on |
|---|---|
| `user-event(TYPE,...)` | Keycloak user events, e.g. `user-event(VERIFY_EMAIL)`, `user-event(UPDATE_PASSWORD,LOGOUT)` |
| `user-admin-event(OP,...)` | Admin API changes to a user, e.g. `user-admin-event(UPDATE)`, `user-admin-event(GROUP_MEMBERSHIP:CREATE)` |
| `sign-up(SCENARIO,...)` | finished sign-ups from [monogate](https://github.com/mohcen/monogate), after groups and attributes are set, e.g. `sign-up(guest)`, `sign-up(partner-*)` |

`user-event` listens to account-related events only (login, logout, verify email, profile and credential changes, lockouts). Token events are ignored. Override the list with `KC_SPI_WORKFLOW_EVENT__USER_EVENT__TYPES`.

## Conditions (`if`)

| Condition | True when |
|---|---|
| `has-email-domain(a.com,b.org)` | email or username ends with `@a.com` or `@b.org` |
| `user-field-like(email=*@a.com\|*@b.org)` | a field or attribute matches a pattern (`*`, `?`, case-insensitive) |
| `user-flag(emailVerified)`, `user-flag(!enabled)` | a boolean field is true / false |
| `has-required-action(VERIFY_EMAIL)` | the user has one of the required actions |
| `has-credential(otp)` | the user has a credential of that type |
| `created-within(10m)`, `created-older-than(30d)` | account age |
| `event-client(web-*\|shop)` | the event came from one of these clients |
| `event-detail(register_method=form)` | a detail of the event matches |

All conditions work in event-based and scheduled workflows, except the `event-` ones, which are never true without a user event. Bad parameters are rejected when the workflow is saved.

## Steps (`uses`)

| Step | Does |
|---|---|
| `set-email-verified` | `value: true\|false` |
| `enable-user` | enables the user |
| `logout-user` | ends all sessions |
| `remove-credential` | `type: otp` |
| `set-user-attribute-template` | `key: template`, e.g. `domain: ${emailDomain}` |
| `log` | `message`, `level` |
| `http-call` | calls a URL, see below |

Template variables: `${id}`, `${username}`, `${email}`, `${emailDomain}`, `${firstName}`, `${lastName}`, `${emailVerified}`, `${enabled}`, `${realm}`, `${event}`, `${now}`, `${attr.NAME}`, `${eventClient}`, `${eventIp}`, `${eventDetail.NAME}`.

Note: attributes are only stored if your user profile declares them (or allows unmanaged attributes).

### http-call

```json
{
  "uses": "http-call",
  "with": {
    "url": "https://hooks.example.com/keycloak",
    "body": "{\"user\":\"${username}\",\"event\":\"${event}\"}",
    "header-env.Authorization": "MONOFLOW_HOOK_TOKEN"
  }
}
```

- Nothing is called unless the host is allowed: `KC_SPI_WORKFLOW_STEP__HTTP_CALL__ALLOWED_HOSTS=hooks.example.com`
- The URL can't contain variables.
- Secret headers come from env vars starting with `MONOFLOW_`.
- `sign-env: MONOFLOW_HOOK_SECRET` signs the call: `X-Monoflow-Signature` is `sha256=` + HMAC-SHA256 of `<X-Monoflow-Timestamp>.<body>`.
- Other options: `method`, `content-type`, `header.NAME`, `timeout` (default `5s`), `fail-on-error` (default `false`).

## Examples

Skip email verification for a partner domain:

```json
{
  "name": "partner-no-verify",
  "on": "user-created",
  "if": "has-email-domain(partner.example)",
  "steps": [
    { "uses": "remove-required-action", "with": { "action": "VERIFY_EMAIL" } }
  ]
}
```

React when an attribute is set after the user was created:

```json
{
  "name": "type-2-onboarding",
  "on": "user-admin-event(UPDATE)",
  "if": "has-user-attribute(userType=2) and not is-member-of(/onboarded)",
  "steps": [
    { "uses": "join-group", "with": { "group": "/onboarded" } }
  ]
}
```

Clean up guest accounts from one app after a month:

```json
{
  "name": "guest-cleanup",
  "on": "sign-up(guest)",
  "steps": [
    { "uses": "delete-user", "after": "30d" }
  ]
}
```

Reset 2FA and sign out after a password reset:

```json
{
  "name": "reset-2fa-on-password-reset",
  "on": "user-event(RESET_PASSWORD)",
  "steps": [
    { "uses": "remove-credential", "with": { "type": "otp" } },
    { "uses": "logout-user" }
  ]
}
```

## Build

```bash
mvn package
```

Copy `target/monoflow.jar` to `/opt/keycloak/providers/` and run `kc.sh build`.

Keycloak marks the workflow SPIs as internal, so test again after each Keycloak upgrade.

## License

Apache License 2.0
