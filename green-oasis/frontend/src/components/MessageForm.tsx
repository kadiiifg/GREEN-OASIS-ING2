import { useState, type FormEvent } from 'react'
import { useCreateMessage } from '../hooks/useMessages'
import { remainingCharacters, validateMessage } from '../rules/messageRules'

export function MessageForm() {
  const [content, setContent] = useState('')
  const [error, setError] = useState<string | null>(null)
  const createMessage = useCreateMessage()

  function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const result = validateMessage(content)
    if (!result.valid) {
      setError(result.reason)
      return
    }
    setError(null)
    createMessage.mutate(content.trim(), {
      onSuccess: () => setContent(''),
      onError: (e) => setError(e.message),
    })
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-2">
      <textarea
        value={content}
        onChange={(e) => setContent(e.target.value)}
        placeholder="Écrire un message de test…"
        rows={3}
        className="rounded-lg border border-gray-300 p-3 focus:border-green-600 focus:outline-none"
      />
      <div className="flex items-center justify-between">
        <span className="text-sm text-gray-500">{remainingCharacters(content)} caractères restants</span>
        <button
          type="submit"
          disabled={createMessage.isPending}
          className="rounded-lg bg-green-700 px-4 py-2 font-medium text-white hover:bg-green-800 disabled:opacity-50"
        >
          {createMessage.isPending ? 'Envoi…' : 'Enregistrer en base'}
        </button>
      </div>
      {error && <p className="text-sm text-red-700">{error}</p>}
    </form>
  )
}
