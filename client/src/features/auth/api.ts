import { GET } from "@/lib/api"

type WhoAmIResponse = { name: string }
export async function getWhoAmI() {
  return GET<WhoAmIResponse>("/whoami")
}
