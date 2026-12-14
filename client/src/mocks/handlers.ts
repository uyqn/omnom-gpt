import { apiPath } from "@/lib/api"
import { http, HttpResponse } from "msw/http"

export const TEST_TODAY = { date: "2026-12-06" }
export const TEST_TODAY_FORMATTED = {
  weekDay: "søndag",
  date: "6. desember 2026",
}
export const TEST_USER = { name: "Alice" }

export const handlers = [
  http.get(apiPath("/today"), function () {
    return HttpResponse.json(TEST_TODAY)
  }),
  http.get(apiPath("/whoami"), function () {
    return HttpResponse.json(TEST_USER)
  }),
]
