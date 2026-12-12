import React,{useEffect,useRef,useState} from 'react';
import {useModalActivity} from './components';

export function CaseTicketPicker({projectId,featureId,documentId,rowId,api,authorized,onSaved,onCancel}){
 const [data,setData]=useState(null),[linked,setLinked]=useState(null),[selected,setSelected]=useState([]);
 const [caseOk,setCaseOk]=useState(false);
 const [keyword,setKeyword]=useState(''),[page,setPage]=useState(0),[error,setError]=useState(''),[busy,setBusy]=useState(false),[reload,setReload]=useState(0);
 const lock=useRef(false),alive=useRef(true);
 const close=useModalActivity(busy,selected.length>0);
 useEffect(()=>{alive.current=true;return()=>{alive.current=false;};},[]);
 useEffect(()=>{
  const controller=new AbortController();setData(null);setError('');
  const timer=setTimeout(()=>Promise.all([
   api.list(projectId,{keyword,page,size:20},{signal:controller.signal}),
   api.caseLinks(projectId,{featureId,documentId,rowId,size:1},{signal:controller.signal})
  ]).then(([choices,links])=>{if(!controller.signal.aborted){setData(choices);setLinked(links.linkedIds);setCaseOk(links.caseResultStatus==='OK');}}).catch(e=>{if(!controller.signal.aborted)setError(e.message);}),200);
  return()=>{clearTimeout(timer);controller.abort();};
 },[api,projectId,featureId,documentId,rowId,keyword,page,reload]);
 async function save(event){
  event.preventDefault();if(lock.current||!authorized||!data||!selected.length)return;
  lock.current=true;setBusy(true);setError('');
  try{await api.linkCases(projectId,{featureId,documentId,rowId,ticketIds:selected});if(alive.current)onSaved();}
  catch(e){if(alive.current)setError(e.message);}
  finally{lock.current=false;if(alive.current)setBusy(false);}
 }
 return <form className="case-ticket-picker" onSubmit={save} aria-busy={busy}>
  <p>Chọn các Ticket trong dự án để liên kết với testcase này. Ticket đã kết thúc vẫn được lưu trong danh sách; số trên nút chỉ đếm Ticket chưa kết thúc.</p>
  {caseOk&&<p role="status">Testcase đã OK: chỉ có thể gắn Bug hoặc QA đã kết thúc.</p>}
  <label>Tìm Ticket theo mã hoặc nội dung<input value={keyword} disabled={busy} onChange={e=>{setKeyword(e.target.value);setPage(0);}}/></label>
  {error&&<p role="alert">{error} <button type="button" className="cat-btn" disabled={busy} onClick={()=>setReload(n=>n+1)}>Tải lại danh sách</button></p>}
  {!data&&!error&&<p role="status">Đang tải Ticket…</p>}
  {data&&<><div className="case-ticket-choices">{data.items.map(item=>{
   const exists=linked?.includes(item.id);
   const blockedQa=caseOk&&item.type==='QA'&&!item.finalized;
   return <label key={item.id} className="case-ticket-choice"><input type="checkbox" checked={exists||selected.includes(item.id)} disabled={busy||exists||!authorized||blockedQa} onChange={e=>setSelected(old=>e.target.checked?[...old,item.id]:old.filter(id=>id!==item.id))}/><span><strong>{item.key}</strong> · {item.title}<small>{item.statusLabel||item.status}{exists?' · Đã liên kết':''}{blockedQa?' · QA chưa kết thúc; case đã OK':''}</small></span></label>;
  })}</div>{!data.items.length&&<p>Không tìm thấy Ticket phù hợp.</p>}
  {data.totalPages>1&&<div className="wi-actions"><button type="button" className="cat-btn" disabled={busy||!page} onClick={()=>setPage(n=>n-1)}>Trước</button><span>Trang {page+1}/{data.totalPages}</span><button type="button" className="cat-btn" disabled={busy||page+1>=data.totalPages} onClick={()=>setPage(n=>n+1)}>Tiếp</button></div>}</>}
  <div className="wi-actions"><span>Đã chọn thêm: {selected.length}</span><button type="submit" className="cat-btn cat-btn-mint" disabled={busy||!authorized||!data||!selected.length||selected.length>100}>{busy?'Đang lưu…':'Liên kết Ticket'}</button><button type="button" className="cat-btn" disabled={busy} onClick={close||onCancel}>Hủy</button></div>
 </form>;
}
