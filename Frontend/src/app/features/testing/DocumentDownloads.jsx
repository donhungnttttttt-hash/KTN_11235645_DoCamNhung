import React,{useRef,useState} from 'react';
import {testCasesApi} from '../../services/api/testCases';
import {downloadWorkbook,documentExportName} from '../test-cases/documentDownload';

export function DocumentDownloads({projectId,document:doc,disabled=false}){
 const lock=useRef(false),[busy,setBusy]=useState(false),[error,setError]=useState('');
 async function download(original){
  if(lock.current||disabled)return;lock.current=true;setBusy(true);setError('');
  try{const blob=await testCasesApi.exportDocument(projectId,doc.id,original);downloadWorkbook(blob,documentExportName(doc.fileName,original));}
  catch(err){setError(err.message||'Chưa tải được file. Vui lòng thử lại.');}
  finally{lock.current=false;setBusy(false);}
 }
 return <div className="testing-file-downloads"><div>
  <button className="cat-btn" aria-label={`Xuất Excel · ${doc.fileName}`} title="Xuất toàn bộ case và kết quả đã lưu" disabled={disabled||busy} onClick={()=>download(false)}>Xuất Excel</button>
  {!!doc.hasSourceFile&&<button className="cat-btn" aria-label={`Tải file gốc · ${doc.fileName}`} title="Tải nguyên bản file đã nhập" disabled={disabled||busy} onClick={()=>download(true)}>Tải file gốc</button>}
 </div>{busy&&<span role="status">Đang tải file…</span>}{error&&<p role="alert" className="td-error">{error}</p>}</div>;
}
