import React from 'react';

export function MetricTable({label,rows,groupLabel='Nhóm'}) {
 return <div className="admin-metric-table" role="group" aria-label={label}><table><thead><tr><th>{groupLabel}</th><th>Số lượng</th></tr></thead><tbody>{rows.map(r=><tr key={r.key??r.label}><th scope="row">{r.label}</th><td>{r.value??'Chưa có dữ liệu'}</td></tr>)}</tbody></table>{!rows.length&&<p>Chưa có dữ liệu.</p>}</div>;
}
