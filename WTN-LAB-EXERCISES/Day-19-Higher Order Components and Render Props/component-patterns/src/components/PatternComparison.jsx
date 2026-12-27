import React from 'react';

const comparisons = [
  { name: 'Normal component', tag: 'DIRECT', color: 'sage', summary: 'Receives props and renders its own UI.', example: '<StudentSummary student={student} />', note: 'Best for focused, reusable interface pieces.' },
  { name: 'Higher Order Component', tag: 'WRAPPER', color: 'violet', summary: 'A function takes a component and returns an enhanced component.', example: 'withLogger(StudentList)', note: 'Useful for sharing behavior across components.' },
  { name: 'Render Props', tag: 'CALLBACK', color: 'amber', summary: 'A component provides state or behavior to a render function.', example: '<RenderCounter>{state => …}</RenderCounter>', note: 'Useful when the consumer should shape the UI.' },
];

export default function PatternComparison() {
  return (
    <div className="comparison-grid">{comparisons.map((pattern, index) => <article className="comparison-card" key={pattern.name}><div className="comparison-top"><span className={`comparison-number ${pattern.color}`}>0{index + 1}</span><span className="comparison-tag">{pattern.tag}</span></div><h3>{pattern.name}</h3><p>{pattern.summary}</p><code>{pattern.example}</code><span className="comparison-note">{pattern.note}</span></article>)}</div>
  );
}
