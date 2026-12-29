import React, { Component, useCallback, useEffect, useState } from 'react';

class ClassLifecycleCounter extends Component {
  state = { count: 0 };

  componentDidMount() {
    this.props.onLifecycle('componentDidMount() — class component mounted.');
  }

  componentDidUpdate(previousProps, previousState) {
    if (previousState.count !== this.state.count) {
      this.props.onLifecycle(`componentDidUpdate() — count changed to ${this.state.count}.`);
    }
  }

  componentWillUnmount() {
    this.props.onLifecycle('componentWillUnmount() — class component is leaving.');
  }

  render() {
    return <LifecycleCounterBody label="Class state" count={this.state.count} onChange={(value) => this.setState({ count: value })} />;
  }
}

function LifecycleCounterBody({ label, count, onChange }) {
  return (
    <div className="lifecycle-counter">
      <div className="lifecycle-count"><span>{label}</span><strong>{count}</strong></div>
      <div className="lifecycle-controls"><button type="button" className="small-control" onClick={() => onChange(count - 1)} aria-label="Decrease lifecycle count">−</button><button type="button" className="small-control small-control-primary" onClick={() => onChange(count + 1)} aria-label="Increase lifecycle count">+</button></div>
    </div>
  );
}

function HookLifecycleCounter({ onLifecycle }) {
  const [count, setCount] = useState(0);

  useEffect(() => {
    onLifecycle('useEffect(() => …, []) — function component mounted.');
    return () => onLifecycle('useEffect cleanup — function component is leaving.');
  }, [onLifecycle]);

  useEffect(() => {
    if (count > 0) onLifecycle(`useEffect([count]) — count changed to ${count}.`);
  }, [count, onLifecycle]);

  return <LifecycleCounterBody label="Hook state" count={count} onChange={setCount} />;
}

function LifecycleShowcase({ kind, visible, setVisible, event, setEvent }) {
  const isClass = kind === 'class';
  const name = isClass ? 'Class component' : 'Function + useEffect';
  const callback = useCallback((message) => setEvent(message), [setEvent]);

  return (
    <article className="lifecycle-card demo-card">
      <div className="demo-card-heading"><div><span className="demo-label">{isClass ? 'CLASS LIFECYCLE' : 'HOOK EQUIVALENT'}</span><h3>{name}</h3></div><span className={`demo-icon ${isClass ? 'class-icon' : 'effect-icon'}`} aria-hidden="true">{isClass ? 'C' : 'ƒ'}</span></div>
      <p className="demo-description">{isClass ? 'componentDidMount, componentDidUpdate, and componentWillUnmount.' : 'useEffect setup and cleanup mirror mount, update, and unmount.'}</p>
      <div className="lifecycle-methods">{(isClass ? ['componentDidMount()', 'componentDidUpdate()', 'componentWillUnmount()'] : ['useEffect(() => {}, [])', 'useEffect(() => {}, [count])', 'return () => cleanup']).map((method) => <span key={method}>{method}</span>)}</div>
      <div className="lifecycle-demo-slot">{visible ? (isClass ? <ClassLifecycleCounter onLifecycle={callback} /> : <HookLifecycleCounter onLifecycle={callback} />) : <div className="unmounted-state"><span aria-hidden="true">◌</span><p>Component is currently unmounted.</p><button type="button" className="button-secondary" onClick={() => setVisible(true)}>Mount component</button></div>}</div>
      {visible && <button className="unmount-button" type="button" onClick={() => setVisible(false)}>Unmount component</button>}
      <div className="lifecycle-log" aria-live="polite"><span className="log-dot" /><span>{event}</span></div>
    </article>
  );
}

export default LifecycleShowcase;
