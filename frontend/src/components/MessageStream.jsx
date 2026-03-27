import { useEffect, useRef } from 'react'

function Message({ role, content, metaLines }) {
  return (
    <article className={`message ${role}`}>
      <div className="message-role">{role}</div>
      <div className="message-body">{content}</div>
      {metaLines && metaLines.length > 0 && (
        <div className="meta-list">{metaLines.join('\n')}</div>
      )}
    </article>
  )
}

export default function MessageStream({ messages }) {
  const bottomRef = useRef(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  return (
    <section className="message-stream">
      {messages.map((msg, i) => (
        <Message key={i} role={msg.role} content={msg.content} metaLines={msg.metaLines} />
      ))}
      <div ref={bottomRef} />
    </section>
  )
}
