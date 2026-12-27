import React, { useState } from 'react';

export default function Counter() {
  const [count, setCount] = useState(0);

  return (
    <section className="panel counter-panel" aria-labelledby="counter-heading">
      <div className="panel-heading"><div><span className="exercise-label">EXERCISE 02 · useState</span><h2 id="counter-heading">A little counter</h2></div><span className="panel-icon icon-counter" aria-hidden="true">±</span></div>
      <p className="panel-description">A simple state value that changes with every click.</p>
      <div className="counter-display" aria-live="polite"><span className="counter-caption">CURRENT COUNT</span><strong>{count}</strong><span className="counter-status">{count === 0 ? 'Ready when you are' : `${Math.abs(count)} ${Math.abs(count) === 1 ? 'step' : 'steps'} ${count > 0 ? 'above' : 'below'} zero`}</span></div>
      <div className="counter-controls"><button className="control-button" type="button" onClick={() => setCount((value) => value - 1)} aria-label="Decrease count">−</button><button className="control-button control-primary" type="button" onClick={() => setCount((value) => value + 1)} aria-label="Increase count">+</button><button className="reset-button" type="button" onClick={() => setCount(0)}>Reset</button></div>
    </section>
  );
}
