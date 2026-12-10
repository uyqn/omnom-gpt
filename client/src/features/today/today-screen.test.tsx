import { expect, test, vi } from "vitest"
import { TodayScreen } from "@/features/today/today-screen"
import { render, screen } from "@testing-library/react"
import type { ReactNode } from "react"
import { QueryClient, QueryClientProvider } from "@tanstack/react-query"
import { userEvent } from "@testing-library/user-event"

function renderWithProvider(ui: ReactNode) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={queryClient}>{ui}</QueryClientProvider>
  )
}

test("shows today's weekday and date from the backend", async function () {
  const mockedFetch = vi
    .fn()
    .mockResolvedValue(Response.json({ date: "2026-12-06" }))
  vi.stubGlobal("fetch", mockedFetch)
  renderWithProvider(<TodayScreen />)

  await screen.findByText("Søndag")
  await screen.findByText("6. desember 2026")
})

test("tells the user it can't reach the server when the network fails", async function () {
  const mockedFetch = vi.fn().mockRejectedValue(new TypeError())
  vi.stubGlobal("fetch", mockedFetch)
  renderWithProvider(<TodayScreen />)

  await screen.findByRole("alert")
  screen.getByRole("heading", { name: "Får ikke kontakt med serveren" })
  screen.getByRole("button", { name: "Prøv igjen" })
})

test("shows the same error when the backend answers with an error status", async function () {
  const mockedFetch = vi
    .fn()
    .mockResolvedValue(new Response(null, { status: 500 }))
  vi.stubGlobal("fetch", mockedFetch)
  renderWithProvider(<TodayScreen />)

  await screen.findByRole("alert")
  screen.getByRole("heading", { name: "Får ikke kontakt med serveren" })
  screen.getByRole("button", { name: "Prøv igjen" })
})

test("shows the date after a successful retry", async function () {
  const mockedFetch = vi
    .fn()
    .mockRejectedValueOnce(new TypeError())
    .mockResolvedValue(Response.json({ date: "2026-12-06" }))
  vi.stubGlobal("fetch", mockedFetch)
  renderWithProvider(<TodayScreen />)

  await screen.findByRole("alert")

  const user = userEvent.setup()
  await user.click(screen.getByRole("button", { name: "Prøv igjen" }))

  await screen.findByText("Søndag")
  await screen.findByText("6. desember 2026")

  expect(mockedFetch).toHaveBeenCalledTimes(2)
})
