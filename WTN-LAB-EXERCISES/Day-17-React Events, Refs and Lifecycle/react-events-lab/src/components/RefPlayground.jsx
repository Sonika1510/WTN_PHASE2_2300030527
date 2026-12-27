import React, { useRef, useState } from 'react';

export default function RefPlayground() {
  const inputRef = useRef(null);
  const displayRef = useRef(null);
  const [readValue, setReadValue] = useState('Nothing read yet');

  function readInput() {
    const value = inputRef.current?.value.trim();
    setReadValue(value || 'The input is empty');
    if (displayRef.current) {
      displayRef.current.dataset.touched = 'true';
      displayRef.current.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }
  }

  function highlightElement() {
    const element = displayRef.current;
    if (!element) return;
    const highlighted = element.dataset.highlighted !== 'true';
    element.dataset.highlighted = String(highlighted);
    element.style.backgroundColor = highlighted ? '#edf5ef' : '';
    element.style.borderColor = highlighted ? '#8bb39a' : '';
  }

  return (
    <div className="refs-card demo-card">
      <div className="refs-intro"><span className="demo-icon ref-icon" aria-hidden="true">&lt;&gt;</span><div><span className="demo-label">useRef</span><h3>Keep a handle on the DOM</h3><p className="demo-description">Refs let you focus an input, read its value, or access an element directly.</p></div></div>
      <div className="ref-workspace">
        <div className="ref-input-side"><label className="field-label" htmlFor="ref-input">A ref-connected input</label><input ref={inputRef} id="ref-input" className="text-input" placeholder="Type a value to read…" /><div className="ref-actions"><button className="button-primary" type="button" onClick={() => inputRef.current?.focus()}>Focus input <span aria-hidden="true">↗</span></button><button className="button-secondary" type="button" onClick={readInput}>Read value</button></div></div>
        <div className="ref-readout" ref={displayRef}><span className="readout-label">VALUE READ FROM INPUT</span><strong aria-live="polite">{readValue}</strong><p>This panel is also accessed through a DOM ref.</p></div>
        <button className="element-access-button" type="button" onClick={highlightElement}><span className="element-access-dot" /> Access and highlight this DOM element <span aria-hidden="true">↗</span></button>
      </div>
    </div>
  );
}
