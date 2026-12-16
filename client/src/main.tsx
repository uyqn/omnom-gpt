import { StrictMode } from "react"
import { createRoot } from "react-dom/client"

import "./index.css"
import { App } from "./app"
import { ThemeProvider } from "@/components/theme-provider"
import { QueryClient, QueryClientProvider } from "@tanstack/react-query"
import { AuthProvider } from "react-oidc-context"
import { renewExpiredSession, userManager } from "@/features/auth/user-manager"

const queryClient = new QueryClient()
await renewExpiredSession(userManager)

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <AuthProvider
      userManager={userManager}
      onSigninCallback={function () {
        window.history.replaceState(
          {},
          document.title,
          window.location.pathname
        )
      }}
    >
      <QueryClientProvider client={queryClient}>
        <ThemeProvider>
          <App />
        </ThemeProvider>
      </QueryClientProvider>
    </AuthProvider>
  </StrictMode>
)
