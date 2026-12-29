import React, { useState } from 'react';

const subjects = ['React', 'JavaScript', 'HTML & CSS', 'Problem solving'];

export default function MarksCalculator() {
  const [marks, setMarks] = useState(['82', '76', '91', '68']);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  function updateMark(index, value) {
    setMarks((current) => current.map((mark, markIndex) => markIndex === index ? value : mark));
    setResult(null);
    setError('');
  }

  function calculate(event) {
    event.preventDefault();
    const values = marks.map(Number);
    if (marks.some((mark) => mark.trim() === '') || values.some((mark) => !Number.isFinite(mark) || mark < 0 || mark > 100)) {
      setError('Enter a mark from 0 to 100 for every subject.');
      setResult(null);
      return;
    }
    const total = values.reduce((sum, mark) => sum + mark, 0);
    const average = total / values.length;
    setResult({ total, average, passed: values.every((mark) => mark >= 40) });
    setError('');
  }

  return (
    <section className="panel marks-panel" aria-labelledby="marks-heading">
      <div className="panel-heading"><div><span className="exercise-label">EXERCISE 03 · FORM STATE</span><h2 id="marks-heading">Marks calculator</h2></div><span className="panel-icon icon-marks" aria-hidden="true">Σ</span></div>
      <p className="panel-description">Enter each subject mark out of 100, then calculate your result.</p>
      <form onSubmit={calculate}>
        <div className="marks-fields">{subjects.map((subject, index) => <label className="mark-field" key={subject}><span>{subject}</span><div className="input-with-suffix"><input aria-label={`${subject} marks`} type="number" min="0" max="100" step="1" value={marks[index]} onChange={(event) => updateMark(index, event.target.value)} /><span>/ 100</span></div></label>)}</div>
        <div className="marks-actions"><p className="pass-rule">Pass requires 40+ in every subject.</p><button className="button-primary" type="submit">Calculate result <span aria-hidden="true">↗</span></button></div>
      </form>
      {error && <p className="form-error" role="alert">{error}</p>}
      {result && <div className="result-box" aria-live="polite"><div className="result-number"><span>Total marks</span><strong>{result.total}<small> / {subjects.length * 100}</small></strong></div><div className="result-number"><span>Average</span><strong>{result.average.toFixed(1)}<small> / 100</small></strong></div><div className={`result-badge ${result.passed ? 'result-pass' : 'result-fail'}`}>{result.passed ? 'PASS' : 'FAIL'}</div></div>}
    </section>
  );
}
