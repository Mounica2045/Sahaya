import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import type { ComponentProps } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { Platform } from './Platform'
import type { Profile } from '../lib/api'

const member: Profile = {
  id: 'member-id',
  fullName: 'Asha Rao',
  email: 'asha@example.org',
  role: 'COMMUNITY_MEMBER',
  createdAt: '2026-01-01T00:00:00Z',
}

function jsonResponse(data: unknown, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

function emptyPage(content: unknown[] = []) {
  return { content, page: 0, size: 100, totalElements: content.length, totalPages: 1, first: true, last: true }
}

function renderPage(page: ComponentProps<typeof Platform>['page'], user: Profile | null, token: string | null) {
  return render(<Platform page={page} user={user} token={token} onSignIn={vi.fn()} onNavigate={vi.fn()} />)
}

describe('SAHAYA modules', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('shows the signed-in dashboard gate instead of inventing progress', () => {
    renderPage('dashboard', null, null)
    expect(screen.getByRole('heading', { name: 'Sign in to continue' })).toBeInTheDocument()
  })

  it('loads real Learning Hub resources, filters them and records completed learning', async () => {
    const fetchMock = vi.mocked(fetch)
    fetchMock.mockImplementation(async (input, init) => {
      const url = String(input)
      if (url.includes('/api/learning-categories')) return jsonResponse(emptyPage([
        { id: 'cat-rights', name: "Women's Rights", slug: 'womens-rights' },
      ]))
      if (url.includes('/api/learning-resources')) return jsonResponse(emptyPage([
        { id: 'resource-1', categoryId: 'cat-rights', categoryName: "Women's Rights", title: 'Know your rights',
          summary: 'A guide to available rights.', resourceType: 'GUIDE', published: true },
        { id: 'resource-2', categoryId: 'cat-rights', categoryName: "Women's Rights", title: 'Draft resource',
          summary: 'Not public.', resourceType: 'ARTICLE', published: false },
      ]))
      if (url.includes('/api/learning-progress') && init?.method === 'POST') return jsonResponse({})
      if (url.includes('/api/learning-progress')) return jsonResponse([])
      if (url.includes('/api/saved-resources')) return jsonResponse(emptyPage())
      return jsonResponse({}, 404)
    })

    renderPage('learning', member, 'test-token')
    expect(await screen.findByRole('heading', { name: 'Know your rights' })).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Draft resource' })).not.toBeInTheDocument()

    fireEvent.change(screen.getByRole('textbox', { name: 'Search resources' }), { target: { value: 'no match' } })
    expect(screen.getByText('No published resources match this search yet.')).toBeInTheDocument()
    fireEvent.change(screen.getByRole('textbox', { name: 'Search resources' }), { target: { value: '' } })
    fireEvent.click(await screen.findByRole('button', { name: 'Mark complete' }))

    await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/api/learning-progress'),
      expect.objectContaining({ method: 'POST' }),
    ))
  })

  it('filters the government directory by real category and search text', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse(emptyPage([
      { id: 'scheme-1', name: 'Education support', category: 'Education', summary: 'Support for learning',
        eligibility: 'As defined by the official scheme', benefits: 'Education benefit',
        requiredDocuments: 'Identity proof', applicationUrl: 'https://example.org/apply', active: true },
      { id: 'scheme-2', name: 'Health support', category: 'Health', summary: 'Healthcare programme', active: true },
    ])))
    renderPage('schemes', null, null)

    expect(await screen.findByRole('heading', { name: 'Education support' })).toBeInTheDocument()
    expect(screen.getByText('Identity proof')).toBeInTheDocument()
    fireEvent.change(screen.getByRole('combobox', { name: 'Filter by scheme category' }), { target: { value: 'Health' } })
    expect(screen.getByRole('heading', { name: 'Health support' })).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Education support' })).not.toBeInTheDocument()
  })

  it('submits anonymous multiple-choice survey answers to the API', async () => {
    const fetchMock = vi.mocked(fetch)
    fetchMock.mockImplementation(async (input, init) => {
      const url = String(input)
      if (url.includes('/api/surveys/')) return jsonResponse(emptyPage([
        { id: 'question-1', surveyId: 'survey-1', prompt: 'Which topic matters most?',
          questionType: 'MULTIPLE_CHOICE', position: 1, options: ['Safety', 'Learning'] },
      ]))
      if (url.includes('/api/surveys?')) return jsonResponse(emptyPage([
        { id: 'survey-1', title: 'Community priorities', description: 'Share your view.', status: 'PUBLISHED' },
      ]))
      if (url.includes('/api/community-programs')) return jsonResponse(emptyPage())
      if (url.includes('/api/program-registrations')) return jsonResponse(emptyPage())
      if (url.includes('/api/survey-responses') && init?.method === 'POST') return jsonResponse({}, 201)
      return jsonResponse({}, 404)
    })

    renderPage('community-hub', null, null)
    fireEvent.change(await screen.findByRole('combobox', { name: 'Choose a survey' }), {
      target: { value: 'survey-1' },
    })
    fireEvent.change(await screen.findByRole('combobox', { name: 'Which topic matters most?' }), {
      target: { value: 'Safety' },
    })
    fireEvent.click(screen.getByRole('checkbox', { name: 'Submit this survey anonymously' }))
    fireEvent.click(screen.getByRole('button', { name: 'Submit survey' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Your responses were submitted.')
    await waitFor(() => {
      const call = fetchMock.mock.calls.find(([input]) => String(input).includes('/api/survey-responses'))
      expect(call).toBeDefined()
      expect(JSON.parse(String(call?.[1]?.body))).toMatchObject({
        surveyId: 'survey-1', questionId: 'question-1', answer: 'Safety', anonymous: true,
      })
    })
  })

  it('registers for a programme and submits validated feedback', async () => {
    const fetchMock = vi.mocked(fetch)
    const program = {
      id: 'program-1', title: 'Community workshop', description: 'A practical workshop',
      location: 'Community hall', startsAt: new Date(Date.now() + 86400000).toISOString(),
      endsAt: new Date(Date.now() + 90000000).toISOString(),
    }
    fetchMock.mockImplementation(async (input, init) => {
      const url = String(input)
      if (url.includes('/api/surveys')) return jsonResponse(emptyPage())
      if (url.includes('/api/community-programs')) return jsonResponse(emptyPage([program]))
      if (url.includes('/api/program-registrations') && init?.method === 'POST') return jsonResponse({}, 201)
      if (url.includes('/api/program-registrations')) return jsonResponse(emptyPage())
      if (url.includes('/api/feedback') && init?.method === 'POST') return jsonResponse({}, 201)
      return jsonResponse({}, 404)
    })

    renderPage('community-hub', member, 'member-token')
    fireEvent.click(await screen.findByRole('button', { name: 'Join' }))
    await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/api/program-registrations'),
      expect.objectContaining({ method: 'POST' }),
    ))

    fireEvent.change(screen.getByRole('combobox', { name: 'Programme' }), { target: { value: 'program-1' } })
    fireEvent.change(screen.getByRole('combobox', { name: 'Rating' }), { target: { value: '5' } })
    fireEvent.change(screen.getByRole('textbox', { name: 'Suggestion or comment' }), { target: { value: 'Helpful session' } })
    fireEvent.click(screen.getByRole('button', { name: 'Send feedback' }))
    expect(await screen.findByText('Thank you. Your feedback has been recorded.')).toBeInTheDocument()
    const feedbackRequest = fetchMock.mock.calls.find(([input]) => String(input).includes('/api/feedback'))
    expect(JSON.parse(String(feedbackRequest?.[1]?.body))).toMatchObject({
      programId: 'program-1', rating: 5, comments: 'Helpful session',
    })
  })

  it('lets volunteers mark attendance for registered participants', async () => {
    const volunteer: Profile = { ...member, role: 'VOLUNTEER' }
    const fetchMock = vi.mocked(fetch)
    fetchMock.mockImplementation(async (input, init) => {
      const url = String(input)
      if (url.includes('/api/surveys')) return jsonResponse(emptyPage())
      if (url.includes('/api/community-programs')) return jsonResponse(emptyPage())
      if (url.includes('/api/program-registrations')) return jsonResponse(emptyPage([
        { id: 'registration-1', programId: 'program-1', programTitle: 'Community workshop',
          userId: 'member-id', userName: 'Asha Rao', status: 'REGISTERED', registeredAt: '2026-01-01T00:00:00Z' },
      ]))
      if (url.includes('/api/attendance') && init?.method === 'POST') return jsonResponse({}, 201)
      if (url.includes('/api/attendance')) return jsonResponse(emptyPage())
      return jsonResponse({}, 404)
    })
    renderPage('community-hub', volunteer, 'volunteer-token')

    fireEvent.click(await screen.findByRole('button', { name: 'Mark present' }))
    await waitFor(() => {
      const attendanceRequest = fetchMock.mock.calls.find(([input]) => String(input).includes('/api/attendance') && !String(input).includes('?'))
      expect(attendanceRequest).toBeDefined()
      expect(JSON.parse(String(attendanceRequest?.[1]?.body))).toEqual({
        registrationId: 'registration-1', attended: true,
      })
    })
  })

  it('does not expose administrator actions to a community member', () => {
    const { container } = renderPage('admin', member, 'member-token')
    expect(within(container).getByText('Administrator access is required for this page.')).toBeInTheDocument()
  })
})
