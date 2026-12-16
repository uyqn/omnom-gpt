import { useSuspenseQuery } from "@tanstack/react-query"
import { getWhoAmI } from "@/features/auth/api"
import { ErrorBoundary } from "react-error-boundary"
import { Skeleton } from "@/components/ui/skeleton"
import { Suspense } from "react"

export function Greeting() {
  return (
    <Suspense fallback={<GreetingLoading />}>
      <ErrorBoundary fallback={null}>
        <GreetByName />
      </ErrorBoundary>
    </Suspense>
  )
}

function GreetByName() {
  const { data } = useSuspenseQuery({
    queryKey: ["whoami"],
    queryFn: getWhoAmI,
  })

  return (
    <p className="text-lg leading-snug font-medium">{`Hei, ${data.name}`}</p>
  )
}

function GreetingLoading() {
  return (
    <div aria-busy="true">
      <Skeleton className="h-6.5 w-24 rounded-lg" />
      <span className="sr-only">Henter navnet ditt</span>
    </div>
  )
}
