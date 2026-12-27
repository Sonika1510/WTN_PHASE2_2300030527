export function TextField({ label, id, error, hint, ...props }) {
  return <div className="field"><label htmlFor={id}>{label}</label><input id={id} aria-invalid={Boolean(error)} aria-describedby={error ? `${id}-error` : hint ? `${id}-hint` : undefined} {...props} />{hint && !error && <small id={`${id}-hint`}>{hint}</small>}{error && <small className="field-error" id={`${id}-error`}>{error}</small>}</div>
}

export function SelectField({ label, id, children, ...props }) {
  return <div className="field"><label htmlFor={id}>{label}</label><select id={id} {...props}>{children}</select></div>
}

export function Button({ variant = 'primary', className = '', ...props }) {
  return <button className={`button button-${variant} ${className}`} {...props} />
}

export function PageHeading({ eyebrow, title, description, action }) {
  return <div className="page-heading"><div>{eyebrow && <p className="eyebrow">{eyebrow}</p>}<h1>{title}</h1>{description && <p className="page-description">{description}</p>}</div>{action}</div>
}

export function DataTable({ columns, rows, emptyTitle = 'Nothing to show yet', emptyText = 'There are no records here.' }) {
  if (!rows.length) return <div className="panel"><div className="empty-table"><h2>{emptyTitle}</h2><p>{emptyText}</p></div></div>
  return <div className="table-wrap"><table><thead><tr>{columns.map((column) => <th key={column.key} scope="col">{column.label}</th>)}</tr></thead><tbody>{rows.map((row, index) => <tr key={row.id ?? index}>{columns.map((column) => <td key={column.key} data-label={column.label}>{column.render ? column.render(row) : row[column.key]}</td>)}</tr>)}</tbody></table></div>
}
