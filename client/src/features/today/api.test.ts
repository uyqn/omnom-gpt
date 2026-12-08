import { afterEach, expect, test, vi } from "vitest"
import { getToday } from "@/features/today/api"

function mockFetch(value: Response) {
  const mockedFetch = vi.fn().mockResolvedValue(value)
  vi.stubGlobal("fetch", mockedFetch)
  return mockedFetch
}

test("requests /api/today with GET", async function () {
  const mockedFetch = mockFetch(Response.json({ date: "2026-12-08" }))
  await getToday()
  expect(mockedFetch).toHaveBeenCalledExactlyOnceWith("/api/today", {
    method: "GET",
  })
})

test("returns the parsed body", async function () {
  mockFetch(Response.json({ date: "2026-12-08" }))
  await expect(getToday()).resolves.toEqual({ date: "2026-12-08" })
})

test("a 500 rejects with message", async function () {
  mockFetch(new Response(null, { status: 500 }))
  await expect(getToday()).rejects.toThrow("500")
})

test("network failure rejects", async function () {
  vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError()))
  await expect(getToday()).rejects.toThrow(TypeError)
})

afterEach(function () {
  vi.unstubAllGlobals()
})
