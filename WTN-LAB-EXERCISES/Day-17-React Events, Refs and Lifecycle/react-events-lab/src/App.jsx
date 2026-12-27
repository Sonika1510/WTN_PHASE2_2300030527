import React, { useState } from 'react';
import EventPlayground from './components/EventPlayground.jsx';
import RefPlayground from './components/RefPlayground.jsx';
import LifecycleShowcase from './components/LifecycleShowcase.jsx';

export default function App() {
  const [classVisible, setClassVisible] = useState(true);
  const [hookVisible, setHookVisible] = useState(true);
  const [classEvent, setClassEvent] = useState('Waiting for the class component to mount.');
  const [hookEvent, setHookEvent] = useState('Waiting for the hook component to mount.');

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#top"><span className="brand-mark">r</span><span>react<span className="brand-light">/lab</span></span></a>
        <div className="topbar-center"><span className="online-dot" /> INTERACTIVE LEARNING SPACE</div>
        <a className="topbar-link" href="#lifecycle">LIFECYCLE DEMO <span aria-hidden="true">↘</span></a>
      </header>
      <main id="top">
        <section className="hero">
          <div><p className="eyebrow"><span /> REACT FUNDAMENTALS <span className="eyebrow-divider">/</span> DAY 17</p><h1>Make it respond.<br /><em>See it change.</em></h1><p className="hero-copy">Explore browser events, reach into the DOM with refs, and watch components move through their lifecycle.</p></div>
          <div className="hero-note"><div className="note-symbol">&lt;/&gt;</div><div><strong>One small lab</strong><p>Four concepts, ready to explore.</p></div><span className="note-arrow">↗</span></div>
        </section>

        <section className="lesson-section" aria-labelledby="events-heading">
          <div className="section-heading"><div><span className="section-kicker">01 — EVENT HANDLERS</span><h2 id="events-heading">React to the moment</h2></div><p>Click, type, and submit to see event handlers at work.</p></div>
          <EventPlayground />
        </section>

        <section className="lesson-section" aria-labelledby="refs-heading">
          <div className="section-heading"><div><span className="section-kicker">02 — DIRECT DOM ACCESS</span><h2 id="refs-heading">Reach for a ref</h2></div><p>Focus an input, read its current value, and interact with a DOM node.</p></div>
          <RefPlayground />
        </section>

        <section className="lesson-section lifecycle-section" id="lifecycle" aria-labelledby="lifecycle-heading">
          <div className="section-heading"><div><span className="section-kicker">03 + 04 — LIFECYCLE</span><h2 id="lifecycle-heading">Same lifecycle, two styles</h2></div><p>Compare class lifecycle methods with equivalent function component effects.</p></div>
          <div className="lifecycle-grid">
            <LifecycleShowcase kind="class" visible={classVisible} setVisible={setClassVisible} event={classEvent} setEvent={setClassEvent} />
            <LifecycleShowcase kind="hook" visible={hookVisible} setVisible={setHookVisible} event={hookEvent} setEvent={setHookEvent} />
          </div>
        </section>
      </main>
      <footer className="page-footer"><span><span className="footer-mark">r</span> React Lab</span><span>Events · Refs · Lifecycle <span className="footer-year">Practice by doing</span></span></footer>
    </div>
  );
}
