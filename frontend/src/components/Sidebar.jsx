export default function Sidebar({
  conversations,
  activeConversationId,
  onNewChat,
  onRefresh,
  onSelectConversation,
  formatDate
}) {
  return (
    <aside className="sidebar">
      <div className="brand-block">
        <p className="brand-kicker">fit-jasoseo</p>
        <h1>자소서 워크스페이스</h1>
        <p>이전 대화를 고르고 이어서 초안 작성이나 첨삭을 진행합니다.</p>
        <button className="secondary-button" type="button" onClick={onNewChat}>
          새 대화
        </button>
      </div>

      <section className="history-panel">
        <div className="panel-title-row">
          <h2>대화 기록</h2>
          <button className="ghost-button" type="button" onClick={onRefresh}>
            새로고침
          </button>
        </div>
        <div className="conversation-list">
          {conversations.length === 0 ? (
            <div className="empty-state">아직 저장된 대화가 없습니다.</div>
          ) : (
            conversations.map((c) => (
              <button
                key={c.conversationId}
                type="button"
                className={`conversation-item${c.conversationId === activeConversationId ? ' active' : ''}`}
                onClick={() => onSelectConversation(c)}
              >
                <div className="conversation-item-title">{c.title}</div>
                <div className="conversation-item-time">{formatDate(c.updatedAt)}</div>
              </button>
            ))
          )}
        </div>
      </section>
    </aside>
  )
}
