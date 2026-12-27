import React, { useEffect, useMemo, useState } from 'react';
import StudentForm from './components/StudentForm.jsx';
import StudentList from './components/StudentList.jsx';
import { studentsApi } from './api/students.js';

export default function App() {
  const [students, setStudents] = useState([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [editingStudent, setEditingStudent] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [actionError, setActionError] = useState('');
  const [notice, setNotice] = useState('');

  async function loadStudents() {
    setLoading(true);
    setLoadError('');
    try {
      const records = await studentsApi.list();
      setStudents(Array.isArray(records) ? records : []);
    } catch (error) {
      setLoadError(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { void loadStudents(); }, []);

  const visibleStudents = useMemo(() => {
    const term = query.trim().toLowerCase();
    if (!term) return students;
    return students.filter((student) => [student.id, student.firstName, student.lastName, student.email].some((value) => String(value).toLowerCase().includes(term)));
  }, [students, query]);

  async function saveStudent(values) {
    setSaving(true);
    setActionError('');
    setNotice('');
    try {
      if (editingStudent) {
        const updated = await studentsApi.update(editingStudent.id, values);
        setStudents((current) => current.map((student) => student.id === updated.id ? updated : student));
        setNotice(`${updated.firstName} ${updated.lastName} was updated.`);
        setEditingStudent(null);
      } else {
        const created = await studentsApi.create(values);
        setStudents((current) => [created, ...current]);
        setNotice(`${created.firstName} ${created.lastName} was registered.`);
      }
      return true;
    } catch (error) {
      setActionError(error.message);
      return false;
    } finally {
      setSaving(false);
    }
  }

  async function deleteStudent(student) {
    const fullName = `${student.firstName} ${student.lastName}`;
    if (!window.confirm(`Delete ${fullName}'s student record?`)) return;
    setActionError('');
    setNotice('');
    try {
      await studentsApi.remove(student.id);
      setStudents((current) => current.filter((record) => record.id !== student.id));
      if (editingStudent?.id === student.id) setEditingStudent(null);
      setNotice(`${fullName}'s record was deleted.`);
    } catch (error) {
      setActionError(error.message);
    }
  }

  return (
    <div className="app-shell">
      <header className="topbar"><a className="brand" href="#top"><span className="brand-mark">S</span><span>student<span className="brand-light">/desk</span></span></a><div className="topbar-center"><span className="status-dot"/> REACT + SPRING BOOT <span className="topbar-divider">/</span> DAY 22</div><div className={`api-chip${loadError ? ' api-offline' : ''}`}><span/> {loadError ? 'API OFFLINE' : loading ? 'CONNECTING' : 'API READY'}</div></header>
      <main id="top">
        <section className="hero"><div><p className="eyebrow"><span/> STUDENT MANAGEMENT <span className="eyebrow-divider">/</span> EVALUATION PROJECT</p><h1>One place to<br/><em>manage it all.</em></h1><p className="hero-copy">A full student workflow connected to a Spring Boot REST API. Create, find, update, and remove records from one clean workspace.</p></div><div className="hero-art"><div className="hero-orbit orbit-a"/><div className="hero-orbit orbit-b"/><div className="hero-center">S</div><div className="art-label">STUDENT<br/>MANAGEMENT</div><div className="art-connection"><span/> API WORKSPACE</div></div></section>
        <section className="workspace"><div className="workspace-heading"><div><span className="section-kicker">YOUR WORKSPACE</span><h2>Student management</h2></div><div className="workspace-tools"><span className="api-base">/api/students</span><span className="workspace-note">Data from Spring Boot</span></div></div>
          {loadError && <div className="message message-error" role="alert"><span className="message-icon">!</span><div><strong>Could not load student records</strong><p>{loadError}</p><p className="backend-hint">Start the Day 13 student-service and ensure its database and Kafka dependencies are available, then retry.</p></div><button type="button" onClick={loadStudents}>Try again</button></div>}
          {notice && <div className="message message-success" role="status"><span className="message-icon">✓</span><span>{notice}</span><button type="button" onClick={() => setNotice('')} aria-label="Dismiss success message">×</button></div>}
          {actionError && <div className="message message-error action-message" role="alert"><span className="message-icon">!</span><span>{actionError}</span><button type="button" onClick={() => setActionError('')} aria-label="Dismiss error message">×</button></div>}
          <div className="workspace-grid"><StudentForm key={editingStudent?.id ?? 'new-student'} student={editingStudent} onSave={saveStudent} onCancel={() => setEditingStudent(null)} saving={saving}/><StudentList students={visibleStudents} query={query} onQueryChange={setQuery} onEdit={(student) => { setEditingStudent(student); setActionError(''); setNotice(''); }} onDelete={deleteStudent} loading={loading} loadError={loadError} onReload={loadStudents}/></div>
        </section>
      </main>
      <footer className="page-footer"><span><span className="footer-mark">S</span> Student Desk</span><span>Connected to the Spring Boot Student API <span className="footer-year">Evaluation mini-project</span></span></footer>
    </div>
  );
}
