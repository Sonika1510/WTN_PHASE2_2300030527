import React, { useEffect, useState } from 'react';

const emptyForm = { firstName: '', lastName: '', email: '' };

export default function StudentForm({ student, onSave, onCancel, saving }) {
  const [values, setValues] = useState(student ? { firstName: student.firstName, lastName: student.lastName, email: student.email } : emptyForm);
  const [errors, setErrors] = useState({});
  const isEditing = Boolean(student);

  useEffect(() => {
    setValues(student ? { firstName: student.firstName, lastName: student.lastName, email: student.email } : emptyForm);
    setErrors({});
  }, [student]);

  function change(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: '' }));
  }

  async function submit(event) {
    event.preventDefault();
    const nextErrors = {};
    if (!values.firstName.trim()) nextErrors.firstName = 'Enter a first name.';
    if (!values.lastName.trim()) nextErrors.lastName = 'Enter a last name.';
    if (!values.email.trim()) nextErrors.email = 'Enter an email address.';
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(values.email.trim())) nextErrors.email = 'Enter a valid email address.';
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) return;

    const saved = await onSave({
      firstName: values.firstName.trim(),
      lastName: values.lastName.trim(),
      email: values.email.trim(),
    });
    if (saved && !isEditing) setValues(emptyForm);
  }

  return (
    <section className="form-panel" aria-labelledby="student-form-title">
      <div className="panel-heading"><div><span className="section-kicker">{isEditing ? 'EDIT RECORD' : 'NEW RECORD'}</span><h2 id="student-form-title">{isEditing ? 'Update student' : 'Register a student'}</h2></div><span className="form-step">01 <i/> PROFILE</span></div>
      <p className="panel-description">Add the student details used by the Spring Boot service.</p>
      <form className="student-form" onSubmit={submit} noValidate>
        <div className="name-fields"><label className="field-label">First name<input name="firstName" value={values.firstName} onChange={change} placeholder="e.g. Maya" autoComplete="given-name" aria-invalid={Boolean(errors.firstName)} />{errors.firstName && <small role="alert">{errors.firstName}</small>}</label><label className="field-label">Last name<input name="lastName" value={values.lastName} onChange={change} placeholder="e.g. Iyer" autoComplete="family-name" aria-invalid={Boolean(errors.lastName)} />{errors.lastName && <small role="alert">{errors.lastName}</small>}</label></div>
        <label className="field-label">Email address<input name="email" type="email" value={values.email} onChange={change} placeholder="student@example.edu" autoComplete="email" aria-invalid={Boolean(errors.email)} />{errors.email && <small role="alert">{errors.email}</small>}</label>
        <div className="form-actions">{isEditing && <button className="cancel-button" type="button" onClick={onCancel} disabled={saving}>Cancel</button>}<button className="save-button" type="submit" disabled={saving}>{saving ? <><span className="button-spinner"/> Saving…</> : <>{isEditing ? 'Save changes' : 'Add student'} <span aria-hidden="true">↗</span></>}</button></div>
      </form>
      <div className="api-contract"><span className="contract-dot"/><span>Spring model fields: <b>firstName</b>, <b>lastName</b>, <b>email</b></span></div>
    </section>
  );
}
