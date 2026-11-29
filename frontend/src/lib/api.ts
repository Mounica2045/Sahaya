const configuredApiBase = import.meta.env.VITE_API_BASE_URL?.trim()

if (import.meta.env.PROD && !configuredApiBase) {
  throw new Error('Set VITE_API_BASE_URL to the deployed API URL before building for production.')
}

const API_BASE = (configuredApiBase || 'http://localhost:8080').replace(/\/$/, '')

export type Page<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export type Profile = {
  id: string
  fullName: string
  email: string
  role: 'ADMIN' | 'COMMUNITY_MEMBER' | 'VOLUNTEER'
  createdAt: string
}

export type AuthResult = {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: Profile
}

export type Category = { id: string; name: string; slug: string; description?: string }
export type Resource = {
  id: string
  categoryId: string
  categoryName: string
  title: string
  summary: string
  contentUrl?: string
  resourceType: 'ARTICLE' | 'VIDEO' | 'GUIDE' | 'COURSE'
  published: boolean
  createdAt: string
}
export type Scheme = {
  id: string
  name: string
  summary: string
  eligibility?: string
  category?: string
  benefits?: string
  requiredDocuments?: string
  applicationUrl?: string
  active: boolean
}
export type Survey = { id: string; title: string; description?: string; status: 'DRAFT' | 'PUBLISHED' | 'CLOSED' }
export type Question = {
  id: string
  surveyId: string
  prompt: string
  questionType: 'TEXT' | 'MULTIPLE_CHOICE' | 'YES_NO' | 'RATING'
  position: number
  options: string[]
}
export type SurveyAnswer = {
  id: string
  surveyId: string
  questionId: string
  respondentId?: string
  answer: string
  submittedAt: string
  anonymous: boolean
}
export type Program = {
  id: string
  title: string
  description: string
  location: string
  startsAt: string
  endsAt: string
}
export type Registration = {
  id: string
  programId: string
  programTitle: string
  userId: string
  userName: string
  status: 'REGISTERED' | 'CANCELLED'
  registeredAt: string
}
export type Attendance = { id: string; registrationId: string; attended: boolean; markedAt: string }
export type Feedback = {
  id: string
  programId: string
  userId: string
  rating: number
  comments?: string
  submittedAt: string
}
export type SavedResource = {
  id: string
  userId: string
  resourceId: string
  resourceTitle: string
  savedAt: string
}
export type ManagedUser = {
  id: string
  fullName: string
  email: string
  role: Profile['role']
  active: boolean
  createdAt: string
}

export class ApiError extends Error {
  readonly status: number

  constructor(message: string, status: number) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export async function api<T>(
  path: string,
  token?: string | null,
  options: RequestInit = {},
): Promise<T> {
  const headers = new Headers(options.headers)
  if (options.body && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json')
  if (token) headers.set('Authorization', `Bearer ${token}`)

  let response: Response
  try {
    response = await fetch(`${API_BASE}${path}`, { ...options, headers })
  } catch {
    throw new ApiError('Could not reach SAHAYA. Check that the backend is running and try again.', 0)
  }

  if (!response.ok) {
    let message = `Request failed (${response.status}).`
    try {
      const problem = await response.json() as { detail?: string; message?: string }
      message = problem.detail ?? problem.message ?? message
    } catch {
      // Some error responses do not include a JSON body.
    }
    throw new ApiError(message, response.status)
  }

  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export function list<T>(path: string, token?: string | null): Promise<Page<T>> {
  const separator = path.includes('?') ? '&' : '?'
  return api<Page<T>>(`${path}${separator}page=0&size=100`, token)
}

export function jsonBody(value: unknown): string {
  return JSON.stringify(value)
}
