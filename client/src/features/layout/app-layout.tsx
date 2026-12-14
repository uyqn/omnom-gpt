import type { ReactNode } from "react"
import { Logo } from "@/components/logo"
import { Button } from "@/components/ui/button"
import { LogOut } from "lucide-react"
import { useAuth } from "react-oidc-context"

type Props = {
  children: ReactNode
}

export function AppLayout(props: Props) {
  const { isAuthenticated, signoutRedirect } = useAuth()

  return (
    <div className="flex min-h-dvh flex-col px-6 pt-6 pb-8 md:px-12 md:pt-8 md:pb-10">
      <header className="flex h-11 items-center justify-between">
        <Logo />
        {isAuthenticated && (
          <Button
            variant="ghost"
            className="-mr-3 gap-2 px-3"
            onClick={() => signoutRedirect()}
          >
            <LogOut aria-hidden />
            Logg ut
          </Button>
        )}
      </header>
      <main className="flex flex-1 flex-col justify-center pb-16 md:items-center">
        <div className="w-full max-w-120">{props.children}</div>
      </main>
    </div>
  )
}
