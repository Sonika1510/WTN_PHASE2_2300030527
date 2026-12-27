import React from 'react';

export default function SubmittedStudent({ student }) {
  if (!student) {
    return <aside className="submission-panel empty-submission"><div className="submission-icon" aria-hidden="true">↗</div><span className="panel-kicker">REGISTRATION SUMMARY</span><h2>Your student record</h2><p>Submit the form to see the registration details here.</p><div className="empty-illustration" aria-hidden="true"><span /><span /><span /><i /></div><div className="summary-footnote"><span className="summary-dot" /> Waiting for a submission</div></aside>;
  }

  const initials = student.studentName.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]).join('').toUpperCase();
  return (
    <aside className="submission-panel submitted-panel" aria-live="polite">
      <div className="submission-success"><span>✓</span> Registration complete</div>
      <span className="panel-kicker">REGISTRATION SUMMARY</span>
      <div className="submitted-person"><div className="submitted-avatar">{initials}</div><div><h2>{student.studentName}</h2><p>Student record created</p></div></div>
      <dl className="student-summary"><div><dt>Roll number</dt><dd>{student.rollNumber}</dd></div><div><dt>Email address</dt><dd>{student.email}</dd></div><div><dt>Department</dt><dd>{student.department}</dd></div><div><dt>Gender</dt><dd>{student.gender}</dd></div></dl>
      <div className="summary-footnote"><span className="summary-dot active" /> Saved from the {student.submissionMode} form</div>
    </aside>
  );
}
