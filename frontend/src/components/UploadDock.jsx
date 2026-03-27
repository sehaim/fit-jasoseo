import { useState, useRef } from 'react'
import { uploadDocument } from '../api'

export default function UploadDock() {
  const [uploading, setUploading] = useState(false)
  const [result, setResult] = useState('')
  const formRef = useRef(null)

  async function handleSubmit(e) {
    e.preventDefault()
    setUploading(true)
    setResult('')
    try {
      const data = await uploadDocument(new FormData(formRef.current))
      setResult(
        `업로드 완료\n` +
        `storedPath: ${data.storedPath}\n` +
        `metadataPath: ${data.metadataPath}\n` +
        `자동 적재 파일 수: ${data.ingestedFiles}\n` +
        `자동 적재 청크 수: ${data.ingestedChunks}`
      )
    } catch (e) {
      setResult(e.message)
    } finally {
      setUploading(false)
    }
  }

  return (
    <section className="utility-dock">
      <div className="dock-card">
        <div className="dock-header">
          <div>
            <p className="brand-kicker">Document</p>
            <h3>문서 업로드</h3>
          </div>
          <span className="dock-note">업로드 후 자동 적재</span>
        </div>
        <form ref={formRef} className="dock-form" onSubmit={handleSubmit}>
          <label>
            카테고리
            <select name="category">
              <option value="profile">profile</option>
              <option value="cover-letters">cover-letters</option>
            </select>
          </label>
          <label>
            문서 타입
            <input name="type" placeholder="resume, portfolio, cover-letter" />
          </label>
          <label>
            회사명
            <input name="company" placeholder="선택 입력" />
          </label>
          <label>
            직무명
            <input name="job" placeholder="선택 입력" />
          </label>
          <label className="span-2">
            문항
            <textarea name="question" rows={2} placeholder="이전 자소서면 문항을 적어두는 편이 좋습니다." />
          </label>
          <label className="span-2 file-input-row">
            파일
            <input type="file" name="file" required />
          </label>
        </form>
        <div className="dock-actions">
          <button type="submit" disabled={uploading} onClick={handleSubmit}>
            {uploading ? '업로드 중...' : '업로드하고 반영'}
          </button>
        </div>
        {result && <pre className="utility-result">{result}</pre>}
      </div>
    </section>
  )
}
