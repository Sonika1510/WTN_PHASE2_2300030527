import React from 'react';
import Counter from './components/Counter.jsx';
import MarksCalculator from './components/MarksCalculator.jsx';
import StudentCard from './components/StudentCard.jsx';
import StudentSearch from './components/StudentSearch.jsx';
import { students } from './data/students.js';

export default function App() {
  const featuredStudent = students[0];

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#home"><span className="brand-symbol">s.</span><span>student<span className="brand-light">studio</span></span></a>
        <div className="topbar-center"><span className="online-dot" /> React learning workspace</div>
        <a className="topbar-link" href="#exercises">YOUR WORKSPACE <span aria-hidden="true">↗</span></a>
      </header>
      <main id="home">
        <section className="welcome-row">
          <div className="welcome-copy">
            <p className="eyebrow"><span /> THE LEARNING LAB <span className="eyebrow-divider">/</span> DAY 17</p>
            <h1>Props bring data.<br /><em>State brings it to life.</em></h1>
            <p className="welcome-description">A hands-on playground for the React ideas that make interfaces personal, interactive, and useful.</p>
          </div>
          <aside className="featured-student">
            <div className="featured-top"><span>STUDENT OF THE MOMENT</span><span className="featured-spark" aria-hidden="true">✳</span></div>
            <StudentCard studentId={featuredStudent.id} studentName={featuredStudent.name} department={featuredStudent.department} marks={featuredStudent.marks} tone={featuredStudent.tone} compact />
            <p className="featured-caption">StudentCard receives each value through props.</p>
          </aside>
        </section>
        <section className="exercise-section" id="exercises">
          <div className="section-title"><div><span className="section-overline">PRACTICE, THEN PLAY</span><h2>Today's exercises</h2></div><p>Four small builds. One stronger React foundation.</p></div>
          <div className="exercise-grid"><Counter /><MarksCalculator /><StudentSearch students={students} /></div>
        </section>
      </main>
      <footer className="page-footer"><span><span className="footer-mark">s.</span> Student Studio</span><span>Built with React · Props &amp; State <span className="footer-year">2026</span></span></footer>
    </div>
  );
}
