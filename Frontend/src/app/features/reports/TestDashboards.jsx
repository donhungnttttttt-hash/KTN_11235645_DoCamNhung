import React,{useEffect,useState,useRef} from 'react';
import {ticketLabel,ticketStateColor} from '../work-items/ticketWorkflow';
import {TableScroll} from '../../components/TableScroll';
import {statuses as issueStatuses} from '../work-items/data';
import './test-dashboards.css';
import {TestingTrend} from './TestingTrend';
import {BugStatusPie} from './BugStatusPie';

const iso=date=>date.toISOString().slice(0,10);
const today=()=>new Intl.DateTimeFormat('en-CA',{timeZone:'Asia/Ho_Chi_Minh',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date());
const ratio=(part,total)=>total?Math.round(1000*part/total)/10:0;
export function periodRange(months,date){
 if(months==='all')return {from:'1000-01-01',to:date};
 const end=new Date(date+'T00:00:00Z'),start=new Date(end),day=start.getUTCDate();
 start.setUTCDate(1);start.setUTCMonth(start.getUTCMonth()-Number(months));
 const last=new Date(Date.UTC(start.getUTCFullYear(),start.getUTCMonth()+1,0)).getUTCDate();
 start.setUTCDate(Math.min(day,last));
 return {from:iso(start),to:iso(end)};
}
function CountedSegment({segment:s,total}){
 const segment=useRef(null),text=useRef(null),[fits,setFits]=useState(false);
 useEffect(()=>{
  const measure=()=>setFits(segment.current.clientWidth>=text.current.offsetWidth+12);
  measure();
  if(typeof ResizeObserver==='undefined')return;
  const observer=new ResizeObserver(measure);observer.observe(segment.current);
  return()=>observer.disconnect();
 },[s.value]);
 return <span ref={segment} className="test-analytics-counted-segment" title={`${s.label}: ${s.value}`} style={{width:`${total?100*s.value/total:0}%`,background:s.color,color:s.textColor||'#fff'}}><b ref={text} aria-hidden="true" style={{visibility:fits?'visible':'hidden'}}>{s.value}</b></span>;
}
function Bar({label,total,segments,max=total,progress,showCounts=false}){
 return <div className="test-analytics-bar" title={showCounts?label:undefined} role={progress==null?'img':'progressbar'} aria-label={label} aria-valuenow={progress} aria-valuemin={progress==null?undefined:0} aria-valuemax={progress==null?undefined:100}><div className="test-analytics-fill" style={{width:`${ratio(total,max)}%`}}>{segments.map((s,i)=>showCounts?<CountedSegment key={i} segment={s} total={total}/>:<span key={i} title={s.label?`${s.label}: ${s.value}`:undefined} style={{width:`${total?100*s.value/total:0}%`,background:s.color}}/>)}</div></div>;
}
function FeatureProgress({feature:f,detailed}){
 const segments=[
  {label:'OK',value:Number(f.ok)||0,color:'var(--color-result-ok)'},
  {label:'NG',value:Number(f.ng)||0,color:'var(--color-result-ng)'},
  {label:'Pending',value:Number(f.pending)||0,color:'var(--color-result-pending)'},
  {label:'Fixed',value:Number(f.fixed)||0,color:'var(--color-result-fixed)'},
  {label:'NA',value:Number(f.na)||0,color:'var(--color-result-na)'},
  {label:'Chưa test',value:Math.max(0,f.caseCount-f.testedCaseCount),color:'var(--color-result-not-run)'}
 ];
 return <div className="test-analytics-row"><div className="test-analytics-row-heading"><strong>{f.name}</strong><span>{f.testedCaseCount} / {f.caseCount} case · <span>{Math.round((f.progressPercent||0)*100)/100}%</span></span></div>
  <Bar label={`Tiến độ ${f.name}`} progress={f.progressPercent||0} total={f.caseCount} segments={detailed?segments:[{label:'Đã test',value:f.testedCaseCount,color:'#11867b'},{label:'Chưa test',value:Math.max(0,f.caseCount-f.testedCaseCount),color:'#e5efee'}]}/>
  {detailed&&<div className="test-analytics-legend test-analytics-cycle-legend">{segments.filter(s=>!['Fixed','NA'].includes(s.label)||s.value>0).map(s=><span key={s.label}><i aria-hidden="true" style={{background:s.color}}/>{s.label}: {s.value}</span>)}</div>}
 </div>;
}
function Panel({title,actions,children,className=''}){return <section className={`test-analytics-panel ${className}`}><div className="test-analytics-panel-heading"><h2>{title}</h2>{actions}</div>{children}</section>;}

export function TestDashboards({projectId,featureId='',api,summary,revision=0}){
 const [detailedProgress,setDetailedProgress]=useState(false);
 const [preset,setPreset]=useState('1'),[range,setRange]=useState(()=>periodRange('1',today())),[data,setData]=useState(null),[error,setError]=useState(''),[retry,setRetry]=useState(0),[returnPage,setReturnPage]=useState(0),[kind,setKind]=useState('');
 const {from,to}=range;
 const validRange=!!from&&!!to&&from<=to;
 function choosePeriod(value){setPreset(value);setRange(periodRange(value,today()));}
 function changeDate(key,value){setPreset(key==='to'&&preset==='all'?'all':'');setRange(current=>({...current,[key]:value}));}
 useEffect(()=>{
  const abort=new AbortController();setData(null);setError('');setReturnPage(0);
  if(!validRange)return()=>abort.abort();
  api.analytics(projectId,{featureId,from,to},{signal:abort.signal}).then(value=>{if(!abort.signal.aborted)setData(value);}).catch(e=>{if(!abort.signal.aborted)setError(e.message||'Không tải được dashboard.');});
  return()=>abort.abort();
 },[projectId,featureId,from,to,validRange,api,revision,retry]);
 const features=(summary.features||[]).filter(f=>!featureId||String(f.id)===String(featureId)),bugs=Object.values((summary.issues||[]).filter(x=>x.type==='BUG').reduce((all,x)=>{const label=x.ticketState?ticketLabel(x):issueStatuses.find(s=>s.id===String(x.status).toLowerCase())?.label||x.status;all[label]={label,total:(all[label]?.total||0)+Number(x.total),color:ticketStateColor(x.ticketState,x.closureReason)};return all;},{}));
 const activity=data?.activity||[],returns=data?.returns||[],filtered=returns.filter(x=>!kind||x.kind===kind);
 const maxTested=Math.max(1,...activity.map(x=>x.tested));
 return <div className="test-analytics">
  <div className="test-analytics-grid">
   <Panel title="Tiến độ test các đợt kiểm thử" actions={<div className="test-analytics-view-toggle" role="group" aria-label="Cách xem tiến độ"><button type="button" aria-pressed={!detailedProgress} onClick={()=>setDetailedProgress(false)}>Tổng quan</button><button type="button" aria-pressed={detailedProgress} onClick={()=>setDetailedProgress(true)}>Chi tiết</button></div>}>
    {features.map(f=><FeatureProgress key={f.id} feature={f} detailed={detailedProgress}/>)}
    {!features.length&&<p>Chưa có đợt kiểm thử.</p>}
   </Panel>
   <Panel title="Số lượng lỗi theo trạng thái">
    <BugStatusPie items={bugs}/>
   </Panel>
  </div>
   <Panel className="test-analytics-member-panel" title="Case đã test theo thành viên">
  <div className="test-analytics-period"><strong>Kỳ hoạt động</strong><div className="test-analytics-date-range"><input aria-label="Từ ngày" type="date" value={preset==='all'?'':from} max={to||undefined} onChange={e=>changeDate('from',e.target.value)}/><span aria-hidden="true">~</span><input aria-label="Đến ngày" type="date" value={to} min={preset==='all'?undefined:from||undefined} onChange={e=>changeDate('to',e.target.value)}/></div><div className="test-analytics-range-presets" role="group" aria-label="Chọn nhanh kỳ hoạt động">{[['all','Toàn bộ'],['1','1 tháng'],['3','3 tháng'],['6','6 tháng']].map(([value,label])=><button key={value} type="button" aria-pressed={preset===value} onClick={()=>choosePeriod(value)}>{label}</button>)}</div></div>
  {!validRange&&<p role="alert">Chọn ngày bắt đầu không sau ngày kết thúc.</p>}
  {error&&<p role="alert">{error} <button type="button" className="cat-btn" onClick={()=>setRetry(x=>x+1)}>Tải lại dashboard</button></p>}
  {validRange&&!data&&!error&&<p role="status">Đang tải hoạt động kiểm thử…</p>}
    <div className="test-analytics-legend"><span className="test-analytics-red"><i style={{background:'#d98282'}}/>Số case NG</span><span><i style={{background:'#11867b'}}/>Case chưa có Bug</span></div>
    <div className="test-analytics-members-scroll"><div className="test-analytics-members">{activity.map(m=><div className="test-analytics-member-row" key={m.actorId}><strong className="test-analytics-member-name">{m.actorName}</strong><div className="test-analytics-member-values"><span>{m.tested} case đã test</span></div><Bar label={`${m.actorName}: ${m.tested} case đã test, ${m.defective} case có lỗi`} total={m.tested} max={maxTested} showCounts segments={[{label:'Case c\u00f3 Bug',value:m.defective,color:'#d98282',textColor:'#352020'},{label:'Case ch\u01b0a c\u00f3 Bug',value:m.tested-m.defective,color:'#11867b'}]}/></div>)}</div></div>
    {data&&!activity.length&&<p>Chưa ghi nhận hoạt động test trong kỳ này.</p>}
   </Panel>
  {data&&<>
   <Panel title="Số case OK và NG theo thời gian"><TestingTrend key={from+'/'+to+'/'+featureId} rows={data.trend||[]} from={from} to={to}/></Panel>
   <Panel title="Lỗi mở lại & tester trả lại">
    <div className="test-analytics-return-counts"><div><strong>{new Set(returns.filter(x=>x.kind==='reopened').map(x=>x.ticketId)).size}</strong><span>Ticket mở lại sau Fixed</span></div><div><strong>{new Set(returns.filter(x=>x.kind==='rejected').map(x=>x.ticketId)).size}</strong><span>Ticket bị tester trả lại</span></div></div>
    <p>{new Set(returns.map(x=>x.ticketId)).size} ticket khác nhau · {returns.length} lần mở lại/trả lại</p>
    <label className="test-analytics-return-filter">Loại sự kiện<select value={kind} onChange={e=>{setKind(e.target.value);setReturnPage(0);}}><option value="">Tất cả</option><option value="reopened">Mở lại sau Fixed</option><option value="rejected">Tester trả lại</option></select></label>
    <TableScroll label="Ticket mở lại và trả lại"><table><thead><tr><th>Ticket</th><th>Phân loại</th><th>Người thực hiện</th><th>Thời gian</th></tr></thead><tbody>{filtered.slice(returnPage*10,returnPage*10+10).map(x=><tr key={x.id}><td><strong>#{x.ticketNo}</strong> {x.title}</td><td>{x.kind==='reopened'?'Mở lại sau Fixed':'Tester trả lại'}</td><td>{x.actorName||'—'}</td><td>{x.occurredAt?new Date(x.occurredAt).toLocaleString('vi-VN',{timeZone:'Asia/Ho_Chi_Minh'}):'—'}</td></tr>)}{!filtered.length&&<tr><td colSpan={4}>Không có sự kiện phù hợp trong kỳ.</td></tr>}</tbody></table></TableScroll>
    {filtered.length>10&&<nav className="management-pager" aria-label="Phân trang lịch sử lỗi"><button type="button" className="cat-btn" disabled={!returnPage} onClick={()=>setReturnPage(x=>x-1)}>Trước</button><span>{returnPage+1}/{Math.ceil(filtered.length/10)}</span><button type="button" className="cat-btn" disabled={(returnPage+1)*10>=filtered.length} onClick={()=>setReturnPage(x=>x+1)}>Sau</button></nav>}
   </Panel>
  </>}
 </div>;
}
