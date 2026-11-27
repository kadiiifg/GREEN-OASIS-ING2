type Props = {
  label: string
  up: boolean | undefined
}

export function StatusBadge({ label, up }: Props) {
  const color =
    up === undefined
      ? 'bg-gray-100 text-gray-600'
      : up
        ? 'bg-green-100 text-green-800'
        : 'bg-red-100 text-red-800'
  const text = up === undefined ? '…' : up ? 'OK' : 'KO'

  return (
    <span className={`inline-flex items-center gap-2 rounded-full px-3 py-1 text-sm font-medium ${color}`}>
      {label} : {text}
    </span>
  )
}
