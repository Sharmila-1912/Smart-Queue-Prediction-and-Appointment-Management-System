export const Stat = ({ label, value }) => <div className="stat"><b>{value ?? '–'}</b><span>{label}</span></div>
export const Badge = ({ s, e }) => <span className={'badge ' + (e ? 'em' : s)}>{e ? 'EMERGENCY' : s}</span>
