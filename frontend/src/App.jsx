import { useState, useEffect, useRef } from 'react'
import Sidebar from './components/Sidebar'
import ChatStage from './components/ChatStage'
import { getConversations, getConversation, draftCoverLetter, reviewCoverLetter } from './api'

const WELCOME_MESSAGE = {
  role: 'assistant',
  content: '회사명, 직무, 문항을 입력하면 문서 기반으로 초안을 만들고,\n이어서 같은 대화에서 첨삭까지 이어갈 수 있습니다.',
  metaLines: []
}

function formatDate(value) {
  if (!value) return ''
  return new Date(value).toLocaleString('ko-KR', {
    month: 'numeric',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

export default function App() {
  const [mode, setModeState] = useState('draft')
  const [conversationId, setConversationId] = useState(null)
  const [activeTitle, setActiveTitle] = useState('새 대화')
  const [conversations, setConversations] = useState([])
  const [messages, setMessages] = useState([WELCOME_MESSAGE])
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    loadConversationList()
  }, [])

  async function loadConversationList() {
    try {
      const data = await getConversations()
      setConversations(data)
    } catch (e) {
      console.error(e)
    }
  }

  async function loadConversation(id, fallbackTitle = '대화') {
    try {
      const data = await getConversation(id)
      const summary = conversations.find((c) => c.conversationId === id)
      const title = summary?.title || fallbackTitle
      setConversationId(id)
      setActiveTitle(title)
      setMessages(data.messages.map((m) => ({ role: m.role, content: m.content, metaLines: [] })))
      await loadConversationList()
    } catch (e) {
      setMessages([{ role: 'assistant', content: e.message, metaLines: [] }])
    }
  }

  function setActiveConversation(id, title = '새 대화') {
    setConversationId(id || null)
    setActiveTitle(title)
  }

  function setMode(m) {
    setModeState(m)
  }

  function prepareNewChat() {
    setConversationId(null)
    setActiveTitle('새 대화')
    setMessages([WELCOME_MESSAGE])
    setModeState('draft')
  }

  async function handleChatSubmit(formData) {
    const company = formData.get('company')
    const job = formData.get('job')
    const question = formData.get('question')
    if (conversationId) {
      formData.set('conversationId', conversationId)
    } else {
      formData.delete('conversationId')
    }

    setSubmitting(true)
    try {
      const endpoint = mode === 'draft' ? draftCoverLetter : reviewCoverLetter
      const response = await endpoint(formData)

      const responseText = mode === 'draft' ? response.draft : response.review
      const metaLines = []
      if (response.usedSources?.length) {
        metaLines.push(`sources: ${response.usedSources.join(', ')}`)
      }
      if (response.warnings?.length) {
        metaLines.push(`warnings:\n- ${response.warnings.join('\n- ')}`)
      }
      if (response.strengths?.length) {
        metaLines.push(`strengths:\n- ${response.strengths.join('\n- ')}`)
      }
      if (response.risks?.length) {
        metaLines.push(`risks:\n- ${response.risks.join('\n- ')}`)
      }
      if (response.improvementActions?.length) {
        metaLines.push(`actions:\n- ${response.improvementActions.join('\n- ')}`)
      }

      setConversationId(response.conversationId)
      setActiveTitle(`${company} - ${job}`)
      setMessages((prev) => [
        ...prev,
        {
          role: 'user',
          content: `회사: ${company}\n직무: ${job}\n문항: ${question}\n작업: ${mode === 'draft' ? '초안 생성' : '첨삭'}`,
          metaLines: []
        },
        { role: 'assistant', content: responseText, metaLines }
      ])
      await loadConversationList()
    } catch (e) {
      setMessages((prev) => [
        ...prev,
        { role: 'assistant', content: e.message, metaLines: [] }
      ])
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="app-shell">
      <Sidebar
        conversations={conversations}
        activeConversationId={conversationId}
        onNewChat={prepareNewChat}
        onRefresh={loadConversationList}
        onSelectConversation={(c) => {
          setActiveConversation(c.conversationId, c.title)
          loadConversation(c.conversationId, c.title)
        }}
        formatDate={formatDate}
      />
      <ChatStage
        mode={mode}
        conversationId={conversationId}
        activeTitle={activeTitle}
        messages={messages}
        submitting={submitting}
        onModeChange={setMode}
        onChatSubmit={handleChatSubmit}
      />
    </div>
  )
}
