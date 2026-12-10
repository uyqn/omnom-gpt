import { expect, test, vi } from "vitest"
import { capitalize, formatDate } from "@/lib/format"

test("formats an ISO date as a Norwegian weekday and long date", function () {
  const formatted = formatDate("2026-12-06")
  expect(formatted.weekDay).toEqual("søndag")
  expect(formatted.date).toEqual("6. desember 2026")
})

test("keeps the calendar date in a time zone west of UTC", function () {
  vi.stubEnv("TZ", "America/New_York")

  const formatted = formatDate("2026-12-06")
  expect(formatted.weekDay).toEqual("søndag")
  expect(formatted.date).toEqual("6. desember 2026")
})

test("capitalize makes the first character uppercase", function () {
  expect(capitalize("søndag")).toEqual("Søndag")
})
