// Logique métier en fonctions pures (aucun appel réseau, aucun état React).
// Les mêmes règles sont appliquées côté backend (MessageRules.java).

export const MESSAGE_MAX_LENGTH = 280

export type ValidationResult = { valid: true } | { valid: false; reason: string }

export function validateMessage(content: string): ValidationResult {
  const trimmed = content.trim()
  if (trimmed.length === 0) {
    return { valid: false, reason: 'Le message ne peut pas être vide.' }
  }
  if (trimmed.length > MESSAGE_MAX_LENGTH) {
    return {
      valid: false,
      reason: `Le message dépasse ${MESSAGE_MAX_LENGTH} caractères.`,
    }
  }
  return { valid: true }
}

export function remainingCharacters(content: string): number {
  return MESSAGE_MAX_LENGTH - content.trim().length
}
