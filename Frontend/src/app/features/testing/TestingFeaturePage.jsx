import {useRefreshOnReturn} from '../../hooks/useRefreshOnReturn';
import {UnifiedSelect} from '../../components/UnifiedSelect';
import {Trash2,RotateCcw,Plus} from 'lucide-react';
import {ConfirmHideFile} from './ConfirmHideFile';
import React,{useEffect,useRef,useState} from 'react';
import {featuresApi} from '../../services/api/features';
import {useAuth} from '../auth/AuthProvider';
import {useProject} from '../projects/ProjectProvider';
import {canManageProjectWork} from '../projects/projectAccess';
import {TableScroll} from '../../components/TableScroll';
import {TestProgress} from '../../components/TestProgress';
import {ImportExcelDialog} from '../test-cases/ImportExcelDialog';
import {requestKey,useTestingQuery} from './testingState';
import './testing.css';
import {FeatureTestVersions} from './FeatureTestVersions';
import {DocumentOwners} from './DocumentOwners';
import {DocumentDownloads} from './DocumentDownloads';

const FILES_PER_PAGE=5;

export function TestingFeaturePage({projectId,featureId,onOpenDocument,onBack,navigate}) {
  const {currentProject}=useProject()||{},p=projectId||currentProject?.id;
  if(!p)return <p role="status">Chọn dự án để xem Đợt kiểm thử.</p>;
  return <FeatureFiles key={`${p}/${featureId}`} projectId={p} featureId={featureId} project={currentProject} onOpenDocument={onOpenDocument||((d)=>navigate?.(`/board/testing/features/${featureId}/documents/${d}`))} onBack={onBack||(()=>navigate?.('/board/testing'))}/>;
}
function FeatureFiles({projectId,featureId,project,onOpenDocument,onBack}) {
 useRefreshOnReturn(()=>{if(!query.loading&&!busy)reloadList();});
  const {hasRole}=useAuth(),[page,setPage]=useState(0),[keyword,setKeyword]=useState(''),[hidden,setHidden]=useState(false),[notice,setNotice]=useState(''),[importing,setImporting]=useState(false),[busy,setBusy]=useState(false),[error,setError]=useState('');
  const [hiding,setHiding]=useState(null),hideOpener=useRef(null);
  const lock=useRef(false),query=useTestingQuery(async()=>{const [feature,files]=await Promise.all([featuresApi.get(projectId,featureId),featuresApi.documents(projectId,featureId,{page,size:FILES_PER_PAGE,keyword,archived:hidden})]);return {feature,files};},[projectId,featureId,page,keyword,hidden]);
  useEffect(()=>{const files=query.data?.files;if(!query.loading&&files&&page>=Math.max(1,files.totalPages))setPage(Math.max(0,files.totalPages-1));},[query.loading,query.data,page]);
  const canManage=!project?.archived&&(hasRole('ADMIN')||canManageProjectWork(project,hasRole))&&!query.data?.feature.archivedAt;
  function reloadList(){setError('');return query.load();}
  async function selectCatalogue(kind,value){
    if(lock.current)throw new Error('Đang lưu lựa chọn trước. Vui lòng thử lại.');
    lock.current=true;setBusy(true);
    try{
      const feature=query.data.feature;
      await featuresApi.selectCatalogues(projectId,featureId,{
        expectedVersion:feature.version,
        environmentId:kind==='environment'?value.id:(feature.selectedEnvironmentId??null),
        testVersionId:kind==='version'?value.id:(feature.selectedTestVersionId??null),
      });
      await query.load();
    }finally{lock.current=false;setBusy(false);}
  }
  function importCompleted(){
    setImporting(false);setError('');setNotice('Đã nhập file Excel. Chọn tên file trong danh sách để xem chi tiết.');
    if(page!==0||keyword||hidden){setPage(0);setKeyword('');setHidden(false);}
    else query.load();
  }
  async function changeVisibility(doc){if(lock.current)return;lock.current=true;setBusy(true);setError('');setNotice('');try{const result=await (hidden?featuresApi.restoreDocument:featuresApi.hideDocument)(projectId,featureId,doc.id,{expectedVersion:doc.version,requestKey:requestKey()});setNotice(hidden?(result?.archived||result?.archivedAt?'Yêu cầu trước đã xử lý; file hiện đã ẩn lại.':'Đã khôi phục file.'):'Đã ẩn file khỏi danh sách.');await query.load();setHiding(null);}catch(err){setError(err.message||'Chưa thay đổi được trạng thái file.');}finally{lock.current=false;setBusy(false);}}
  return <section className="cat-container testing-page testing-list-page testing-feature-page">
    {query.loading&&<p role="status">Đang tải file của Đợt kiểm thử…</p>}{busy&&<p role="status">Đang cập nhật file…</p>}{notice&&<p role="status">{notice}</p>}{(error||query.error)&&<div role="alert" className="td-error"><p>{error||query.error}</p>{error&&<p>Tải lại chỉ đọc danh sách, không tự gửi lại thao tác. Kiểm tra trạng thái file trước khi chọn thao tác lần nữa.</p>}{(error||query.error)&&<button className="cat-btn" disabled={query.loading||busy} onClick={reloadList}>Thử lại danh sách</button>}</div>}
    {query.data&&<><div className="td-heading-row"><div><h2 className="ui-page-title">{query.data.feature.name}</h2>{query.data.feature.archivedAt&&<p role="status">Đợt kiểm thử đã lưu trữ · chỉ xem</p>}</div></div>
      {canManage&&<div className="testing-catalogues"><div><span>Version</span><FeatureTestVersions projectId={projectId} featureId={featureId} canManage disabled={busy||query.loading} value={query.data.feature.selectedTestVersionId?{id:query.data.feature.selectedTestVersionId,name:query.data.feature.selectedTestVersionName}:null} onSelect={value=>selectCatalogue('version',value)} onDeleted={query.load}/></div><div><span>Môi trường</span><FeatureTestVersions projectId={projectId} featureId={featureId} canManage environment disabled={busy||query.loading} value={query.data.feature.selectedEnvironmentId?{id:query.data.feature.selectedEnvironmentId,name:query.data.feature.selectedEnvironmentName}:null} onSelect={value=>selectCatalogue('environment',value)} onDeleted={query.load}/></div></div>}
      <div className="td-filter-row testing-list-filters"><label className="testing-search-field">Tìm file<input type="search" disabled={busy} value={keyword} onChange={e=>{setKeyword(e.target.value);setPage(0);setNotice('');}}/></label><label>Hiển thị file<UnifiedSelect disabled={busy} value={hidden?'hidden':'active'} onChange={e=>{setHidden(e.target.value==='hidden');setPage(0);setNotice('');}}><option value="active">Đang hoạt động</option><option value="hidden">Đã ẩn</option></UnifiedSelect></label>{canManage&&<button className="cat-btn cat-btn-mint testing-import-button" onClick={()=>setImporting(true)}><Plus size={16} aria-hidden={true} /> Thêm Testcase</button>}</div>
      {hidden&&(project?.archived||query.data.feature.archivedAt)&&<p role="status">{project?.archived?'Khôi phục dự án tại Quản lý dự án trước khi khôi phục file.':'Khôi phục Đợt kiểm thử tại Danh sách Đợt kiểm thử trước khi khôi phục file.'}{project?.archived?<a href={`#/admin/projects/${projectId}`}>Mở Quản lý dự án</a>:<button className="cat-btn" onClick={onBack}>Mở danh sách Đợt kiểm thử</button>}</p>}
      <TableScroll role="region" aria-label="File trong Đợt kiểm thử" tabIndex={0}><table className="td-file-table"><thead><tr><th scope="col" className="testing-file-number">STT</th><th>File test case</th><th className="testing-progress-column">Tiến độ</th><th>Người phụ trách</th><th>Thao tác</th></tr></thead><tbody>{query.data.files.items.map((doc,index)=><tr key={doc.id}>
        <td className="testing-file-number">{page*FILES_PER_PAGE+index+1}</td>
        <td className="testing-file-name"><button className="td-file-link" onClick={()=>onOpenDocument(doc.id)}>{doc.fileName}</button><small className="td-sheet">{doc.sheetName}</small></td>
        <td className="testing-progress-column"><TestProgress tested={doc.testedCaseCount} total={doc.caseCount} label={`Tiến độ ${doc.fileName}`}/></td>
        <td><DocumentOwners projectId={projectId} document={doc} canManage={canManage&&!hidden} disabled={busy||query.loading} onSaved={async()=>{setNotice('Phân công thành công.');await query.load();}}/></td>
        <td><div className="testing-file-row-actions"><DocumentDownloads projectId={projectId} document={doc} disabled={busy||query.loading}/>
          {(canManage||hidden)&&<button className="cat-btn testing-icon-action" title={hidden?'Khôi phục file':'Xóa khỏi danh sách'} aria-label={`${hidden?'Khôi phục file':'Xóa khỏi danh sách'} · ${doc.fileName}`} disabled={busy||query.loading||(hidden&&!doc.canRestore)} onClick={e=>{if(hidden)changeVisibility(doc);else{hideOpener.current=e.currentTarget;setError('');setHiding(doc);}}}>{hidden?<RotateCcw size={17}/>:<Trash2 size={17}/>}</button>}
        </div>{hidden&&doc.restoreBlockedReason&&<p>{doc.restoreBlockedReason}</p>}</td>
      </tr>)}</tbody></table></TableScroll>
      {!query.data.files.items.length&&<p className="td-empty">Chưa có file phù hợp trong Đợt kiểm thử.</p>}<div className="td-pagination"><span>{query.data.files.totalItems} file</span><div><button className="cat-btn" disabled={page===0} onClick={()=>setPage(n=>n-1)}>Trang trước</button><span>Trang {page+1}/{Math.max(1,query.data.files.totalPages)}</span><button className="cat-btn" disabled={page+1>=query.data.files.totalPages} onClick={()=>setPage(n=>n+1)}>Trang sau</button></div></div></>}
    {hiding&&<ConfirmHideFile document={hiding} busy={busy} error={error} opener={hideOpener} onCancel={()=>{if(!busy)setHiding(null);}} onConfirm={()=>changeVisibility(hiding)}/>}
    {importing&&<ImportExcelDialog projectId={projectId} featureId={featureId} onClose={()=>setImporting(false)} onSuccess={importCompleted}/>}
  </section>;
}
