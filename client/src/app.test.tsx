import { expect, test, vi } from "vitest"
import { renderWithProvider } from "@/test/render"
import { App } from "@/app"
import { screen } from "@testing-library/react"
import { TEST_TODAY_FORMATTED, TEST_USER } from "@/mocks/handlers"
import { capitalize } from "@/lib/format"
import { type AuthContextProps, useAuth } from "react-oidc-context"
import { userEvent } from "@testing-library/user-event"

vi.mock("react-oidc-context", function () {
  return { useAuth: vi.fn() }
})

function mockAuthenticated(
  isAuthenticated: boolean,
  options: Partial<Pick<AuthContextProps, "isLoading" | "error">> = {}
) {
  const auth = {
    isAuthenticated,
    isLoading: false,
    signinRedirect: vi.fn(),
    signoutRedirect: vi.fn(),
    ...options,
  } as unknown as AuthContextProps

  vi.mocked(useAuth).mockReturnValue(auth)

  return auth
}

test('Logged out shows "Logg inn" and no day page', function () {
  mockAuthenticated(false)
  renderWithProvider(<App />)
  screen.getByRole("button", { name: "Logg inn" })
  expect(screen.queryByText("I dag")).toBeNull()
})

test('Clicking "Logg inn" calls signinRedirect', async function () {
  const { signinRedirect } = mockAuthenticated(false)
  renderWithProvider(<App />)

  const user = userEvent.setup()
  await user.click(screen.getByRole("button", { name: "Logg inn" }))

  expect(signinRedirect).toHaveBeenCalledOnce()
})

test('Logged in shows "Hei, Alice" and the date', async function () {
  mockAuthenticated(true)
  renderWithProvider(<App />)

  await screen.findByText(`Hei, ${TEST_USER.name}`)
  await screen.findByText(capitalize(TEST_TODAY_FORMATTED.weekDay))
  await screen.findByText(TEST_TODAY_FORMATTED.date)
})

test('While loading, neither "Logg inn" nor "I dag" shows', function () {
  mockAuthenticated(false, { isLoading: true })
  renderWithProvider(<App />)
  expect(screen.queryByRole("button", { name: "Logg inn" })).toBeNull()
  expect(screen.queryByText("I dag")).toBeNull()
})

test('A login error shows "Innloggingen ble ikke fullført" and "Logg inn"', function () {
  const error = Object.assign(new Error("login failed"), {
    source: "signinCallback" as const,
  })
  mockAuthenticated(false, { error })
  renderWithProvider(<App />)
  screen.getByText("Innloggingen ble ikke fullført")
  screen.getByRole("button", { name: "Logg inn" })
})

test('Clicking "Logg ut" calls signoutRedirect', async function () {
  const { signoutRedirect } = mockAuthenticated(true)
  renderWithProvider(<App />)

  const user = userEvent.setup()
  await user.click(screen.getByRole("button", { name: "Logg ut" }))

  expect(signoutRedirect).toHaveBeenCalledOnce()
})

test('When not logged in, "Log out" button is hidden', function () {
  mockAuthenticated(false)
  renderWithProvider(<App />)
  expect(screen.queryByRole("button", { name: "Logg ut" })).toBeNull()
})
