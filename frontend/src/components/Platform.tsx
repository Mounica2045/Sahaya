import { useEffect, useMemo, useState, type FormEvent, type ReactNode } from 'react'
import {
  ArrowUpRight, BookOpenCheck, CalendarDays, Check, CircleHelp, ExternalLink,
  Heart, Landmark, LoaderCircle, LockKeyhole, MessageSquareText, Search,
  ShieldCheck, Sparkles, Users,
} from 'lucide-react'
import {
  api, jsonBody, list, type Category, type Feedback, type ManagedUser, type Page,
  type Attendance, type Profile, type Program, type Question, type Registration, type Resource,
  type SavedResource, type Scheme, type Survey, type SurveyAnswer,
} from '../lib/api'

type Props = {
  page: 'dashboard' | 'learning' | 'schemes' | 'community-hub' | 'admin'
  user: Profile | null
  token: string | null
  onSignIn: () => void
  onNavigate: (page: string) => void
}

type Remote<T> = {
  data: T | null
  loading: boolean
  error: string
  reload: () => void
}

function useRemote<T>(loader: () => Promise<T>, dependencies: unknown[]): Remote<T> {
  const [data, setData] = useState<T | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)
  const reload = () => {
    setLoading(true)
    setError('')
    setRevision((value) => value + 1)
  }

  useEffect(() => {
    let active = true
    loader().then((result) => {
      if (active) setData(result)
    }).catch((reason: unknown) => {
      if (active) setError(reason instanceof Error ? reason.message : 'Could not load this information.')
    }).finally(() => {
      if (active) setLoading(false)
    })
    return () => { active = false }
  // Callers supply the values used by the loader so requests refresh when identity changes.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...dependencies, revision])

  return { data, loading, error, reload }
}

function pageContent<T>(page: Page<T> | null): T[] {
  return page?.content ?? []
}

function emptyPage<T>(): Page<T> {
  return { content: [], page: 0, size: 100, totalElements: 0, totalPages: 0, first: true, last: true }
}

function PageTitle({ eyebrow, title, copy, icon: Icon }: {
  eyebrow: string
  title: string
  copy: string
  icon: typeof BookOpenCheck
}) {
  return (
    <div className="platform-title">
      <span className="platform-title-icon"><Icon aria-hidden="true" /></span>
      <div>
        <span className="eyebrow">{eyebrow}</span>
        <h1 className="section-title">{title}</h1>
        <p className="section-copy">{copy}</p>
      </div>
    </div>
  )
}

function LoadState({ loading, error, empty, retry }: {
  loading?: boolean
  error?: string
  empty?: string
  retry?: () => void
}) {
  if (loading) return <div className="state-card" role="status"><LoaderCircle className="spin" /> Loading SAHAYA data…</div>
  if (error) return (
    <div className="state-card state-card--error" role="alert">
      <p>{error}</p>
      {retry && <button className="button button--outline" onClick={retry} type="button">Try again</button>}
    </div>
  )
  if (empty) return <div className="state-card">{empty}</div>
  return null
}

function SignInGate({ onSignIn }: { onSignIn: () => void }) {
  return (
    <div className="signin-gate">
      <LockKeyhole aria-hidden="true" />
      <h2>Sign in to continue</h2>
      <p>Your private dashboard and community participation are available to registered SAHAYA members.</p>
      <button className="button button--primary" onClick={onSignIn} type="button">Sign in or create an account</button>
    </div>
  )
}

function Dashboard({ user, token, onSignIn, onNavigate }: Props) {
  const [now] = useState(() => Date.now())
  const remote = useRemote(async () => {
    if (!token) return null
    const [resources, saved, programs, registrations, progress] = await Promise.all([
      list<Resource>('/api/learning-resources', token),
      list<SavedResource>('/api/saved-resources', token),
      list<Program>('/api/community-programs', token),
      list<Registration>('/api/program-registrations', token),
      api<{ resourceId: string; resourceTitle: string; completedAt: string }[]>('/api/learning-progress', token),
    ])
    return { resources: pageContent(resources).filter((item) => item.published), saved: pageContent(saved),
      programs: pageContent(programs), registrations: pageContent(registrations), progress }
  }, [token])

  if (!user || !token) return <SignInGate onSignIn={onSignIn} />
  const details = remote.data
  const upcoming = details?.registrations.filter((registration) => registration.status === 'REGISTERED')
    .map((registration) => ({
      registration,
      program: details.programs.find((program) => program.id === registration.programId),
    }))
    .filter((entry) => entry.program && new Date(entry.program.startsAt).getTime() >= now) ?? []

  return (
    <section className="platform-page container">
      <PageTitle eyebrow="Your SAHAYA space" title={`Welcome, ${user.fullName.split(' ')[0]}.`}
        copy="A personal view of the learning you have completed, resources you have saved and sessions you have joined."
        icon={Sparkles} />
      <LoadState loading={remote.loading} error={remote.error} retry={remote.reload} />
      {details && (
        <>
          <div className="metric-grid">
            <Metric icon={BookOpenCheck} label="Learning completed" value={details.progress.length} />
            <Metric icon={Heart} label="Saved resources" value={details.saved.length} />
            <Metric icon={CalendarDays} label="Upcoming sessions" value={upcoming.length} />
          </div>
          <div className="platform-columns">
            <section className="platform-card">
              <div className="card-heading"><h2>Continue learning</h2><button className="text-button" onClick={() => onNavigate('learning')} type="button">Explore hub <ArrowUpRight /></button></div>
              {details.progress.length === 0
                ? <p className="muted-copy">Your completed resources will appear here when you mark a lesson as finished.</p>
                : <ul className="simple-list">{details.progress.slice(0, 5).map((item) =>
                  <li key={item.resourceId}><Check /> <span>{item.resourceTitle}</span></li>)}</ul>}
            </section>
            <section className="platform-card">
              <div className="card-heading"><h2>Saved for later</h2><button className="text-button" onClick={() => onNavigate('learning')} type="button">Browse resources <ArrowUpRight /></button></div>
              {details.saved.length === 0
                ? <p className="muted-copy">Resources you save from the Learning Hub will be collected here.</p>
                : <ul className="simple-list">{details.saved.slice(0, 5).map((item) =>
                  <li key={item.id}><Heart /> <span>{item.resourceTitle}</span></li>)}</ul>}
            </section>
            <section className="platform-card">
              <div className="card-heading"><h2>Your upcoming sessions</h2><button className="text-button" onClick={() => onNavigate('community-hub')} type="button">Find a programme <ArrowUpRight /></button></div>
              {upcoming.length === 0
                ? <p className="muted-copy">You have no upcoming programme registrations.</p>
                : <ul className="simple-list">{upcoming.map(({ registration, program }) => program && (
                  <li key={registration.id}><CalendarDays />
                    <span><strong>{program.title}</strong><small>{new Date(program.startsAt).toLocaleString()} · {program.location}</small></span>
                  </li>
                ))}</ul>}
            </section>
            <section className="platform-card">
              <div className="card-heading"><h2>Recent activity</h2><ShieldCheck /></div>
              <p className="muted-copy">Your latest completed learning resources are shown in “Continue learning”. Other activity is not currently recorded by the connected API.</p>
            </section>
          </div>
        </>
      )}
    </section>
  )
}

function Metric({ icon: Icon, label, value }: { icon: typeof BookOpenCheck; label: string; value: number }) {
  return <article className="metric-card"><Icon aria-hidden="true" /><span>{label}</span><strong>{value}</strong></article>
}

function LearningHub({ token, onSignIn }: Props) {
  const [category, setCategory] = useState('')
  const [search, setSearch] = useState('')
  const remote = useRemote(async () => {
    const [categories, resources, progress, saved] = await Promise.all([
      list<Category>('/api/learning-categories'),
      list<Resource>('/api/learning-resources'),
      token ? api<{ resourceId: string; resourceTitle: string; completedAt: string }[]>('/api/learning-progress', token) : Promise.resolve([]),
      token ? list<SavedResource>('/api/saved-resources', token) : Promise.resolve(emptyPage<SavedResource>()),
    ])
    return {
      categories: pageContent(categories),
      resources: pageContent(resources).filter((item) => item.published),
      progress,
      saved: pageContent(saved),
    }
  }, [token])
  const [actionError, setActionError] = useState('')
  const [actionBusy, setActionBusy] = useState('')

  const resources = useMemo(() => (remote.data?.resources ?? []).filter((resource) => {
    const matchesCategory = !category || resource.categoryId === category
    const matchesSearch = `${resource.title} ${resource.summary} ${resource.categoryName}`
      .toLowerCase().includes(search.toLowerCase())
    return matchesCategory && matchesSearch
  }), [category, remote.data?.resources, search])

  async function complete(resourceId: string) {
    if (!token) return onSignIn()
    setActionBusy(resourceId)
    setActionError('')
    try {
      await api('/api/learning-progress', token, { method: 'POST', body: jsonBody({ resourceId }) })
      remote.reload()
    } catch (reason) {
      setActionError(reason instanceof Error ? reason.message : 'Unable to save learning progress.')
    } finally {
      setActionBusy('')
    }
  }

  async function toggleSaved(resourceId: string) {
    if (!token) return onSignIn()
    const saved = remote.data?.saved.find((item) => item.resourceId === resourceId)
    setActionBusy(resourceId)
    setActionError('')
    try {
      if (saved) await api(`/api/saved-resources/${saved.id}`, token, { method: 'DELETE' })
      else await api('/api/saved-resources', token, { method: 'POST', body: jsonBody({ resourceId }) })
      remote.reload()
    } catch (reason) {
      setActionError(reason instanceof Error ? reason.message : 'Unable to update saved resources.')
    } finally {
      setActionBusy('')
    }
  }

  return (
    <section className="platform-page container" id="learning-hub">
      <PageTitle eyebrow="Knowledge for the journey" title="The Learning Hub"
        copy="Explore practical, published resources from SAHAYA. Save the ones you want to revisit and mark lessons complete as you go."
        icon={BookOpenCheck} />
      <LoadState loading={remote.loading} error={remote.error} retry={remote.reload} />
      {remote.data && (
        <>
          <div className="platform-toolbar">
            <label className="search-field"><Search /><span className="sr-only">Search resources</span>
              <input onChange={(event) => setSearch(event.target.value)} placeholder="Search resources" value={search} />
            </label>
            <select aria-label="Filter by learning category" onChange={(event) => setCategory(event.target.value)} value={category}>
              <option value="">All categories</option>
              {remote.data.categories.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
            </select>
            <span className="result-count">{resources.length} published {resources.length === 1 ? 'resource' : 'resources'}</span>
          </div>
          {remote.data.categories.length > 0 && (
            <div className="category-pills" aria-label="Learning categories">
              <button className={!category ? 'selected' : ''} onClick={() => setCategory('')} type="button">All topics</button>
              {remote.data.categories.map((item) => (
                <button className={category === item.id ? 'selected' : ''} key={item.id}
                  onClick={() => setCategory(category === item.id ? '' : item.id)} type="button">{item.name}</button>
              ))}
            </div>
          )}
          {actionError && <p className="form-error" role="alert">{actionError}</p>}
          {resources.length === 0 ? <div className="state-card">No published resources match this search yet.</div> : (
            <div className="platform-resource-grid">
              {resources.map((resource) => {
                const done = remote.data?.progress.some((item) => item.resourceId === resource.id) ?? false
                const saved = remote.data?.saved.some((item) => item.resourceId === resource.id) ?? false
                return (
                  <article className="platform-card resource-tile" key={resource.id}>
                    <div className="resource-topline"><span className="resource-type">{resource.categoryName}</span><span>{resource.resourceType.toLowerCase()}</span></div>
                    <h2>{resource.title}</h2><p>{resource.summary}</p>
                    <div className="tile-actions">
                      {resource.contentUrl && <a className="text-link" href={resource.contentUrl} rel="noreferrer" target="_blank">Open resource <ExternalLink /></a>}
                      <button className="icon-action" aria-label={saved ? 'Remove saved resource' : 'Save resource'}
                        disabled={actionBusy === resource.id} onClick={() => void toggleSaved(resource.id)} type="button"><Heart fill={saved ? 'currentColor' : 'none'} /></button>
                      <button className="button button--outline" disabled={done || actionBusy === resource.id}
                        onClick={() => void complete(resource.id)} type="button">{done ? 'Completed' : actionBusy === resource.id ? 'Saving…' : 'Mark complete'}</button>
                    </div>
                  </article>
                )
              })}
            </div>
          )}
          <div className="capability-note"><CircleHelp /><span>Quiz questions and scored learning checks are not part of the current Learning API. Community surveys are available in the Community Hub.</span></div>
        </>
      )}
    </section>
  )
}

function SchemesDirectory({ token, onSignIn }: Props) {
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('')
  const remote = useRemote(() => list<Scheme>('/api/government-schemes'), [token])
  const schemes = useMemo(() => (remote.data?.content ?? []).filter((scheme) => {
    const categoryMatches = !category || (scheme.category || 'Other') === category
    return scheme.active && categoryMatches &&
      `${scheme.name} ${scheme.summary} ${scheme.eligibility ?? ''} ${scheme.benefits ?? ''}`
        .toLowerCase().includes(search.toLowerCase())
  }), [category, remote.data, search])
  const categories = [...new Set((remote.data?.content ?? []).filter((scheme) => scheme.active)
    .map((scheme) => scheme.category || 'Other'))].sort()

  return (
    <section className="platform-page container">
      <PageTitle eyebrow="Know your opportunities" title="Government schemes"
        copy="Search the scheme directory maintained by SAHAYA administrators. Always verify current details on the official application website."
        icon={Landmark} />
      <LoadState loading={remote.loading} error={remote.error} retry={remote.reload} />
      {remote.data && (
        <>
          <div className="platform-toolbar">
            <label className="search-field"><Search /><span className="sr-only">Search schemes</span>
              <input onChange={(event) => setSearch(event.target.value)} placeholder="Search by name, eligibility or benefit" value={search} />
            </label>
            <select aria-label="Filter by scheme category" onChange={(event) => setCategory(event.target.value)} value={category}>
              <option value="">All categories</option>
              {categories.map((item) => <option key={item} value={item}>{item}</option>)}
            </select>
          </div>
          {schemes.length === 0 ? <div className="state-card">No active schemes match the current filters.</div> : (
            <div className="platform-resource-grid">
              {schemes.map((scheme) => (
                <article className="platform-card scheme-tile" key={scheme.id}>
                  <div className="resource-topline"><span className="resource-type">{scheme.category || 'Other'}</span><Landmark /></div>
                  <h2>{scheme.name}</h2><p>{scheme.summary}</p>
                  {scheme.eligibility && <p><strong>Eligibility</strong><br />{scheme.eligibility}</p>}
                  {scheme.benefits && <p><strong>Benefits</strong><br />{scheme.benefits}</p>}
                  {scheme.requiredDocuments && <div><strong>Required documents</strong><ul className="document-list">{scheme.requiredDocuments.split(/\r?\n/).filter(Boolean).map((document) => <li key={document}>{document}</li>)}</ul></div>}
                  <div className="tile-actions">
                    {scheme.applicationUrl
                      ? <a className="button button--primary" href={scheme.applicationUrl} rel="noreferrer" target="_blank">Official application <ArrowUpRight /></a>
                      : <span className="muted-copy">Application link not provided.</span>}
                  </div>
                </article>
              ))}
            </div>
          )}
          <p className="official-note"><ExternalLink /> Scheme information is supplied by SAHAYA admins. Confirm eligibility and application requirements with the linked official source.</p>
        </>
      )}
      {!token && <p className="capability-note"><LockKeyhole /> Sign in to bookmark schemes and participate in community services. <button className="text-button" onClick={onSignIn} type="button">Sign in</button></p>}
    </section>
  )
}

function CommunityHub({ user, token, onSignIn }: Props) {
  const surveys = useRemote(() => list<Survey>('/api/surveys', token), [token])
  const programs = useRemote(() => list<Program>('/api/community-programs'), [token])
  const registrations = useRemote(() => token ? list<Registration>('/api/program-registrations', token) : Promise.resolve(emptyPage<Registration>()), [token])
  const canTakeAttendance = user?.role === 'ADMIN' || user?.role === 'VOLUNTEER'
  const attendance = useRemote(() => token && canTakeAttendance
    ? list<Attendance>('/api/attendance', token)
    : Promise.resolve(emptyPage<Attendance>()), [token, canTakeAttendance])
  const [selectedSurvey, setSelectedSurvey] = useState('')
  const questions = useRemote(() => selectedSurvey
    ? list<Question>(`/api/surveys/${selectedSurvey}/questions`, token)
    : Promise.resolve(emptyPage<Question>()), [selectedSurvey, token])
  const [answers, setAnswers] = useState<Record<string, string>>({})
  const [anonymous, setAnonymous] = useState(false)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submitSurvey(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selectedSurvey) return
    if (!user && !anonymous) {
      setError('Sign in for an identified response, or select anonymous submission.')
      return
    }
    setBusy(true); setError(''); setNotice('')
    try {
      for (const question of pageContent(questions.data)) {
        await api('/api/survey-responses', token, {
          method: 'POST',
          body: jsonBody({ surveyId: selectedSurvey, questionId: question.id, answer: answers[question.id], anonymous }),
        })
      }
      setNotice('Your responses were submitted.')
      setAnswers({})
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to submit your survey response.')
    } finally {
      setBusy(false)
    }
  }

  async function register(programId: string) {
    if (!token) return onSignIn()
    setError(''); setNotice('')
    try {
      await api('/api/program-registrations', token, { method: 'POST', body: jsonBody({ programId }) })
      setNotice('You are registered for this programme.')
      registrations.reload()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to register for this programme.')
    }
  }

  async function markAttendance(registrationId: string, attended: boolean) {
    if (!token) return onSignIn()
    const record = attendance.data?.content.find((item) => item.registrationId === registrationId)
    setError(''); setNotice('')
    try {
      await api(record ? `/api/attendance/${record.id}` : '/api/attendance', token, {
        method: record ? 'PUT' : 'POST',
        body: jsonBody({ registrationId, attended }),
      })
      setNotice('Attendance has been recorded.')
      attendance.reload()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to record attendance.')
    }
  }

  async function sendFeedback(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!token) return onSignIn()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    setError(''); setNotice('')
    try {
      await api('/api/feedback', token, { method: 'POST', body: jsonBody({
        programId: form.get('programId'), rating: Number(form.get('rating')), comments: form.get('comments'),
      }) })
      setNotice('Thank you. Your feedback has been recorded.')
      formElement.reset()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to submit feedback.')
    }
  }

  const registeredIds = new Set((registrations.data?.content ?? [])
    .filter((registration) => registration.status === 'REGISTERED').map((registration) => registration.programId))
  const upcomingPrograms = (programs.data?.content ?? []).filter((program) => new Date(program.endsAt) >= new Date())
  const activeSurveys = (surveys.data?.content ?? []).filter((survey) => survey.status === 'PUBLISHED')

  return (
    <section className="platform-page container">
      <PageTitle eyebrow="Community & connection" title="Your community, your voice"
        copy="Take part in published community surveys, join local programmes and share feedback with the SAHAYA team."
        icon={Users} />
      {(surveys.error || programs.error || registrations.error) && <div className="state-card state-card--error" role="alert">{surveys.error || programs.error || registrations.error}</div>}
      {error && <p className="form-error" role="alert">{error}</p>}
      {notice && <p className="success-message" role="status">{notice}</p>}
      <div className="platform-columns">
        <section className="platform-card">
          <div className="card-heading"><h2>Community surveys</h2><MessageSquareText /></div>
          <LoadState loading={surveys.loading} error={surveys.error} retry={surveys.reload}
            empty={activeSurveys.length === 0 ? 'There are no published community surveys right now.' : undefined} />
          {activeSurveys.length > 0 && (
            <>
              <label className="field-label">Choose a survey
                <select onChange={(event) => { setSelectedSurvey(event.target.value); setAnswers({}); setNotice('') }} value={selectedSurvey}>
                  <option value="">Select a published survey</option>
                  {activeSurveys.map((survey) => <option key={survey.id} value={survey.id}>{survey.title}</option>)}
                </select>
              </label>
              {selectedSurvey && (
                <LoadState loading={questions.loading} error={questions.error} retry={questions.reload}
                  empty={questions.data?.content.length === 0 ? 'This survey has no questions yet.' : undefined} />
              )}
              {selectedSurvey && questions.data && questions.data.content.length > 0 && (
                <form className="stack-form survey-form" onSubmit={(event) => void submitSurvey(event)}>
                  <p>{activeSurveys.find((survey) => survey.id === selectedSurvey)?.description}</p>
                  {questions.data.content.map((question) => (
                    <label className="field-label" key={question.id}>{question.prompt}
                      {question.questionType === 'MULTIPLE_CHOICE' ? (
                        <select onChange={(event) => setAnswers({ ...answers, [question.id]: event.target.value })} required value={answers[question.id] ?? ''}>
                          <option value="">Choose one</option>
                          {(question.options ?? []).map((option) => <option key={option} value={option}>{option}</option>)}
                        </select>
                      ) : question.questionType === 'YES_NO' ? (
                        <select onChange={(event) => setAnswers({ ...answers, [question.id]: event.target.value })} required value={answers[question.id] ?? ''}>
                          <option value="">Select an answer</option><option>Yes</option><option>No</option>
                        </select>
                      ) : question.questionType === 'RATING' ? (
                        <select onChange={(event) => setAnswers({ ...answers, [question.id]: event.target.value })} required value={answers[question.id] ?? ''}>
                          <option value="">Choose a rating</option>{[1, 2, 3, 4, 5].map((rating) => <option key={rating}>{rating}</option>)}
                        </select>
                      ) : <textarea maxLength={5000} onChange={(event) => setAnswers({ ...answers, [question.id]: event.target.value })} required value={answers[question.id] ?? ''} />}
                    </label>
                  ))}
                  <label className="checkbox-row"><input checked={anonymous} onChange={(event) => setAnonymous(event.target.checked)} type="checkbox" /> Submit this survey anonymously</label>
                  <button className="button button--primary" disabled={busy} type="submit">{busy ? 'Submitting…' : 'Submit survey'}</button>
                </form>
              )}
            </>
          )}
        </section>
        <section className="platform-card">
          <div className="card-heading"><h2>Upcoming programmes</h2><CalendarDays /></div>
          <LoadState loading={programs.loading} error={programs.error} retry={programs.reload}
            empty={upcomingPrograms.length === 0 ? 'No upcoming programmes are listed yet.' : undefined} />
          <div className="program-list">
            {upcomingPrograms.map((program) => (
              <article className="program-item" key={program.id}>
                <span className="program-date">{new Date(program.startsAt).toLocaleDateString(undefined, { month: 'short', day: 'numeric' })}</span>
                <div><h3>{program.title}</h3><p>{program.description}</p><small>{new Date(program.startsAt).toLocaleString()} · {program.location}</small></div>
                <button className="button button--outline" disabled={registeredIds.has(program.id)}
                  onClick={() => void register(program.id)} type="button">{registeredIds.has(program.id) ? 'Registered' : 'Join'}</button>
              </article>
            ))}
          </div>
        </section>
      </div>
      {canTakeAttendance && (
        <section className="platform-card attendance-card">
          <div className="card-heading"><h2>Attendance register</h2><Check /></div>
          <LoadState loading={attendance.loading} error={attendance.error} retry={attendance.reload}
            empty={(registrations.data?.content.length ?? 0) === 0 ? 'There are no programme registrations to take attendance for.' : undefined} />
          {registrations.data?.content.filter((registration) => registration.status === 'REGISTERED').map((registration) => {
            const record = attendance.data?.content.find((item) => item.registrationId === registration.id)
            return (
              <div className="attendance-row" key={registration.id}>
                <span><strong>{registration.userName}</strong><small>{registration.programTitle}</small></span>
                <span>{record ? (record.attended ? 'Present' : 'Absent') : 'Not marked'}</span>
                <button className="button button--outline" onClick={() => void markAttendance(registration.id, true)} type="button">
                  {record?.attended ? 'Present' : 'Mark present'}
                </button>
                <button className="text-button" onClick={() => void markAttendance(registration.id, false)} type="button">Mark absent</button>
              </div>
            )
          })}
        </section>
      )}
      <section className="platform-card feedback-card">
        <div className="card-heading"><h2>Share programme feedback</h2><MessageSquareText /></div>
        <form className="feedback-form" onSubmit={(event) => void sendFeedback(event)}>
          <label className="field-label">Programme
            <select name="programId" required>
              <option value="">Choose a programme</option>
              {(programs.data?.content ?? []).map((program) => <option key={program.id} value={program.id}>{program.title}</option>)}
            </select>
          </label>
          <label className="field-label">Rating
            <select name="rating" required><option value="">Rate 1–5</option>{[1, 2, 3, 4, 5].map((rating) => <option key={rating} value={rating}>{rating} / 5</option>)}</select>
          </label>
          <label className="field-label feedback-comment">Suggestion or comment
            <textarea maxLength={2000} name="comments" placeholder="Share what went well or what could improve." />
          </label>
          <button className="button button--primary" type="submit">Send feedback</button>
        </form>
        {!user && <p className="muted-copy">Sign in to register for a programme or leave feedback. Anonymous survey responses are also available.</p>}
      </section>
    </section>
  )
}

