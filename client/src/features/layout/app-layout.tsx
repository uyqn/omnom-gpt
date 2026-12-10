import type { ReactNode } from "react"
import { Logo } from "@/components/logo"

type Props = {
  children: ReactNode
}

export function AppLayout(props: Props) {
  return (
    <div className="flex min-h-dvh flex-col px-6 pt-6 pb-8 md:px-12 md:pt-8 md:pb-10">
      <header className="flex h-11 items-center">
        <Logo />
      </header>
      <main className="flex flex-1 flex-col justify-center pb-16 md:items-center">
        <div className="w-full max-w-120">{props.children}</div>
      </main>
    </div>
  )
}
