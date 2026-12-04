# ADR-0002: Login provider

## 1. Context

Two invited adults log in to a React PWA installed on the iOS home screen. The Quarkus backend validates access tokens as an OpenID Connect resource server; identity always comes from the validated token. Nobody else may sign up.

After the switch from Cal AI, the backend also serves MCP. AI assistant clients then need tokens from an OAuth authorization server. The MCP specification revision 2026-07-28 requires OAuth 2.1 with PKCE, authorization server metadata, and resource indicators. It recommends Client ID Metadata Documents for client registration and deprecates Dynamic Client Registration, which stays allowed for at least twelve months.

What matters, in order: free for two users, standard OpenID Connect so the backend is not tied to a vendor, data stored in the EU, sessions that survive on an iOS PWA, and MCP authorization that is possible on paper.

Figures and capabilities were read from the vendors' own pages on 2026-12-03. MCP support was checked against documentation only and not tested. The full comparison with sources is in issue #4.

## 2. Decision

Use **Auth0** on the Free plan, with the tenant created in the EU region.

- **Access:** self-service sign-up is disabled on the database connection, and the two accounts are created by hand.
- **Tokens:** the backend is registered as an API in Auth0, so access tokens are JWTs with that API as audience. Quarkus validates them through standard discovery and JWKS.
- **Sessions:** the PWA uses refresh token rotation, which does not depend on third-party cookies.
- **Local development:** the Keycloak that Quarkus starts in dev mode. The backend only knows an issuer and an audience, so the provider is configuration.

The decision is made now and applied when login is built against a hosted provider.

## 3. Alternatives considered

- **WorkOS AuthKit.** The clearest MCP documentation of the three: Client ID Metadata Documents, Dynamic Client Registration and resource indicators are all documented, and invitation-only sign-up is a documented mode. Rejected for now because data is stored in the United States with no EU region found, a custom domain costs $99 a month, and without one the browser SDK keeps the refresh token in local storage. Session tokens also carry no audience by default and come from a different issuer than MCP tokens. It is the first candidate if Auth0 fails at the MCP spike.
- **Stytch.** Free for 10,000 users. Rejected because it operates only from servers in the United States, first-party login gives a Stytch session token and not a standard OpenID Connect flow, no documented switch disables sign-up for a whole project, and no documentation of resource indicators was found.
- **Firebase Authentication.** Google's own service, free for 50,000 users, and it would keep hosting and login in one account. Rejected because it processes data only in the United States, and no documentation shows it acting as an authorization server that MCP clients can register with, so it would have to be replaced or supplemented when MCP arrives.
- **Self-hosted Keycloak.** Standard and already used locally. Rejected for production because it needs an always-on server with its own database, which costs more than the rest of the application and adds upgrades and backups to maintain.

## 4. Consequences

- Login costs nothing at two users. The Free plan allows 25,000 monthly active users and one custom domain, which needs a credit card for verification.
- A person signing in with Google could still create an account, because the sign-up block covers only database and passwordless connections. Google sign-in stays off unless an allowlist is added first.
- The Auth0 browser SDK keeps tokens in memory by default, so reopening the PWA needs a way to restore the session. The documented option is storing tokens in local storage, which is more exposed to script injection. Whether a custom domain also solves it was not confirmed; the choice is made when login is built.
- Auth0 deletes Free tenants after 150 days without activity.
- MCP support on the Free plan is not confirmed. Auth0 documents "Auth for MCP" with Client ID Metadata Documents and Dynamic Client Registration, but dynamic registration through metadata documents is in early access and tied to an entitlement, and the pricing page does not list these features per plan.
- Changing provider later means changing the issuer, the audience and the client id, and creating the two accounts again. No application data lives with the provider.

Revisit this decision if any of these happen:

- The MCP spike (#1) shows that ChatGPT or Claude cannot register as clients on the Auth0 Free plan.
- Sessions on the iOS PWA cannot be kept alive without paying.
- Auth0 changes the Free plan so that a custom domain or the features above are no longer included.

## 5. Status

Accepted 2026-12-04.
