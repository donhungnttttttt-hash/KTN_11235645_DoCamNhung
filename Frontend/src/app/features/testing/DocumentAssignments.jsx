import React,{useEffect,useRef,useState} from 'react';
import {featuresApi} from '../../services/api/features';
import {useDialogFocus} from '../../hooks/useDialogFocus';
import {requestKey} from './testingState';
import {useConfirmation} from '../../components/ConfirmationDialog';

function compactRanges(positions){
  const ranges=[];
  for(let i=0;i<positions.length;i++){
    const start=positions[i];let end=start;
    while(positions[i+1]===end+1)end=positions[++i];
    ranges.push(start===end?String(start):`${start}-${end}`);
  }
  return ranges.join(', ');
}

export function DocumentAssignments({projectId,documentId,data,onClose,onSaved}) {
  const [range,setRange]=useState(''),[notice,setNotice]=useState('');
  const [current,setCurrent]=useState(()=>({version:data.document.version,items:data.assignments||data.rows}));
  const [busy,setBusy]=useState(false),[error,setError]=useState(''),[conflict,setConflict]=useState(false);
  const {ask,confirmation}=useConfirmation(`${projectId}/${documentId}`);
  const lock=useRef(false),key=useRef(requestKey()),live=useRef(true),inputRef=useRef(null),focus=useDialogFocus(onClose,busy||!!confirmation);
  useEffect(()=>{live.current=true;return()=>{live.current=false;};},[]);
  useEffect(()=>{setCurrent({version:data.document.version,items:data.assignments||data.rows});},[data]);
  const byRow=new Map(current.items.map(row=>[row.rowId,row])),groups=new Map();
  data.rows.forEach((row,index)=>{
    const assignment=byRow.get(row.rowId);
    if(!assignment?.assigneeUserId)return;
    if(!groups.has(assignment.assigneeUserId))groups.set(assignment.assigneeUserId,{name:assignment.assigneeName||'Thành viên',positions:[]});
    groups.get(assignment.assigneeUserId).positions.push(index+1);
  });
  const ownRows=current.items.filter(row=>row.assigneeUserId===data.selfUserId).map(row=>row.rowId);
  function parse(value){
    if(!value.trim())return [];
    const positions=new Set();
    for(const part of value.split(',')){
      const match=part.trim().match(/^(\d+)(?:\s*-\s*(\d+))?$/);
      if(!match)throw new Error('Nhập thứ tự case như 1-40, 45, 50-60.');
      const start=Number(match[1]),end=Number(match[2]||match[1]);
      if(start<1||end<start||end>data.rows.length)throw new Error('Phạm vi nằm ngoài số case của file.');
      for(let n=start;n<=end;n++)positions.add(n);
    }
    return [...positions].sort((a,b)=>a-b).map(n=>data.rows[n-1].rowId);
  }
  async function submit(rowIds,releasing=false){
    if(lock.current||conflict)return;setError('');setNotice('');
    lock.current=true;setBusy(true);
    try{
      const saved=await featuresApi.claim(projectId,documentId,{expectedVersion:current.version,requestKey:key.current,rowIds});
      if(live.current){
        setCurrent(saved);setRange('');setNotice(releasing?'Đã nhả các case của bạn.':'Phân công thành công.');key.current=requestKey();
        try{await onSaved(saved);}catch{if(live.current)setError('Phân công đã lưu, nhưng chưa tải lại được bảng case.');}
      }
    }
    catch(err){if(live.current){setError(err.message||'Chưa lưu được phân công. Phạm vi được giữ lại.');setConflict(err.status===409);}}
    finally{lock.current=false;if(live.current){setBusy(false);requestAnimationFrame(()=>inputRef.current?.focus());}}
  }
  function save(event){
    event.preventDefault();if(lock.current||conflict||!range.trim())return;
    let selected;try{selected=new Set([...ownRows,...parse(range)]);}catch(err){setError(err.message);return;}
    return submit(data.rows.filter(row=>selected.has(row.rowId)).map(row=>row.rowId));
  }
  async function release(){
    if(await ask({title:'Nhả các case đã nhận?',message:'Các case bạn đang nhận sẽ trở về chưa phân công. Kết quả test và phân công của người khác được giữ nguyên.',confirmLabel:'Nhả case'})){
      key.current=requestKey();await submit([],true);
    }
  }
  async function reload(){
    setBusy(true);
    try{const latest=await featuresApi.assignments(projectId,documentId);if(live.current){setCurrent(latest);key.current=requestKey();setConflict(false);setError('');setNotice('Đã tải phân công mới; giữ phạm vi bạn đang nhập. Kiểm tra lại trước khi lưu.');}}
    catch(err){if(live.current)setError(err.message||'Chưa tải được phiên bản mới.');}
    finally{if(live.current)setBusy(false);}
  }
  return <div className="ex-modal"><section ref={focus} role="dialog" aria-modal="true" aria-label="Phân công test case" className="td-case-dialog testing-form" tabIndex={-1}>
    <header><h2>Phân công test case</h2><button className="cat-btn" disabled={busy} onClick={onClose}>Đóng</button></header>
    <form className="testing-fields" onSubmit={save}>
      <section aria-label="Phân công hiện tại" className="testing-assignment-summary"><h3>Phân công hiện tại</h3>
        {groups.size?<ul>{[...groups].map(([id,group])=><li key={id}><strong>{group.name}{id===data.selfUserId?' (Bạn)':''}</strong><span>Case {compactRanges(group.positions)}</span></li>)}</ul>:<p>Chưa có người nhận case.</p>}
      </section>
      <p>Nhập thứ tự case trong file (1–{data.rows.length}) để nhận thêm bằng tài khoản đang đăng nhập. Các case đã nhận được giữ nguyên.</p>
      <label>Phạm vi case<input ref={inputRef} data-dialog-initial-focus value={range} onChange={e=>{setRange(e.target.value);setNotice('');key.current=requestKey();}} disabled={busy} placeholder="1-40, 45, 50-60"/></label>
      {notice&&<p role="status" className="testing-assignment-success">{notice}</p>}
      {error&&<p role="alert" className="td-error">{error}</p>}
      {conflict&&<button type="button" className="cat-btn" disabled={busy} onClick={reload}>Tải phiên bản mới, giữ lựa chọn</button>}
      <div className="testing-assignment-actions">{ownRows.length>0&&<button type="button" className="cat-btn" disabled={busy||conflict} onClick={release}>Nhả các case của tôi</button>}<button className="cat-btn cat-btn-mint" disabled={busy||conflict||!range.trim()}>{busy?'Đang lưu…':'Lưu phân công'}</button></div>
    </form>
    {confirmation}
  </section></div>;
}
