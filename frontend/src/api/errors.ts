import { ApiError } from '@/api/http.ts'

const DEFAULT_MESSAGES: Record<number, string> = {
  400: 'Controleer de ingevulde gegevens',
  401: 'Je sessie is verlopen. Log in opnieuw in om verder te gaan.',
  403: 'Je hebt geen toegang tot deze actie',
  404: 'Niet gevonden'
}

export function errorMessage(error: unknown, messages: Record<number, string> = {}) : string {
  if (error instanceof ApiError) {
    return messages[error.status] ?? DEFAULT_MESSAGES[error.status] ?? 'Er is een onverwachte fout opgetreden'
  }
  return 'Er is een onverwachte fout opgetreden'
}

