import { describe, expect, it } from 'vitest'
import { MESSAGE_MAX_LENGTH, remainingCharacters, validateMessage } from './messageRules'

describe('validateMessage', () => {
  it('refuse un message vide', () => {
    expect(validateMessage('')).toEqual({
      valid: false,
      reason: 'Le message ne peut pas être vide.',
    })
  })

  it('refuse un message composé uniquement d’espaces', () => {
    expect(validateMessage('    ').valid).toBe(false)
  })

  it('accepte un message normal', () => {
    expect(validateMessage('Bonjour Green Oasis')).toEqual({ valid: true })
  })

  it('accepte un message de longueur maximale', () => {
    expect(validateMessage('a'.repeat(MESSAGE_MAX_LENGTH)).valid).toBe(true)
  })

  it('refuse un message trop long', () => {
    expect(validateMessage('a'.repeat(MESSAGE_MAX_LENGTH + 1)).valid).toBe(false)
  })
})

describe('remainingCharacters', () => {
  it('calcule les caractères restants sans compter les espaces autour', () => {
    expect(remainingCharacters('  abc  ')).toBe(MESSAGE_MAX_LENGTH - 3)
  })
})
