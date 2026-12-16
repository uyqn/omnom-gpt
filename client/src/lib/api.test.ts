import { userManager } from "@/features/auth/user-manager"
import { User } from "oidc-client-ts"
import { server } from "@/mocks/node"
import { http, HttpResponse } from "msw/http"
import { apiPath, GET } from "@/lib/api"
import { afterEach } from "vitest"
import { TEST_TODAY } from "@/mocks/handlers"

test("An API request carries Authorization: Bearer <token>", async function () {
  const access_token = "test_token"
  const now = Math.floor(Date.now() / 1000)
  await userManager.storeUser(
    new User({
      profile: {
        sub: "test-user",
        iss: "https://omnom.gpt",
        aud: "omnom-api",
        iat: now,
        exp: now + 60 * 60,
      },
      access_token,
      token_type: "Bearer",
    })
  )

  let authorization: string | null = null
  server.use(
    http.get(apiPath("/today"), function ({ request }) {
      authorization = request.headers.get("Authorization")
      return HttpResponse.json(TEST_TODAY)
    })
  )
  await GET<{ date: string }>("/today")

  expect(authorization).toBe(`Bearer ${access_token}`)
})

afterEach(async function () {
  await userManager.removeUser()
})
