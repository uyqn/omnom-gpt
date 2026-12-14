import { test } from "vitest"
import { TodayScreen } from "@/features/today/today-screen"
import { screen } from "@testing-library/react"
import { userEvent } from "@testing-library/user-event"
import { renderWithProvider } from "@/test/render"
import { server } from "@/mocks/node"
import { http, HttpResponse } from "msw/http"
import { apiPath } from "@/lib/api"

test("shows today's weekday and date from the backend", async function () {
  renderWithProvider(<TodayScreen />)

  await screen.findByText("Søndag")
  await screen.findByText("6. desember 2026")
})

test("tells the user it can't reach the server when the network fails", async function () {
  server.use(
    http.get(apiPath("/today"), function () {
      return HttpResponse.error()
    })
  )
  renderWithProvider(<TodayScreen />)

  await screen.findByRole("alert")
  screen.getByRole("heading", { name: "Kunne ikke hente dagens dato" })
  screen.getByRole("button", { name: "Prøv igjen" })
})

test("shows the same error when the backend answers with an error status", async function () {
  server.use(
    http.get(apiPath("/today"), function () {
      return new HttpResponse(null, { status: 500 })
    })
  )
  renderWithProvider(<TodayScreen />)

  await screen.findByRole("alert")
  screen.getByRole("heading", { name: "Kunne ikke hente dagens dato" })
  screen.getByRole("button", { name: "Prøv igjen" })
})

test("shows the date after a successful retry", async function () {
  server.use(
    http.get(
      apiPath("/today"),
      function () {
        return HttpResponse.error()
      },
      { once: true }
    )
  )
  renderWithProvider(<TodayScreen />)

  await screen.findByRole("alert")

  const user = userEvent.setup()
  await user.click(screen.getByRole("button", { name: "Prøv igjen" }))

  await screen.findByText("Søndag")
  await screen.findByText("6. desember 2026")
})
