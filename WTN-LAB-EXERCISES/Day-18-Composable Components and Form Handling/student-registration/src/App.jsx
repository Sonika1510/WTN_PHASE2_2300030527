import React, { useState } from 'react';
import StudentRegistrationForm from './components/StudentRegistrationForm.jsx';
import SubmittedStudent from './components/SubmittedStudent.jsx';

export default function App() {
  const [mode, setMode] = useState('controlled');
  const [student, setStudent] = useState(null);

  function registerStudent(values) {
    setStudent({ ...values, submissionMode: mode });
  }

  return (
    <div className="app-shell">
      <header className="topbar"><a className="brand" href="#top"><span className="brand-mark">C</span><span>campus<span className="brand-light">/forms</span></span></a><div className="topbar-note"><span className="online-dot" /> ADMISSIONS WORKSPACE</div><a className="topbar-link" href="#registration">STUDENT INTAKE <span aria-hidden="true">↗</span></a></header>
      <main id="top">
        <section className="hero"><div><p className="eyebrow"><span /> STUDENT SERVICES <span className="eyebrow-divider">/</span> DAY 18</p><h1>Every detail,<br /><em>in the right place.</em></h1><p className="hero-copy">A thoughtful registration experience, built from reusable form components and clear feedback.</p></div><div className="hero-aside"><div className="hero-aside-icon" aria-hidden="true">01</div><div><span>REGISTRATION FORM</span><strong>Student intake</strong></div><span className="hero-aside-arrow" aria-hidden="true">↗</span></div></section>
        <section className="registration-layout" id="registration">
          <div className="form-panel">
            <div className="panel-heading"><div><span className="panel-kicker">NEW STUDENT</span><h2>Registration details</h2><p>Complete the required fields to add a student record.</p></div><div className="step-chip"><span>01</span> PROFILE</div></div>
            <div className="mode-selector"><div><span className="mode-title">Form approach</span><span className="mode-caption">Choose how React reads the form values</span></div><div className="mode-switch" role="group" aria-label="Form handling approach"><button type="button" className={mode === 'controlled' ? 'active' : ''} onClick={() => setMode('controlled')}>Controlled</button><button type="button" className={mode === 'uncontrolled' ? 'active' : ''} onClick={() => setMode('uncontrolled')}>Uncontrolled</button></div></div>
            <div className="mode-explainer"><span aria-hidden="true">{mode === 'controlled' ? '◉' : '◎'}</span><p>{mode === 'controlled' ? <><strong>Controlled components</strong> keep each field value in React state as you type.</> : <><strong>Uncontrolled components</strong> keep values in the DOM until the form is submitted.</>}</p></div>
            <StudentRegistrationForm key={mode} mode={mode} onRegister={registerStudent} />
          </div>
          <SubmittedStudent student={student} />
        </section>
        <section className="composable-note"><div className="compose-mark" aria-hidden="true">◫</div><div><span className="panel-kicker">COMPOSABLE BY DESIGN</span><h2>One field pattern. Every input.</h2><p>Labels, hints, and validation messages share a reusable <code>FormField</code> component, so the experience stays consistent.</p></div><div className="compose-flow"><span>Field</span><b>+</b><span>Label</span><b>+</b><span>Feedback</span></div></section>
      </main>
      <footer className="page-footer"><span><span className="footer-mark">C</span> Campus Forms</span><span>Student Registration <span className="footer-year">Built with React</span></span></footer>
    </div>
  );
}
