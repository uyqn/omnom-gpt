import { expect, test } from "vitest"
import { getToday } from "@/features/today/api"
import { TEST_TODAY } from "@/mocks/handlers"
import { server } from "@/mocks/node"
import { http, HttpResponse } from "msw/http"
import { apiPath } from "@/lib/api"

test("requests today's date and returns the parsed body", async function () {
  await expect(getToday()).resolves.toEqual(TEST_TODAY)
})

test("a 500 rejects with message", async function () {
  server.use(
    http.get(apiPath("/today"), function () {
      return new HttpResponse(null, { status: 500 })
    })
  )
  await expect(getToday()).rejects.toThrow("500")
})

test("network failure rejects", async function () {
  server.use(
    http.get(apiPath("/today"), function () {
      return HttpResponse.error()
    })
  )
  await expect(getToday()).rejects.toThrow(TypeError)
})
