import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createMessage, getMessages } from '../api/demo'

const MESSAGES_KEY = ['messages']

export function useMessages() {
  return useQuery({ queryKey: MESSAGES_KEY, queryFn: getMessages })
}

export function useCreateMessage() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: createMessage,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: MESSAGES_KEY }),
  })
}
