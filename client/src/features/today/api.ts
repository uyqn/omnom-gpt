import { GET } from "@/lib/api"

type TodayResponse = { date: string }
export async function getToday() {
  return GET<TodayResponse>("/today")
}
