import MessageStream from './MessageStream'
import ComposerPanel from './ComposerPanel'
import UploadDock from './UploadDock'

export default function ChatStage({
  mode,
  conversationId,
  activeTitle,
  messages,
  submitting,
  onModeChange,
  onChatSubmit
}) {
  return (
    <main className="chat-stage">
      <header className="chat-header">
        <div>
          <p className="brand-kicker">Chat Workspace</p>
          <h2>{activeTitle}</h2>
        </div>
        <div className="chat-meta">
          <span className="conversation-badge">
            {conversationId ? activeTitle : '새 세션'}
          </span>
        </div>
      </header>

      <MessageStream messages={messages} />

      <ComposerPanel
        mode={mode}
        conversationId={conversationId}
        submitting={submitting}
        onModeChange={onModeChange}
        onSubmit={onChatSubmit}
      />

      <UploadDock />
    </main>
  )
}