type AdminData = {
  users: ManagedUser[]
  categories: Category[]
  resources: Resource[]
  schemes: Scheme[]
  surveys: Survey[]
  programs: Program[]
  feedback: Feedback[]
}

function AdminDashboard({ user, token, onSignIn }: Props) {
  const remote = useRemote(async () => {
    if (!token) return null
    const [users, categories, resources, schemes, surveys, programs, feedback] = await Promise.all([
      list<ManagedUser>('/api/users', token), list<Category>('/api/learning-categories', token),
      list<Resource>('/api/learning-resources', token), list<Scheme>('/api/government-schemes', token),
      list<Survey>('/api/surveys', token), list<Program>('/api/community-programs', token),
      list<Feedback>('/api/feedback', token),
    ])
    return {
      users: pageContent(users), categories: pageContent(categories), resources: pageContent(resources),
      schemes: pageContent(schemes), surveys: pageContent(surveys), programs: pageContent(programs),
      feedback: pageContent(feedback),
    } satisfies AdminData
  }, [token])
  const [tab, setTab] = useState('overview')
  const [selectedSurvey, setSelectedSurvey] = useState('')
  const [answers, setAnswers] = useState<SurveyAnswer[]>([])
  const [answersError, setAnswersError] = useState('')
  const [mutationError, setMutationError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!selectedSurvey || !token) return
    let active = true
    list<SurveyAnswer>(`/api/surveys/${selectedSurvey}/responses`, token)
      .then((response) => { if (active) setAnswers(response.content) })
      .catch((reason: unknown) => { if (active) setAnswersError(reason instanceof Error ? reason.message : 'Unable to load survey results.') })
    return () => { active = false }
  }, [selectedSurvey, token])

  function chooseSurvey(id: string) {
    setSelectedSurvey(id)
    setAnswers([])
    setAnswersError('')
  }

  if (!user || !token) return <SignInGate onSignIn={onSignIn} />
  if (user.role !== 'ADMIN') return <div className="platform-page container"><div className="state-card state-card--error"><ShieldCheck /> Administrator access is required for this page.</div></div>

  async function mutate<T>(path: string, method: string, value?: unknown) {
    if (!token) return
    setBusy(true); setMutationError('')
    try {
      await api<T>(path, token, { method, ...(value === undefined ? {} : { body: jsonBody(value) }) })
      remote.reload()
    } catch (reason) {
      setMutationError(reason instanceof Error ? reason.message : 'The change could not be saved.')
    } finally {
      setBusy(false)
    }
  }

  const data = remote.data
  const avgRating = data?.feedback.length
    ? (data.feedback.reduce((total, item) => total + item.rating, 0) / data.feedback.length).toFixed(1)
    : '—'
  const tabs = [
    ['overview', 'Overview'], ['users', 'Users'], ['learning', 'Learning'],
    ['schemes', 'Schemes'], ['surveys', 'Surveys'], ['programs', 'Programmes'], ['feedback', 'Feedback'],
  ]

  return (
    <section className="platform-page container">
      <PageTitle eyebrow="Administration" title="SAHAYA operations"
        copy="Manage the live directory and review activity recorded by the platform APIs."
        icon={ShieldCheck} />
      <div className="admin-tabs" role="tablist" aria-label="Admin modules">
        {tabs.map(([value, label]) => <button aria-selected={tab === value} className={tab === value ? 'selected' : ''}
          key={value} onClick={() => setTab(value)} role="tab" type="button">{label}</button>)}
      </div>
      <LoadState loading={remote.loading} error={remote.error} retry={remote.reload} />
      {mutationError && <p className="form-error" role="alert">{mutationError}</p>}
      {data && tab === 'overview' && (
        <>
          <div className="metric-grid">
            <Metric icon={Users} label="Users" value={data.users.length} />
            <Metric icon={BookOpenCheck} label="Resources" value={data.resources.length} />
            <Metric icon={Landmark} label="Schemes" value={data.schemes.length} />
            <Metric icon={CalendarDays} label="Programmes" value={data.programs.length} />
            <Metric icon={MessageSquareText} label="Surveys" value={data.surveys.length} />
            <Metric icon={Heart} label={`Feedback · avg ${avgRating}`} value={data.feedback.length} />
          </div>
          <div className="capability-note"><ShieldCheck /> Totals are calculated from the records returned by the connected API (up to 100 per collection); no estimated or sample metrics are shown.</div>
        </>
      )}
      {data && tab === 'users' && <UserManagement data={data} busy={busy} mutate={mutate} />}
      {data && tab === 'learning' && <LearningManagement data={data} busy={busy} mutate={mutate} />}
      {data && tab === 'schemes' && <SchemeManagement data={data} busy={busy} mutate={mutate} />}
      {data && tab === 'programs' && <ProgramManagement data={data} busy={busy} mutate={mutate} />}
      {data && tab === 'surveys' && (
        <SurveyManagement data={data} busy={busy} mutate={mutate} selectedSurvey={selectedSurvey}
          setSelectedSurvey={chooseSurvey} answers={answers} answersError={answersError} />
      )}
      {data && tab === 'feedback' && <FeedbackAnalytics items={data.feedback} programs={data.programs} />}
      {!data && remote.error && <p className="muted-copy">If you are an administrator, sign in with an ADMIN account and reload this page.</p>}
    </section>
  )
}

