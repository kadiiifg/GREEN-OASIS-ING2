// Client HTTP minimal : toutes les requêtes passent par /api (relatif),
// le reverse proxy Nginx les redirige vers le backend.
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

export async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`/api${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  })
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    const message = body?.message ?? `Erreur HTTP ${response.status}`
    throw new ApiError(response.status, message)
  }
  return (await response.json()) as T
}
