import { UserManager, WebStorageStateStore } from "oidc-client-ts"

export const userManager = new UserManager({
  authority: import.meta.env.VITE_OIDC_AUTHORITY,
  client_id: import.meta.env.VITE_OIDC_CLIENT_ID,
  redirect_uri: window.location.origin,
  post_logout_redirect_uri: window.location.origin,
  extraQueryParams: { audience: import.meta.env.VITE_OIDC_AUDIENCE },
  scope: "openid profile offline_access",
  userStore: new WebStorageStateStore({ store: window.localStorage }),
  revokeTokensOnSignout: true,
})

export async function renewExpiredSession(manager: UserManager) {
  const user = await manager.getUser()

  if (user?.expired) {
    try {
      await manager.signinSilent()
    } catch {
      await manager.removeUser()
    }
  }
}
