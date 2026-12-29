import React from 'react';
import StudentList from './components/StudentList.jsx';
import CourseList from './components/CourseList.jsx';
import RenderCounter from './components/RenderCounter.jsx';
import PatternComparison from './components/PatternComparison.jsx';
import withLogger from './patterns/withLogger.jsx';
import { courses, students } from './data/records.js';

const LoggedStudentList = withLogger(StudentList);
const LoggedCourseList = withLogger(CourseList);

function StudentSummary({ name, program }) {
  return <div className="normal-example"><span className="normal-avatar">SM</span><span><strong>{name}</strong><small>{program}</small></span><span className="normal-badge">NORMAL</span></div>;
}

export default function App() {
  return (
    <div className="app-shell">
      <header className="topbar"><a href="#top" className="brand"><span className="brand-mark">p</span><span>pattern<span className="brand-light">/playground</span></span></a><div className="topbar-note"><span className="online-dot" /> REACT COMPOSITION LAB</div><a href="#compare" className="topbar-link">COMPARE PATTERNS <span aria-hidden="true">↘</span></a></header>
      <main id="top">
        <section className="hero"><div><p className="eyebrow"><span /> REACT ARCHITECTURE <span className="eyebrow-divider">/</span> DAY 19</p><h1>Build once.<br /><em>Compose with intent.</em></h1><p className="hero-copy">Three ways to share behavior and shape an interface. Explore each pattern with working examples below.</p></div><div className="hero-aside"><div className="hero-symbol" aria-hidden="true">{`{ }`}</div><div><span>COMPONENT PATTERNS</span><strong>Reusable by design</strong></div><span className="hero-arrow" aria-hidden="true">↗</span></div></section>

        <section className="section-block" aria-labelledby="hoc-heading"><div className="section-heading"><div><span className="section-kicker">01 — HIGHER ORDER COMPONENT</span><h2 id="hoc-heading">Add behavior around a component</h2></div><p><code>withLogger</code> wraps both lists, logs renders to the console, and passes render details into each component.</p></div><div className="lists-grid"><LoggedStudentList students={students} /><LoggedCourseList courses={courses} /></div></section>

        <section className="section-block render-section" aria-labelledby="render-heading"><div className="section-heading"><div><span className="section-kicker">02 — RENDER PROPS</span><h2 id="render-heading">Let the caller draw the result</h2></div><p><code>RenderCounter</code> owns the counter state; the function child chooses how it looks.</p></div><div className="render-demo"><div className="render-explainer"><span className="render-symbol" aria-hidden="true">ƒ</span><div><span className="pattern-label">FUNCTION AS A CHILD</span><h3>Share state, choose the UI</h3><p>Render props pass behavior into a function supplied by the parent.</p></div></div><RenderCounter>{({ count, increment, decrement, reset }) => <div className="render-counter"><div className="render-value"><span>YOUR COUNT</span><strong aria-live="polite">{count}</strong></div><div className="render-controls"><button type="button" onClick={decrement} aria-label="Decrease render prop counter">−</button><button className="render-add" type="button" onClick={increment}>Add one <span aria-hidden="true">+</span></button><button className="render-reset" type="button" onClick={reset}>Reset</button></div><code>{`<RenderCounter>{({ count, increment }) => …}</RenderCounter>`}</code></div>}</RenderCounter></div></section>

        <section className="section-block compare-section" id="compare" aria-labelledby="compare-heading"><div className="section-heading"><div><span className="section-kicker">03 — QUICK COMPARISON</span><h2 id="compare-heading">Pick the right composition</h2></div><p>Start simple. Add a sharing pattern when it makes the code easier to reuse.</p></div><div className="normal-demo"><div><span className="pattern-label">A NORMAL COMPONENT</span><p>It gets props and renders a clear, specific result.</p></div><StudentSummary name="Sofia Miller" program="Product Design · Year 2" /></div><PatternComparison /></section>
      </main>
      <footer className="page-footer"><span><span className="footer-mark">p</span> Pattern Playground</span><span>Normal components · HOCs · Render props <span className="footer-year">Day 19</span></span></footer>
    </div>
  );
}
