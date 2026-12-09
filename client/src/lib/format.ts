const LOCALE_NO = "nb-no"

function dateTimeFormatter(
  date: Date,
  options?: Omit<Intl.DateTimeFormatOptions, "timeZone">
) {
  return Intl.DateTimeFormat(LOCALE_NO, { timeZone: "UTC", ...options }).format(
    date
  )
}

export function formatDate(date: string) {
  const dateObject = new Date(date)
  const weekDay = dateTimeFormatter(dateObject, { weekday: "long" })
  const formatted = dateTimeFormatter(dateObject, { dateStyle: "long" })
  return { weekDay, date: formatted }
}

export function capitalize(str: string) {
  return str.charAt(0).toLocaleUpperCase(LOCALE_NO) + str.slice(1)
}
