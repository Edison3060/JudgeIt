import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import {
  createClient as apiCreateClient,
  createEngagement as apiCreateEngagement,
  fetchWorkspace,
  type ClientSummary,
  type EngagementSummary,
  type WorkspaceView,
} from './api'
import type { Viewer } from './auth'

const SELECTED_ENGAGEMENT_KEY = 'rescore-selected-engagement'

export interface WorkspaceContextValue {
  viewer: Viewer
  workspace: WorkspaceView | null
  loading: boolean
  error: string
  activeEngagement: EngagementSummary | null
  activeClient: ClientSummary | null
  selectEngagement: (engagementId: string) => void
  refreshWorkspace: () => Promise<void>
  addClient: (name: string) => Promise<ClientSummary>
  addEngagement: (input: {
    clientId: string
    name: string
    sourceEngagementId?: number | null
    issuerNamespace?: string
  }) => Promise<EngagementSummary>
}

const WorkspaceContext = createContext<WorkspaceContextValue | null>(null)

function readSavedEngagementId(): string | null {
  try {
    return window.sessionStorage.getItem(SELECTED_ENGAGEMENT_KEY)
  } catch {
    return null
  }
}

function saveEngagementId(id: string | null): void {
  try {
    if (id) window.sessionStorage.setItem(SELECTED_ENGAGEMENT_KEY, id)
    else window.sessionStorage.removeItem(SELECTED_ENGAGEMENT_KEY)
  } catch {
    // Ignore storage errors.
  }
}

export function WorkspaceProvider({
  viewer,
  children,
}: {
  viewer: Viewer
  children: ReactNode
}) {
  const [workspace, setWorkspace] = useState<WorkspaceView | null>(null)
  const [loading, setLoading] = useState(Boolean(viewer.organizationId))
  const [error, setError] = useState('')
  const [selectedId, setSelectedId] = useState<string | null>(() => readSavedEngagementId())

  const load = useCallback(
    async (signal?: AbortSignal) => {
      if (!viewer.organizationId) {
        setLoading(false)
        return
      }
      setLoading(true)
      setError('')
      try {
        const data = await fetchWorkspace(signal)
        if (signal?.aborted) return
        setWorkspace(data)
      } catch (err) {
        if (signal?.aborted) return
        setError(err instanceof Error ? err.message : 'Unable to load workspace.')
      } finally {
        if (!signal?.aborted) setLoading(false)
      }
    },
    [viewer.organizationId],
  )

  useEffect(() => {
    const abort = new AbortController()
    void load(abort.signal)
    return () => abort.abort()
  }, [load])

  const allEngagements = useMemo(() => {
    if (!workspace) return []
    return workspace.clients.flatMap(client =>
      client.engagements.map(eng => ({ client, engagement: eng })),
    )
  }, [workspace])

  const resolved = useMemo(() => {
    if (allEngagements.length === 0) return null
    if (selectedId) {
      const match = allEngagements.find(item => item.engagement.engagementId === selectedId)
      if (match) return match
    }
    return allEngagements[0]
  }, [allEngagements, selectedId])

  useEffect(() => {
    if (resolved) {
      saveEngagementId(resolved.engagement.engagementId)
    }
  }, [resolved])

  const selectEngagement = useCallback((engagementId: string) => {
    setSelectedId(engagementId)
    saveEngagementId(engagementId)
  }, [])

  const refreshWorkspace = useCallback(async () => {
    await load()
  }, [load])

  const addClient = useCallback(
    async (name: string) => {
      const created = await apiCreateClient(viewer.csrfToken, name)
      await load()
      return created
    },
    [viewer.csrfToken, load],
  )

  const addEngagement = useCallback(
    async (input: {
      clientId: string
      name: string
      sourceEngagementId?: number | null
      issuerNamespace?: string
    }) => {
      const created = await apiCreateEngagement(viewer.csrfToken, input)
      setSelectedId(created.engagementId)
      saveEngagementId(created.engagementId)
      await load()
      return created
    },
    [viewer.csrfToken, load],
  )

  const value = useMemo<WorkspaceContextValue>(
    () => ({
      viewer,
      workspace,
      loading,
      error,
      activeEngagement: resolved?.engagement ?? null,
      activeClient: resolved?.client ?? null,
      selectEngagement,
      refreshWorkspace,
      addClient,
      addEngagement,
    }),
    [viewer, workspace, loading, error, resolved, selectEngagement, refreshWorkspace, addClient, addEngagement],
  )

  return <WorkspaceContext.Provider value={value}>{children}</WorkspaceContext.Provider>
}

export function useWorkspace(): WorkspaceContextValue | null {
  return useContext(WorkspaceContext)
}
