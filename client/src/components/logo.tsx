export function Logo() {
  const alt = "OmnomGPT"

  return (
    <>
      <img
        src="/omnom-logo-light.svg"
        alt={alt}
        className="h-7 w-auto dark:hidden"
      />
      <img
        src="/omnom-logo-dark.svg"
        alt={alt}
        className="hidden h-7 w-auto dark:block"
      />
    </>
  )
}
