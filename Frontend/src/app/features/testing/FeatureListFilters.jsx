import {UnifiedSelect} from '../../components/UnifiedSelect';
import {RotateCcw} from 'lucide-react';
import React, {useEffect,useId,useRef,useState} from 'react';

export const defaultFeatureFilters = {keyword:'',archived:false,createdFrom:'',createdTo:'',sort:'created-desc'};

export function FeatureListFilters({onChange,busy}) {
  const [draft,setDraft]=useState(defaultFeatureFilters);
  const applied=useRef(defaultFeatureFilters),immediate=useRef(false),errorId=useId();
  const outsideDateBounds=[draft.createdFrom,draft.createdTo].some(value=>value&&(value<'1000-01-01'||value>'9999-12-31'));
  const error=outsideDateBounds?'Nhập ngày hợp lệ từ năm 1000 đến năm 9999.':
    draft.createdFrom&&draft.createdTo&&draft.createdFrom>draft.createdTo?'Ngày bắt đầu không được sau ngày kết thúc.':'';

  useEffect(()=>{
    if(busy||error)return;
    const next={...draft,keyword:draft.keyword.trim()};
    if(Object.keys(next).every(key=>next[key]===applied.current[key]))return;
    const publish=()=>{applied.current=next;onChange(next);};
    if(immediate.current){publish();return;}
    const timer=setTimeout(publish,300);
    return()=>clearTimeout(timer);
  },[draft,busy,error,onChange]);

  function change(name,value){
    immediate.current=name!=='keyword';
    setDraft(current=>({...current,[name]:value}));
  }
  function clear(){immediate.current=true;setDraft({...defaultFeatureFilters});}
  return <form className="testing-feature-filters" aria-label="Bộ lọc Đợt kiểm thử" onSubmit={event=>event.preventDefault()}>
    <div className="testing-feature-filter-fields">
      <label className="testing-feature-keyword">Tìm Đợt kiểm thử<input type="search" placeholder="Tên, môi trường hoặc mô tả" maxLength={200} value={draft.keyword} disabled={busy} onChange={e=>change('keyword',e.target.value)}/></label>
      <label>Tạo từ ngày<input type="date" min="1000-01-01" max="9999-12-31" value={draft.createdFrom} disabled={busy} aria-describedby={error?errorId:undefined} aria-invalid={error?true:undefined} onChange={e=>change('createdFrom',e.target.value)}/></label>
      <label>Đến hết ngày<input type="date" min="1000-01-01" max="9999-12-31" value={draft.createdTo} disabled={busy} aria-describedby={error?errorId:undefined} aria-invalid={error?true:undefined} onChange={e=>change('createdTo',e.target.value)}/></label>
      <label className="testing-feature-sort">Sắp xếp<UnifiedSelect value={draft.sort} disabled={busy} onChange={e=>change('sort',e.target.value)}><option value="created-desc">Ngày tạo mới nhất</option><option value="created-asc">Ngày tạo cũ nhất</option><option value="name-asc">Tên A–Z</option></UnifiedSelect></label>
      <div className="testing-feature-filter-tools">
        <label className="testing-checkbox"><input type="checkbox" checked={draft.archived} disabled={busy} onChange={e=>change('archived',e.target.checked)}/> Đã lưu trữ</label>
        <button type="button" className="cat-btn testing-filter-reset" aria-label="Xóa bộ lọc" title="Xóa bộ lọc" disabled={busy} onClick={clear}><RotateCcw size={18} aria-hidden="true"/></button>
      </div>
    </div>
    {error&&<p id={errorId} className="td-error" role="alert">{error}</p>}
  </form>;
}
