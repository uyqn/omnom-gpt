import { userManager } from "@/features/auth/user-manager"

const API_BASE = "/api"

export type ApiPath = `/${string}`
export function apiPath(path: ApiPath) {
  return `${API_BASE}${path}`
}

type HTTPMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE"
async function request(
  method: HTTPMethod,
  path: ApiPath,
  body?: unknown
): Promise<Response> {
  const user = await userManager.getUser()
  const authorization: Record<string, string> =
    user === null ? {} : { Authorization: `Bearer ${user.access_token}` }
  const data: RequestInit =
    body === null || body === undefined
      ? { headers: authorization }
      : {
          headers: {
            ...authorization,
            "Content-Type": "application/json",
          },
          body: JSON.stringify(body),
        }

  const response = await fetch(apiPath(path), {
    method,
    ...data,
  })
  if (!response.ok)
    throw new Error(
      `${method} ${API_BASE}${path} failed with status ${response.status}`
    )
  return response
}

export async function GET<T>(path: ApiPath): Promise<T> {
  const response = await request("GET", path)
  return response.json()
}

async function parse<T>(response: Response): Promise<T> {
  if (response.status === 204) return undefined as T
  return response.json()
}

export async function POST<T = void>(path: ApiPath, data: unknown): Promise<T> {
  const response = await request("POST", path, data)
  return parse(response)
}

export async function PUT<T = void>(path: ApiPath, data?: unknown): Promise<T> {
  const response = await request("PUT", path, data)
  return parse(response)
}

export async function PATCH<T = void>(
  path: ApiPath,
  data?: unknown
): Promise<T> {
  const response = await request("PATCH", path, data)
  return parse(response)
}

export async function DELETE(path: ApiPath): Promise<void> {
  await request("DELETE", path)
}
