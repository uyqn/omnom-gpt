import { server } from "@/mocks/node"
import { afterEach } from "vitest"

beforeAll(function () {
  return server.listen({ onUnhandledFrame: "error" })
})
afterEach(function () {
  return server.resetHandlers()
})
afterAll(function () {
  return server.close()
})
