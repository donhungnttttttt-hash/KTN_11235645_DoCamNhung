import React,{useState} from 'react';

const DAY=86400000;
const timestamp=day=>Date.parse(`${day}T00:00:00Z`);
const iso=time=>new Date(time).toISOString().slice(0,10);
const display=day=>day.split('-').reverse().join('/');
const series=[{key:'ok',name:'Case OK',color:'#11867b'},{key:'ng',name:'Case NG',color:'#d34646',dashed:true}];
const emptyDay=day=>({day,ok:0,ng:0});
// Preserve real day spacing without allocating centuries of empty dates for All.
export function trendPoints(rows,from,to){
 if(!rows.length)return [];
 const sorted=[...rows].sort((a,b)=>a.day.localeCompare(b.day));
 const start=from==='1000-01-01'?timestamp(sorted[0].day):timestamp(from),end=timestamp(to);
 const points=new Map();
 const zero=time=>{if(time>=start&&time<=end)points.set(iso(time),emptyDay(iso(time)));};
 zero(start);zero(end);
 sorted.forEach(row=>{zero(timestamp(row.day)-DAY);zero(timestamp(row.day)+DAY);});
 sorted.forEach(row=>{if(timestamp(row.day)>=start&&timestamp(row.day)<=end)points.set(row.day,{...emptyDay(row.day),...row});});
 return [...points.values()].sort((a,b)=>a.day.localeCompare(b.day));
}
export function TestingTrend({rows=[],from,to}){
 const [selected,setSelected]=useState(null);
 const points=trendPoints(rows,from,to);
 if(!points.length)return <p>Chưa có dữ liệu lỗi hoặc kết quả test trong kỳ này.</p>;
 const max=Math.max(1,...points.flatMap(r=>series.map(s=>Number(r[s.key])))),ceiling=Math.ceil(max/4)*4;
 const start=timestamp(points[0].day),end=timestamp(points.at(-1).day);
 const x=day=>start===end?470:58+(timestamp(day)-start)/(end-start)*824,y=value=>260-Number(value)/ceiling*220;
 const ticks=[...new Set(Array.from({length:5},(_,i)=>iso(start+Math.round((end-start)/DAY*i/4)*DAY)))];
 function hover(event){
  const svg=event.currentTarget,matrix=svg.getScreenCTM();
  if(!matrix)return;
  const cursor=svg.createSVGPoint();cursor.x=event.clientX;cursor.y=event.clientY;
  const local=cursor.matrixTransform(matrix.inverse());
  if(local.x<58||local.x>882||local.y<40||local.y>260){setSelected(null);return;}
  const day=iso(start+Math.round((local.x-58)/824*(end-start)/DAY)*DAY);
  setSelected(points.find(p=>p.day===day)||emptyDay(day));
 }
 return <div className="testing-trend">
  <div className="test-analytics-legend">{series.map(s=><span key={s.key}><i style={{background:s.color}}/>{s.name}</span>)}</div>
  <div className="testing-trend-tooltip" aria-live="polite">{selected?[display(selected.day),...series.map(s=>`${s.name}: ${selected[s.key]}`)].join(' · '):'\u00a0'}</div>
  <div className="testing-trend-scroll"><svg viewBox="0 0 940 310" role="img" aria-label="Số case OK và NG theo ngày" onPointerMove={hover} onPointerLeave={()=>setSelected(null)} onBlur={event=>{if(!event.currentTarget.contains(event.relatedTarget))setSelected(null);}}>
   {[0,1,2,3,4].map(i=><g key={i}><line x1="58" x2="882" y1={y(i*ceiling/4)} y2={y(i*ceiling/4)} stroke="#dce7e5"/><text x="46" y={y(i*ceiling/4)+4} textAnchor="end">{i*ceiling/4}</text></g>)}
   {ticks.map(day=><text key={day} x={x(day)} y="288" textAnchor="middle">{display(day)}</text>)}
   {series.map(s=><g key={s.key}><polyline fill="none" stroke={s.color} strokeWidth="1.5" vectorEffect="non-scaling-stroke" strokeDasharray={s.dashed?'5 3':undefined} points={points.map(r=>`${x(r.day)},${y(r[s.key])}`).join(' ')}/>{points.map(r=><circle key={r.day} cx={x(r.day)} cy={y(r[s.key])} r="2.5" fill={s.color} tabIndex={0} aria-label={`${display(r.day)} · ${s.name}: ${r[s.key]}`} onMouseEnter={()=>setSelected(r)} onFocus={()=>setSelected(r)}><title>{display(r.day)} · {s.name}: {r[s.key]}</title></circle>)}</g>)}
   {selected&&<g className="testing-trend-hover" pointerEvents="none" aria-hidden="true">
    <line className="testing-trend-crosshair" x1={x(selected.day)} x2={x(selected.day)} y1="40" y2="260" stroke="#939b9a" strokeWidth="1" vectorEffect="non-scaling-stroke"/>
    {series.map(s=><circle key={s.key} cx={x(selected.day)} cy={y(selected[s.key])} r="4" fill={s.color} stroke="#fff" strokeWidth="1.5"/>)}
    <g transform={`translate(${x(selected.day)>700?x(selected.day)-168:x(selected.day)+12},44)`}>
     <rect width="156" height={34+series.length*19} rx="6" fill="#fff" stroke="#cbd5d3"/>
     <text x="12" y="19" fontWeight="600">{display(selected.day)}</text>
     {series.map((s,i)=><text key={s.key} x="12" y={41+i*19}>{s.name}: {selected[s.key]}</text>)}
    </g>
   </g>}
  </svg></div>
 </div>;
}
