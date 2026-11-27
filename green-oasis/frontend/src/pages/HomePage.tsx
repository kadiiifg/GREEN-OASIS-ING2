import { MessageForm } from '../components/MessageForm'
import { StatusBadge } from '../components/StatusBadge'
import { useHealth } from '../hooks/useHealth'
import { useMessages } from '../hooks/useMessages'

export function HomePage() {
  const health = useHealth()
  const messages = useMessages()

  const apiUp = health.isError ? false : health.data ? health.data.status === 'UP' : undefined
  const dbUp = health.isError ? false : health.data ? health.data.database === 'UP' : undefined

  return (
    <main className="mx-auto flex max-w-2xl flex-col gap-8 p-8">
      <header>
        <h1 className="text-3xl font-bold text-green-800">Green Oasis</h1>
        <p className="text-gray-600">Projet SIRIUS 2 — page de test de la chaîne complète</p>
      </header>

      <section className="flex flex-col gap-3 rounded-xl border border-gray-200 p-5">
        <h2 className="text-lg font-semibold">État de l’infrastructure</h2>
        <div className="flex flex-wrap gap-2">
          <StatusBadge label="Front (Nginx)" up={true} />
          <StatusBadge label="API (Spring Boot)" up={apiUp} />
          <StatusBadge label="Base PostgreSQL" up={dbUp} />
        </div>
        {health.data && (
          <p className="text-sm text-gray-500">
            Environnement : <strong>{health.data.environment}</strong> · dernière vérification :{' '}
            {new Date(health.data.timestamp).toLocaleTimeString('fr-FR')}
          </p>
        )}
        {health.isError && <p className="text-sm text-red-700">L’API ne répond pas : {health.error.message}</p>}
      </section>

      <section className="flex flex-col gap-3 rounded-xl border border-gray-200 p-5">
        <h2 className="text-lg font-semibold">Test d’écriture en base</h2>
        <MessageForm />
        {messages.isLoading && <p className="text-gray-500">Chargement…</p>}
        <ul className="flex flex-col gap-2">
          {messages.data?.map((message) => (
            <li key={message.id} className="rounded-lg bg-gray-50 p-3">
              <p>{message.content}</p>
              <p className="text-xs text-gray-500">{new Date(message.createdAt).toLocaleString('fr-FR')}</p>
            </li>
          ))}
        </ul>
        {messages.data?.length === 0 && <p className="text-gray-500">Aucun message pour l’instant.</p>}
      </section>
    </main>
  )
}
