import { useQuery } from '@tanstack/react-query'
import { getHealth } from '../api/demo'

export function useHealth() {
  return useQuery({
    queryKey: ['health'],
    queryFn: getHealth,
    refetchInterval: 10_000,
  })
}