type Mutator = (path: string, method: string, value?: unknown) => Promise<void>
type ManagerProps = { data: AdminData; busy: boolean; mutate: Mutator }

function ManagerSection({ title, children }: { title: string; children: ReactNode }) {
  return <section className="platform-card admin-panel"><div className="card-heading"><h2>{title}</h2></div>{children}</section>
}

function UserManagement({ data, busy, mutate }: ManagerProps) {
  return <ManagerSection title="User management">
    {data.users.length === 0 ? <p className="muted-copy">No user records were returned.</p> : (
      <div className="table-scroll"><table><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr></thead>
        <tbody>{data.users.map((item) => <tr key={item.id}><td>{item.fullName}</td><td>{item.email}</td><td>{item.role}</td>
          <td>{item.active ? 'Active' : 'Inactive'}</td><td>
            <button className="text-button" disabled={busy} onClick={() => void mutate(`/api/users/${item.id}`, 'PUT', {
              fullName: item.fullName, email: item.email, role: item.role, active: !item.active,
            })} type="button">{item.active ? 'Deactivate' : 'Activate'}</button>
          </td></tr>)}</tbody>
      </table></div>
    )}
  </ManagerSection>
}

function LearningManagement({ data, busy, mutate }: ManagerProps) {
  return (
    <>
      <ManagerSection title="Learning categories">
        <form className="admin-form" onSubmit={(event) => {
          event.preventDefault()
          const form = new FormData(event.currentTarget)
          void mutate('/api/learning-categories', 'POST', {
            name: form.get('name'), slug: form.get('slug'), description: form.get('description'),
          })
          event.currentTarget.reset()
        }}>
          <label className="field-label">Category name<input maxLength={100} name="name" required /></label>
          <label className="field-label">Slug<input maxLength={120} name="slug" pattern="[a-z0-9]+(?:-[a-z0-9]+)*" required /></label>
          <label className="field-label">Description<textarea maxLength={500} name="description" /></label>
          <button className="button button--primary" disabled={busy} type="submit">Add category</button>
        </form>
        <ul className="admin-record-list">{data.categories.map((item) => <li key={item.id}><span>{item.name} · {item.slug}</span></li>)}</ul>
      </ManagerSection>
      <ManagerSection title="Create a learning resource">
        <form className="admin-form" onSubmit={(event) => {
          event.preventDefault()
          const form = new FormData(event.currentTarget)
          void mutate('/api/learning-resources', 'POST', {
            categoryId: form.get('categoryId'), title: form.get('title'), summary: form.get('summary'),
            contentUrl: form.get('contentUrl') || null, resourceType: form.get('resourceType'), published: true,
          })
          event.currentTarget.reset()
        }}>
          <label className="field-label">Category<select name="categoryId" required><option value="">Select category</option>{data.categories.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
          <label className="field-label">Title<input maxLength={180} name="title" required /></label>
          <label className="field-label">Summary<textarea maxLength={1000} name="summary" required /></label>
          <label className="field-label">Resource URL<input name="contentUrl" type="url" /></label>
          <label className="field-label">Type<select name="resourceType"><option>ARTICLE</option><option>VIDEO</option><option>GUIDE</option><option>COURSE</option></select></label>
          <button className="button button--primary" disabled={busy} type="submit">Publish resource</button>
        </form>
      </ManagerSection>
      <ManagerSection title="Published and draft resources">
        <RecordList items={data.resources} title={(item) => `${item.title} · ${item.published ? 'Published' : 'Draft'}`}
          actionLabel="Delete" onAction={(item) => void mutate(`/api/learning-resources/${item.id}`, 'DELETE')} />
      </ManagerSection>
    </>
  )
}

function SchemeManagement({ data, busy, mutate }: ManagerProps) {
  return (
    <>
      <ManagerSection title="Add a government scheme">
        <form className="admin-form" onSubmit={(event) => {
          event.preventDefault()
          const form = new FormData(event.currentTarget)
          void mutate('/api/government-schemes', 'POST', {
            name: form.get('name'), category: form.get('category'), summary: form.get('summary'),
            eligibility: form.get('eligibility'), benefits: form.get('benefits'),
            requiredDocuments: form.get('requiredDocuments'), applicationUrl: form.get('applicationUrl'),
            active: true,
          })
          event.currentTarget.reset()
        }}>
          <label className="field-label">Scheme name<input maxLength={180} name="name" required /></label>
          <label className="field-label">Category<input maxLength={100} name="category" required /></label>
          <label className="field-label">Summary<textarea maxLength={1500} name="summary" required /></label>
          <label className="field-label">Eligibility<textarea maxLength={2000} name="eligibility" /></label>
          <label className="field-label">Benefits<textarea maxLength={4000} name="benefits" /></label>
          <label className="field-label">Required documents <small>Enter one document per line</small><textarea maxLength={4000} name="requiredDocuments" /></label>
          <label className="field-label">Official application URL<input name="applicationUrl" type="url" /></label>
          <button className="button button--primary" disabled={busy} type="submit">Add scheme</button>
        </form>
      </ManagerSection>
      <ManagerSection title="Scheme directory">
        <RecordList items={data.schemes} title={(item) => `${item.name} · ${item.category || 'Other'}`}
          actionLabel="Delete" onAction={(item) => void mutate(`/api/government-schemes/${item.id}`, 'DELETE')} />
      </ManagerSection>
    </>
  )
}

function ProgramManagement({ data, busy, mutate }: ManagerProps) {
  return (
    <>
      <ManagerSection title="Create a community programme">
        <form className="admin-form" onSubmit={(event) => {
          event.preventDefault()
          const form = new FormData(event.currentTarget)
          void mutate('/api/community-programs', 'POST', {
            title: form.get('title'), description: form.get('description'), location: form.get('location'),
            startsAt: new Date(String(form.get('startsAt'))).toISOString(),
            endsAt: new Date(String(form.get('endsAt'))).toISOString(),
          })
          event.currentTarget.reset()
        }}>
          <label className="field-label">Programme name<input maxLength={180} name="title" required /></label>
          <label className="field-label">Description<textarea maxLength={2000} name="description" required /></label>
          <label className="field-label">Location<input maxLength={300} name="location" required /></label>
          <label className="field-label">Starts at<input name="startsAt" required type="datetime-local" /></label>
          <label className="field-label">Ends at<input name="endsAt" required type="datetime-local" /></label>
          <button className="button button--primary" disabled={busy} type="submit">Create programme</button>
        </form>
      </ManagerSection>
      <ManagerSection title="Community programmes">
        <RecordList items={data.programs} title={(item) => `${item.title} · ${new Date(item.startsAt).toLocaleString()}`}
          actionLabel="Delete" onAction={(item) => void mutate(`/api/community-programs/${item.id}`, 'DELETE')} />
      </ManagerSection>
    </>
  )
}

function SurveyManagement({ data, busy, mutate, selectedSurvey, setSelectedSurvey, answers, answersError }: ManagerProps & {
  selectedSurvey: string
  setSelectedSurvey: (id: string) => void
  answers: SurveyAnswer[]
  answersError: string
}) {
  const [newSurveyId, setNewSurveyId] = useState('')
  return (
    <>
      <ManagerSection title="Create a community survey">
        <form className="admin-form" onSubmit={(event) => {
          event.preventDefault()
          const form = new FormData(event.currentTarget)
          void mutate('/api/surveys', 'POST', {
            title: form.get('title'), description: form.get('description'), status: 'PUBLISHED',
          }).then(() => setNewSurveyId(''))
          event.currentTarget.reset()
        }}>
          <label className="field-label">Survey title<input maxLength={180} name="title" required /></label>
          <label className="field-label">Description<textarea maxLength={1000} name="description" /></label>
          <button className="button button--primary" disabled={busy} type="submit">Publish survey</button>
        </form>
        {data.surveys.length > 0 && (
          <form className="admin-form" onSubmit={(event) => {
            event.preventDefault()
            const form = new FormData(event.currentTarget)
            const questionType = String(form.get('questionType'))
            const options = String(form.get('options') ?? '').split('\n').map((item) => item.trim()).filter(Boolean)
            void mutate(`/api/surveys/${newSurveyId}/questions`, 'POST', {
              prompt: form.get('prompt'), questionType, position: 1,
              ...(questionType === 'MULTIPLE_CHOICE' ? { options } : {}),
            })
            event.currentTarget.reset()
          }}>
            <label className="field-label">Add question to survey<select onChange={(event) => setNewSurveyId(event.target.value)} required value={newSurveyId}>
              <option value="">Choose survey</option>{data.surveys.map((survey) => <option key={survey.id} value={survey.id}>{survey.title}</option>)}
            </select></label>
            <label className="field-label">Question<input maxLength={1000} name="prompt" required /></label>
            <label className="field-label">Answer format<select name="questionType"><option value="MULTIPLE_CHOICE">Multiple choice</option><option value="YES_NO">Yes / no</option><option value="RATING">Rating</option><option value="TEXT">Free text</option></select></label>
            <label className="field-label">Choices <small>For multiple choice, enter one choice per line</small><textarea name="options" /></label>
            <button className="button button--outline" disabled={busy || !newSurveyId} type="submit">Add question</button>
          </form>
        )}
      </ManagerSection>
      <ManagerSection title="Survey response analytics">
        <label className="field-label">Survey<select onChange={(event) => setSelectedSurvey(event.target.value)} value={selectedSurvey}>
          <option value="">Choose survey</option>{data.surveys.map((survey) => <option key={survey.id} value={survey.id}>{survey.title} · {survey.status}</option>)}
        </select></label>
        {answersError && <p className="form-error" role="alert">{answersError}</p>}
        {selectedSurvey && !answersError && <p className="muted-copy">{answers.length} response records returned from the API.</p>}
        {selectedSurvey && answers.length > 0 && <AnswerVisualization answers={answers} />}
      </ManagerSection>
      <ManagerSection title="Existing surveys">
        <RecordList items={data.surveys} title={(item) => `${item.title} · ${item.status}`}
          actionLabel="Delete" onAction={(item) => void mutate(`/api/surveys/${item.id}`, 'DELETE')} />
      </ManagerSection>
    </>
  )
}

function AnswerVisualization({ answers }: { answers: SurveyAnswer[] }) {
  const grouped = answers.reduce<Record<string, number>>((counts, item) => {
    counts[item.answer] = (counts[item.answer] ?? 0) + 1
    return counts
  }, {})
  const values = Object.entries(grouped).sort((a, b) => b[1] - a[1]).slice(0, 8)
  const maximum = Math.max(...values.map((entry) => entry[1]), 1)
  return <div className="chart-list" aria-label="Response distribution">
    {values.map(([answer, count]) => <div className="chart-row" key={answer}>
      <span>{answer}</span><div><i style={{ width: `${(count / maximum) * 100}%` }} /></div><strong>{count}</strong>
    </div>)}
  </div>
}

function FeedbackAnalytics({ items, programs }: { items: Feedback[]; programs: Program[] }) {
  const byProgram = items.reduce<Record<string, Feedback[]>>((groups, item) => {
    ;(groups[item.programId] ??= []).push(item)
    return groups
  }, {})
  return <ManagerSection title="Feedback analytics">
    {items.length === 0 ? <p className="muted-copy">No feedback records have been submitted.</p> : (
      <div className="table-scroll"><table><thead><tr><th>Programme</th><th>Responses</th><th>Average rating</th></tr></thead>
        <tbody>{Object.entries(byProgram).map(([programId, feedback]) => <tr key={programId}>
          <td>{programs.find((program) => program.id === programId)?.title ?? 'Programme'}</td>
          <td>{feedback.length}</td><td>{(feedback.reduce((sum, item) => sum + item.rating, 0) / feedback.length).toFixed(1)} / 5</td>
        </tr>)}</tbody>
      </table></div>
    )}
  </ManagerSection>
}

function RecordList<T extends { id: string }>({ items, title, actionLabel, onAction }: {
  items: T[]
  title: (item: T) => string
  actionLabel: string
  onAction: (item: T) => void
}) {
  if (items.length === 0) return <p className="muted-copy">No records have been added.</p>
  return <ul className="admin-record-list">{items.map((item) => <li key={item.id}>
    <span>{title(item)}</span><button className="text-button danger-text" onClick={() => onAction(item)} type="button">{actionLabel}</button>
  </li>)}</ul>
}

export function Platform({ page, user, token, onSignIn, onNavigate }: Props) {
  if (page === 'dashboard') return <Dashboard page={page} user={user} token={token} onSignIn={onSignIn} onNavigate={onNavigate} />
  if (page === 'learning') return <LearningHub page={page} user={user} token={token} onSignIn={onSignIn} onNavigate={onNavigate} />
  if (page === 'schemes') return <SchemesDirectory page={page} user={user} token={token} onSignIn={onSignIn} onNavigate={onNavigate} />
  if (page === 'community-hub') return <CommunityHub page={page} user={user} token={token} onSignIn={onSignIn} onNavigate={onNavigate} />
  return <AdminDashboard page={page} user={user} token={token} onSignIn={onSignIn} onNavigate={onNavigate} />
}
