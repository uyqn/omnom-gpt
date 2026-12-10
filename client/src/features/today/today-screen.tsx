import { getToday } from "@/features/today/api"
import {
  useQueryErrorResetBoundary,
  useSuspenseQuery,
} from "@tanstack/react-query"
import { type ReactNode, Suspense } from "react"
import { ErrorBoundary, type FallbackProps } from "react-error-boundary"
import { Skeleton } from "@/components/ui/skeleton"
import { capitalize, formatDate } from "@/lib/format"
import { Card } from "@/components/ui/card"
import { CircleAlert, Clock, RotateCw } from "lucide-react"
import { Button } from "@/components/ui/button"

export function TodayScreen() {
  const { reset } = useQueryErrorResetBoundary()

  return (
    <TodayScreenLayout>
      <Suspense fallback={<TodayScreenLoading />}>
        <ErrorBoundary fallbackRender={TodayScreenError} onReset={reset}>
          <TodayScreenData />
        </ErrorBoundary>
      </Suspense>
    </TodayScreenLayout>
  )
}

function TodayScreenLayout({ children }: { children: ReactNode }) {
  return (
    <div className="flex flex-col gap-3">
      <h1 className="text-sm font-medium text-muted-foreground">I dag</h1>
      {children}
    </div>
  )
}

function TodayScreenLoading() {
  return (
    <div className="flex flex-col gap-2.5" aria-busy="true">
      <Skeleton className="h-13 w-52.5" />
      <Skeleton className="h-7 w-47.5 rounded-lg" />
      <span className="sr-only">Henter dagens dato</span>
    </div>
  )
}

function TodayScreenError({ resetErrorBoundary }: FallbackProps) {
  return (
    <Card role="alert" className="gap-4 p-5">
      <div className="flex items-start gap-3">
        <div className="flex size-9 shrink-0 items-center justify-center rounded-full bg-destructive/10 text-destructive">
          <CircleAlert className="size-4.5" />
        </div>
        <div className="flex flex-col gap-1">
          <h2 className="text-lg leading-snug font-semibold">
            Kunne ikke hente dagens dato
          </h2>
          <p className="text-base text-muted-foreground">
            Noe gikk galt hos oss eller på veien. Prøv igjen om litt.
          </p>
        </div>
      </div>
      <Button onClick={resetErrorBoundary}>
        <RotateCw />
        Prøv igjen
      </Button>
    </Card>
  )
}

function TodayScreenData() {
  const { data } = useSuspenseQuery({
    queryKey: ["today"],
    queryFn: getToday,
  })

  const { weekDay, date } = formatDate(data.date)

  return (
    <div className="flex flex-col gap-6">
      <time className="flex flex-col gap-2" dateTime={data.date}>
        <span className="text-6xl font-semibold tracking-tight">
          {capitalize(weekDay)}
        </span>{" "}
        <span className="text-2xl text-muted-foreground tabular-nums">
          {date}
        </span>
      </time>
      <p className="flex items-center gap-2 text-sm text-muted-foreground">
        <Clock className="size-4" />
        Dato fra serveren, norsk tid
      </p>
    </div>
  )
}
