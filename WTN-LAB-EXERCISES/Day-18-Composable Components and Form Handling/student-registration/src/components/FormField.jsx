import React from 'react';

export default function FormField({ id, label, error, hint, children, className = '' }) {
  const errorId = `${id}-error`;
  const hintId = `${id}-hint`;
  const describedBy = [hint ? hintId : null, error ? errorId : null].filter(Boolean).join(' ') || undefined;

  const isGroup = children.type === 'div';
  return (
    <div className={`form-field ${className}`}>
      {isGroup ? <span className="field-label" id={`${id}-label`}>{label}<span className="required-mark" aria-label="required">*</span></span> : <label className="field-label" htmlFor={id}>{label}<span className="required-mark" aria-label="required">*</span></label>}
      {React.cloneElement(children, { id, role: isGroup ? 'group' : undefined, 'aria-labelledby': isGroup ? `${id}-label` : undefined, 'aria-invalid': Boolean(error), 'aria-describedby': describedBy })}
      {hint && !error && <span className="field-hint" id={hintId}>{hint}</span>}
      {error && <span className="field-error" id={errorId} role="alert">{error}</span>}
    </div>
  );
}
