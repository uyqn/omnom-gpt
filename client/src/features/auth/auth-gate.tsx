import type { ReactNode } from "react"
import { useAuth } from "react-oidc-context"
import { CircleAlert, LoaderCircle, Lock, LogIn } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"

type Props = {
  children: ReactNode
}

export function AuthGate(props: Props) {
  const { isLoading, isAuthenticated } = useAuth()

  if (isLoading) {
    return <AuthLoading />
  }

  if (!isAuthenticated) {
    return <LoginScreen />
  }

  return <>{props.children}</>
}

function AuthLoading() {
  return (
    <div
      role="status"
      aria-busy="true"
      className="flex items-center justify-center gap-2 text-sm font-medium text-muted-foreground"
    >
      <LoaderCircle aria-hidden className="size-4.5 motion-safe:animate-spin" />
      <span>Sjekker innloggingen</span>
    </div>
  )
}

function LoginScreen() {
  const { signinRedirect, error } = useAuth()

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-col gap-2">
        <h1 className="text-3xl leading-tight font-semibold tracking-tight">
          Logg inn for å se dagen din
        </h1>
        <p className="text-base text-muted-foreground">
          OmnomGPT er bare for inviterte kontoer.
        </p>
      </div>
      {error && <LoginError />}
      <div className="flex flex-col gap-4">
        <Button
          className="w-full text-base md:w-auto md:self-start"
          onClick={() => signinRedirect()}
        >
          <LogIn aria-hidden />
          Logg inn
        </Button>
        <p className="flex items-center gap-2 text-sm text-muted-foreground">
          <Lock aria-hidden className="size-4" />
          Du logger inn på en egen, sikker side og kommer tilbake hit.
        </p>
      </div>
    </div>
  )
}

function LoginError() {
  return (
    <Card role="alert" className="flex-row items-start gap-3 p-5">
      <div className="flex size-9 shrink-0 items-center justify-center rounded-full bg-destructive/10 text-destructive">
        <CircleAlert aria-hidden className="size-4.5" />
      </div>
      <div className="flex flex-col gap-1">
        <h2 className="text-lg leading-snug font-semibold">
          Innloggingen ble ikke fullført
        </h2>
        <p className="text-base text-muted-foreground">
          Prøv igjen. Skjer det igjen, kan innloggingssiden være nede en liten
          stund.
        </p>
      </div>
    </Card>
  )
}
