import { renewExpiredSession } from "@/features/auth/user-manager"
import type { UserManager } from "oidc-client-ts"
import { expect } from "vitest"

function mockUserManager(resolvedValue: { expired: boolean } | null) {
  return {
    getUser: vi.fn().mockResolvedValue(resolvedValue),
    signinSilent: vi.fn(),
    removeUser: vi.fn(),
  } as unknown as UserManager
}

test("When the stored user is expired, the function calls signinSilent", async function () {
  const manager = mockUserManager({ expired: true })
  await renewExpiredSession(manager)
  expect(manager.signinSilent).toHaveBeenCalled()
  expect(manager.removeUser).not.toHaveBeenCalled()
})
test("When the stored user is still valid, it calls neither signinSilent nor removeUser", async function () {
  const manager = mockUserManager({ expired: false })
  await renewExpiredSession(manager)
  expect(manager.signinSilent).not.toHaveBeenCalled()
  expect(manager.removeUser).not.toHaveBeenCalled()
})
test("When there's no stored user, it does nothing", async function () {
  const manager = mockUserManager(null)
  await renewExpiredSession(manager)
  expect(manager.signinSilent).not.toHaveBeenCalled()
  expect(manager.removeUser).not.toHaveBeenCalled()
})
test("When the renewal fails, it calls removeUser", async function () {
  const manager = {
    getUser: vi.fn().mockResolvedValue({ expired: true }),
    signinSilent: vi.fn().mockRejectedValue(new Error()),
    removeUser: vi.fn(),
  } as unknown as UserManager

  await renewExpiredSession(manager)
  expect(manager.removeUser).toHaveBeenCalledOnce()
})
