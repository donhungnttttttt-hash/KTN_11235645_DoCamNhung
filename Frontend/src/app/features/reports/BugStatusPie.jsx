import React,{useId,useState} from 'react';

const point=(angle,r=110)=>[140+Math.cos(angle)*r,120+Math.sin(angle)*r];
const arc=(start,end)=>`M${point(start).join(',')} A110,110 0 ${end-start>Math.PI?1:0},1 ${point(end).join(',')} L${point(end,70).join(',')} A70,70 0 ${end-start>Math.PI?1:0},0 ${point(start,70).join(',')} Z`;
const percent=(part,total)=>Math.round(part/total*1000)/10;
const dark=color=>{const hex=color.replace('#','');return [0,2,4].reduce((n,i)=>n+parseInt(hex.slice(i,i+2),16),0)<390;};

export function BugStatusPie({items}){
 const id=useId().replace(/:/g,''),[active,setActive]=useState(null);
 const slices=items.filter(item=>item.total>0).sort((a,b)=>b.total-a.total),total=slices.reduce((sum,item)=>sum+item.total,0);
 if(!total)return <p>Chưa có lỗi trong phạm vi này.</p>;
 let angle=-Math.PI/2;
 const segments=slices.map((s,i)=>{const start=angle;angle+=s.total/total*Math.PI*2;return {...s,index:i,path:arc(start,angle),center:point((start+angle)/2,90)};});
 const selected=segments.find(s=>s.label===active);
 return <div className="test-analytics-pie">
  <svg viewBox="0 0 280 260" role="img" aria-label={`Số lượng lỗi theo trạng thái: ${slices.map(s=>`${s.label}: ${s.total}`).join('; ')}`} onMouseLeave={()=>setActive(null)}>
   <defs>
    <filter id={`${id}-shadow`} x="-30%" y="-30%" width="160%" height="180%"><feGaussianBlur stdDeviation="6"/></filter>
    {segments.map(s=><linearGradient key={s.label} id={`${id}-${s.index}`} x1="0" y1="0" x2="0" y2="1"><stop offset="0" stopColor={s.color}/><stop offset="1" stopColor={s.color} stopOpacity=".88"/></linearGradient>)}
   </defs>
   <ellipse cx="140" cy="222" rx="98" ry="13" fill="#173e36" opacity=".16" filter={`url(#${id}-shadow)`}/>
   <g transform="translate(0 36) scale(1 .84)" className="test-analytics-donut-depth" aria-hidden="true" pointerEvents="none">
    {segments.map(s=>segments.length===1?<circle key={s.label} cx="140" cy="120" r="90" fill="none" stroke={s.color} strokeWidth="40"/>:<path key={s.label} d={s.path} fill={s.color}/>)}
   </g>
   <g transform="translate(0 24) scale(1 .84)">
    {segments.map(s=>{
     const title=`${s.label}: ${s.total} lỗi (${percent(s.total,total)}%)`,props={tabIndex:0,'aria-label':title,onMouseEnter:()=>setActive(s.label),onFocus:()=>setActive(s.label),onBlur:()=>setActive(null)};
     return <g key={s.label} className="test-analytics-donut-slice" opacity={selected&&selected.label!==s.label?0.65:1}>
      {segments.length===1?<circle cx="140" cy="120" r="90" fill="none" stroke={`url(#${id}-${s.index})`} strokeWidth="40" {...props}><title>{title}</title></circle>:<path d={s.path} fill={`url(#${id}-${s.index})`} stroke="#fff" strokeWidth="1.5" {...props}><title>{title}</title></path>}
     </g>;
    })}
   </g>
   {segments.filter(s=>percent(s.total,total)>=7).map(s=><text key={s.label} x={s.center[0]} y={s.center[1]*.84+24} dy=".35em" textAnchor="middle" className="test-analytics-donut-value" style={{fill:dark(s.color)?'#fff':'#173c35'}} pointerEvents="none" aria-hidden="true">{s.total}</text>)}
   <g className="test-analytics-donut-total" textAnchor="middle" aria-label={selected?`${selected.label}: ${selected.total} lỗi`:`Tổng: ${total} lỗi`} pointerEvents="none">
    <text x="140" y="127" className="test-analytics-donut-number">{selected?selected.total:total}</text>
    <text x="140" y="149" className="test-analytics-donut-caption">{selected?`${percent(selected.total,total)}% tổng lỗi`:'Tổng lỗi'}</text>
   </g>
  </svg>
  <div className="test-analytics-pie-details"><ul>{segments.map(s=><li key={s.label}><button type="button" className={active===s.label?'is-active':''} onMouseEnter={()=>setActive(s.label)} onMouseLeave={()=>setActive(null)} onFocus={()=>setActive(s.label)} onBlur={()=>setActive(null)} aria-label={`${s.label}: ${s.total} lỗi, ${percent(s.total,total)}%`}><i aria-hidden="true" style={{background:s.color}}/><span>{s.label}</span><strong>{s.total}</strong><span>{percent(s.total,total)}%</span></button></li>)}</ul></div>
 </div>;
}
