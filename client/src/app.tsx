import { TodayScreen } from "@/features/today/today-screen"
import { AppLayout } from "@/features/layout/app-layout"
import { AuthGate } from "@/features/auth/auth-gate"
import { Greeting } from "@/features/auth/greeting"

export function App() {
  return (
    <AppLayout>
      <AuthGate>
        <div className="flex flex-col gap-4">
          <Greeting />
          <TodayScreen />
        </div>
      </AuthGate>
    </AppLayout>
  )
}
