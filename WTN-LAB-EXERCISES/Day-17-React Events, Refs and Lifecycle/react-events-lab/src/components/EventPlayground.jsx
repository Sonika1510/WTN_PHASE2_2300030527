import React, { useState } from 'react';

export default function EventPlayground() {
  const [clicks, setClicks] = useState(0);
  const [draft, setDraft] = useState('');
  const [note, setNote] = useState('');
  const [submitted, setSubmitted] = useState('');

  function handleSubmit(event) {
    event.preventDefault();
    const value = note.trim();
    if (!value) return;
    setSubmitted(value);
    setNote('');
  }

  return (
    <div className="event-grid">
      <article className="demo-card event-demo">
        <div className="demo-card-heading"><div><span className="demo-label">onClick</span><h3>Count a click</h3></div><span className="demo-icon click-icon" aria-hidden="true">↗</span></div>
        <p className="demo-description">Every press updates the count with component state.</p>
        <div className="click-row"><button className="button-primary" type="button" onClick={() => setClicks((value) => value + 1)}>Click me <span aria-hidden="true">+</span></button><div className="click-count" aria-live="polite"><strong>{clicks}</strong><span>{clicks === 1 ? 'click' : 'clicks'}</span></div></div>
      </article>

      <article className="demo-card event-demo">
        <div className="demo-card-heading"><div><span className="demo-label">onChange</span><h3>Type a message</h3></div><span className="demo-icon change-icon" aria-hidden="true">Aa</span></div>
        <p className="demo-description">The preview follows the input as it changes.</p>
        <label className="field-label" htmlFor="event-message">Your message</label>
        <input id="event-message" className="text-input" value={draft} onChange={(event) => setDraft(event.target.value)} placeholder="Write something here…" />
        <div className="live-preview"><span>LIVE PREVIEW</span><p>{draft || 'Your text will appear here.'}</p></div>
      </article>

      <article className="demo-card event-demo submit-demo">
        <div className="demo-card-heading"><div><span className="demo-label">onSubmit</span><h3>Send a note</h3></div><span className="demo-icon submit-icon" aria-hidden="true">↗</span></div>
        <p className="demo-description">Submit a form without reloading the page.</p>
        <form className="submit-form" onSubmit={handleSubmit}><label className="field-label" htmlFor="submit-note">Quick note</label><div className="submit-row"><input id="submit-note" className="text-input" value={note} onChange={(event) => setNote(event.target.value)} placeholder="A short note…" /><button className="button-primary" type="submit">Add</button></div></form>
        {submitted ? <p className="submit-feedback" role="status"><span>✓</span> Added: “{submitted}”</p> : <p className="submit-hint">Your submitted note will show up here.</p>}
      </article>
    </div>
  );
}
