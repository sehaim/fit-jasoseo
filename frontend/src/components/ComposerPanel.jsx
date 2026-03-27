import { useRef } from 'react'

export default function ComposerPanel({ mode, conversationId, submitting, onModeChange, onSubmit }) {
  const formRef = useRef(null)

  function handleSubmit(e) {
    e.preventDefault()
    onSubmit(new FormData(formRef.current))
  }

  const isDraft = mode === 'draft'

  return (
    <section className="composer-panel">
      <div className="mode-switch">
        <button
          type="button"
          className={`mode-button${isDraft ? ' active' : ''}`}
          onClick={() => onModeChange('draft')}
        >
          초안 생성
        </button>
        <button
          type="button"
          className={`mode-button${!isDraft ? ' active' : ''}`}
          onClick={() => onModeChange('review')}
        >
          첨삭
        </button>
      </div>

      <form ref={formRef} className="chat-form" onSubmit={handleSubmit}>
        <div className="chat-grid">
          <label>
            회사명
            <input name="company" required placeholder="예: 네이버" />
          </label>
          <label>
            직무명
            <input name="job" required placeholder="예: 백엔드 개발자" />
          </label>
          <label className="span-2">
            자소서 문항
            <textarea name="question" rows={3} required placeholder="예: 협업 과정에서 갈등을 해결한 경험을 작성하시오." />
          </label>

          {isDraft && (
            <label>
              글자 수 제한
              <input name="limit" type="number" min={200} max={3000} defaultValue={800} required />
            </label>
          )}
          {isDraft && (
            <label>
              톤
              <input name="tone" defaultValue="담백하고 구체적" required />
            </label>
          )}
          {!isDraft && (
            <label className="span-2">
              첨삭할 초안
              <textarea name="draft" rows={7} required placeholder="첨삭할 초안을 입력하세요." />
            </label>
          )}

          <label className="span-2">
            채용공고 텍스트
            <textarea name="jobPostingText" rows={4} placeholder="선택 입력" />
          </label>
          <label className="span-2 file-input-row">
            채용공고 파일
            <input type="file" name="jobPostingFile" accept=".pdf,.txt,.md" />
          </label>
        </div>

        <div className="chat-actions">
          <span className="status-text">
            {conversationId ? '현재 대화에 이어서 작업합니다.' : '새 대화를 시작합니다.'}
          </span>
          <button type="submit" disabled={submitting}>
            {submitting
              ? isDraft ? '초안 생성 중...' : '첨삭 중...'
              : isDraft ? '초안 생성' : '첨삭 실행'}
          </button>
        </div>
      </form>
    </section>
  )
}
