import { apiFetch } from './client'

// Types identiques aux DTO renvoyés par le backend.
export type Health = {
  status: 'UP' | 'DOWN'
  environment: string
  database: 'UP' | 'DOWN'
  timestamp: string
}

export type Message = {
  id: number
  content: string
  createdAt: string
}

export function getHealth(): Promise<Health> {
  return apiFetch<Health>('/health')
}

export function getMessages(): Promise<Message[]> {
  return apiFetch<Message[]>('/messages')
}

export function createMessage(content: string): Promise<Message> {
  return apiFetch<Message>('/messages', {
    method: 'POST',
    body: JSON.stringify({ content }),
  })
}
