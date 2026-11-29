import { fireEvent, render, screen, within } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'

describe('SAHAYA homepage', () => {
  beforeEach(() => {
    window.history.replaceState(null, '', '/')
    vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
  })

  it('navigates to the API-backed Learning Hub from the main menu', async () => {
    render(<App />)
    const navigation = screen.getByRole('navigation', { name: 'Main navigation' })
    fireEvent.click(within(navigation).getByRole('link', { name: 'Learning Hub' }))
    expect(await screen.findByRole('heading', { name: 'The Learning Hub' })).toBeInTheDocument()
  })

  it('presents the main introduction, all awareness topics and working section links', () => {
    render(<App />)

    expect(
      screen.getByRole('heading', {
        level: 1,
        name: 'Knowledge is the beginning of independence.',
      }),
    ).toBeInTheDocument()

    const topics = [
      "Women's Rights",
      'Education & Skills',
      'Health & Hygiene',
      'Personal Safety',
      'Financial Literacy',
      'Digital Literacy',
    ]

    for (const topic of topics) {
      expect(screen.getByRole('heading', { name: topic })).toBeInTheDocument()
    }

    const navigation = screen.getByRole('navigation', { name: 'Main navigation' })
    expect(within(navigation).getByRole('link', { name: 'About' })).toHaveAttribute('href', '#about')
    expect(within(navigation).getByRole('link', { name: 'Learning Hub' }))
      .toHaveAttribute('href', '#learning-hub')
    expect(within(navigation).getByRole('link', { name: 'Schemes' })).toHaveAttribute('href', '#schemes')
    expect(within(navigation).getByRole('link', { name: 'Community' }))
      .toHaveAttribute('href', '#community')
  })

  it('opens the working sign-in form and offers registration', () => {
    render(<App />)

    const navigation = screen.getByRole('navigation', { name: 'Main navigation' })
    fireEvent.click(within(navigation).getByRole('button', { name: 'Login' }))

    expect(screen.getByRole('dialog', { name: 'Welcome back.' })).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: 'New to SAHAYA? Create an account' }))
    expect(screen.getByRole('dialog', { name: 'Begin your journey.' })).toBeInTheDocument()
    expect(screen.getByLabelText('Full name')).toBeRequired()
  })

  it('opens the mobile navigation and closes it after a section is chosen', () => {
    render(<App />)

    const menuButton = screen.getByRole('button', { name: 'Open navigation menu' })
    fireEvent.click(menuButton)

    const mobileNavigation = screen.getByRole('navigation', { name: 'Mobile navigation' })
    expect(mobileNavigation).toHaveAttribute('data-open', 'true')

    fireEvent.click(within(mobileNavigation).getByRole('link', { name: 'About' }))
    expect(mobileNavigation).toHaveAttribute('data-open', 'false')
    expect(screen.getByRole('button', { name: 'Open navigation menu' }))
      .toHaveAttribute('aria-expanded', 'false')
  })
})
