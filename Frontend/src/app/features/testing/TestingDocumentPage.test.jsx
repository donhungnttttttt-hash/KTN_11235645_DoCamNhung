import {fireEvent as refreshEvent} from '@testing-library/react';
import {featuresApi} from '../../services/api/features';
import React from 'react';
import {act,fireEvent,render,screen,waitFor,within} from '@testing-library/react';
import {beforeEach,expect,test,vi} from 'vitest';
import {TestingDocumentPage} from './TestingDocumentPage';
import {testCasesApi} from '../../services/api/testCases';
beforeEach(()=>vi.resetAllMocks());

test('filters directly in the status column and moves downloads out of the case detail',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx',hasSourceFile:true},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'1',cells:['1'],resultStatus:'OK'},{rowId:102,sourceId:'2',cells:['2'],resultStatus:'NG'}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 const heading=await screen.findByRole('columnheader',{name:'Trạng thái',exact:true});
 const filter=within(heading).getByRole('combobox',{name:'Lọc trạng thái'});
 fireEvent.change(filter,{target:{value:'NG'}});
 expect(screen.queryByRole('button',{name:'Kết quả test case 1'})).not.toBeInTheDocument();expect(screen.getByRole('button',{name:'Kết quả test case 2'})).toBeVisible();
 expect(screen.queryByRole('button',{name:'Xuất Excel'})).not.toBeInTheDocument();expect(screen.queryByRole('button',{name:'Tải file gốc'})).not.toBeInTheDocument();
});
vi.mock('../../services/api/features',()=>({featuresApi:{updateExecutionContext:vi.fn()}}));
function choose(select,name){fireEvent.click(select);fireEvent.click(screen.getByRole('option',{name,exact:true}));}

test('defaults toolbar environment from the feature without rewriting existing case context',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx',selectedEnvironmentId:7},testEnvironments:[{id:7,name:'idec-test1'},{id:8,name:'idec-test4'}],headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'1',cells:['1'],resultStatus:'NG',environmentId:8,environmentName:'idec-test4',canUpdateResult:true}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 const toolbar=await screen.findByRole('combobox',{name:'Môi trường áp dụng'});
 expect(toolbar).toHaveTextContent('idec-test1');
 expect(screen.getByRole('combobox',{name:'Môi trường · case 1'})).toHaveTextContent('idec-test4');
 expect(featuresApi.updateExecutionContext).not.toHaveBeenCalled();
 expect(testCasesApi.updateDocumentResult).not.toHaveBeenCalled();
 choose(toolbar,'idec-test4');
 expect(toolbar).toHaveTextContent('idec-test4');
 fireEvent.focus(window);
 await waitFor(()=>expect(testCasesApi.getDocument).toHaveBeenCalledTimes(2));
 await waitFor(()=>expect(screen.getByRole('combobox',{name:'Môi trường áp dụng'})).not.toBeDisabled());
 expect(screen.getByRole('combobox',{name:'Môi trường áp dụng'})).toHaveTextContent('idec-test4');
});

test('keeps the existing environment option if the feature has no available selected environment',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx',selectedEnvironmentId:99},testEnvironments:[{id:7,name:'idec-test1'}],headers:['ID'],columns:{sourceId:0},rows:[]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 expect(await screen.findByRole('combobox',{name:'Môi trường áp dụng'})).toHaveTextContent('Giữ môi trường của case');
});

test('keeps interactive columns wide enough when shrinking and restores their default widths',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'TC1',cells:['TC1'],resultStatus:'OK',canUpdateResult:true}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 await screen.findByRole('button',{name:'TC1',exact:true});
 for(const [label,min,initial] of [['MT & Ver',160,190],['Trạng thái',104,104],['Người test',96,170]]){
  const handle=screen.getByRole('separator',{name:`Độ rộng cột ${label}`});
  fireEvent.keyDown(handle,{key:'Home'});
  expect(handle).toHaveAttribute('aria-valuenow',String(min));
  expect(handle).toHaveAttribute('aria-valuemin',String(min));
  fireEvent.keyDown(handle,{key:'ArrowLeft'});
  expect(handle).toHaveAttribute('aria-valuenow',String(min));
  fireEvent.keyDown(handle,{key:'ArrowRight'});
  expect(handle).toHaveAttribute('aria-valuenow',String(min+16));
  fireEvent.doubleClick(handle);
  expect(handle).toHaveAttribute('aria-valuenow',String(initial));
 }
 expect(testCasesApi.updateDocumentResult).not.toHaveBeenCalled();
});

test('saves Fixed after P and filters saved Fixed cases',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'TC1',cells:['TC1'],resultStatus:'P',resultVersion:0,canUpdateResult:true},{rowId:102,sourceId:'TC2',cells:['TC2'],resultStatus:'NG'}]});
 testCasesApi.updateDocumentResult.mockResolvedValue({rowId:101,status:'FIXED',version:1,updatedBy:'PM'});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Kết quả test case TC1'}));
 await waitFor(()=>expect(testCasesApi.updateDocumentResult).toHaveBeenCalledWith(1,9,101,expect.objectContaining({status:'FIXED'})));
 fireEvent.change(screen.getByRole('combobox',{name:'Lọc trạng thái'}),{target:{value:'FIXED'}});
 expect(screen.getByRole('button',{name:'Kết quả test case TC1'})).toHaveTextContent('Fixed');
 expect(screen.queryByRole('button',{name:'Kết quả test case TC2'})).not.toBeInTheDocument();
});

test('keeps the saved result and explains an open-QA rejection',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'TC1',cells:['TC1'],resultStatus:'UNEXECUTED',resultVersion:0,canUpdateResult:true}]});
 testCasesApi.updateDocumentResult.mockRejectedValue(new Error('Chưa thể chuyển sang OK: testcase còn QA chưa kết thúc.'));
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Kết quả test case TC1'}));
 await screen.findByText(/Chưa thể chuyển sang OK: testcase còn QA chưa kết thúc/);
 expect(screen.getByRole('button',{name:'Kết quả test case TC1'})).toHaveTextContent('Unexecuted');
});

test('opens the correct Status history from the ID cell and returns focus without changing the result',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'TC1',cells:['TC1'],resultStatus:'OK',canUpdateResult:true}]});
 testCasesApi.documentResultHistory.mockResolvedValue([]);
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 const id=await screen.findByRole('button',{name:'TC1',exact:true});
 const history=within(id.closest('th')).getByRole('button',{name:'Lịch sử Status · TC1'});
 expect(within(screen.getByRole('button',{name:'Kết quả test case TC1'}).closest('td')).queryByRole('button',{name:/Lịch sử/})).not.toBeInTheDocument();
 history.focus();fireEvent.click(history);
 expect(await screen.findByRole('dialog',{name:'Lịch sử kết quả tài liệu TC1'})).toBeInTheDocument();
 await screen.findByText('Chưa có thay đổi kết quả trên tài liệu.');
 expect(testCasesApi.documentResultHistory).toHaveBeenCalledWith(1,9,101,0);
 expect(testCasesApi.updateDocumentResult).not.toHaveBeenCalled();
 fireEvent.click(screen.getByRole('button',{name:'Đóng lịch sử kết quả'}));
 await waitFor(()=>expect(history).toHaveFocus());
});

test('shows the first tester returned by a saved Status immediately and preserves it on later confirmation',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'1',cells:['1'],resultStatus:'UNEXECUTED',resultVersion:0,canUpdateResult:true}]});
 testCasesApi.updateDocumentResult.mockResolvedValueOnce({rowId:101,status:'OK',version:1,updatedBy:'An',firstTesterName:'An'}).mockResolvedValueOnce({rowId:101,status:'NG',version:2,updatedBy:'Bình',firstTesterName:'An'});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Kết quả test case 1'}));await screen.findByText('An');
 fireEvent.click(screen.getByRole('button',{name:'Kết quả test case 1'}));await waitFor(()=>expect(testCasesApi.updateDocumentResult).toHaveBeenCalledTimes(2));
 expect(screen.getByText('An')).toBeInTheDocument();expect(screen.queryByText('Bình')).not.toBeInTheDocument();
});

test('places the status column before design notes with matching row cells',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','No','Đối tượng test','Điều kiện tiên quyết','Các bước test','Quan điểm test','Hạng mục xác nhận','Kết quả mong đợi','Ghi chú thiết kế','ID redmine','Cột 14','Người test'],columns:{sourceId:0,titleVi:2,preconditionsVi:3,stepsVi:4,viewpoint:5,confirmation:6,expectedVi:7,designNote:8,sourceReference:9,tester:11},rows:[{rowId:101,sourceId:'TC1',cells:['TC1','12','Bản vẽ','Đăng nhập','Mở','Hiển thị','Pin','Có pin','Ghi chú','SECRET-REDMINE','EXTRA-CELL','Imported tester'],resultStatus:'NG',firstTesterName:'An',latestTesterName:'Bình'}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 await screen.findByRole('columnheader',{name:'Người test',exact:true});
 expect(screen.getAllByRole('columnheader').map(h=>h.getAttribute('aria-label'))).toEqual(['ID','No','Đối tượng test','Điều kiện tiên quyết','Các bước test','Quan điểm test','Hạng mục xác nhận','Kết quả mong đợi','Trạng thái','Ghi chú thiết kế','MT & Ver','Người test']);
 expect(screen.queryByText('SECRET-REDMINE')).not.toBeInTheDocument();expect(screen.queryByText('EXTRA-CELL')).not.toBeInTheDocument();expect(screen.queryByText('Imported tester')).not.toBeInTheDocument();
 const cells=screen.getByRole('button',{name:'TC1'}).closest('tr').children;expect(cells[8]).toHaveClass('td-result-cell');expect(cells[9]).toHaveTextContent('Ghi chú');
 const row=screen.getByRole('button',{name:'TC1'}).closest('tr');expect(within(row).getByText('An')).toBeInTheDocument();expect(within(row).queryByText('Bình')).not.toBeInTheDocument();
 fireEvent.change(screen.getByLabelText('Tìm trong file'),{target:{value:'SECRET-REDMINE'}});expect(screen.queryByRole('button',{name:'TC1'})).not.toBeInTheDocument();
});

test('places Ticket below Status in the same cell while retaining the exact case context',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','Steps'],columns:{sourceId:0,stepsVi:1},rows:[{rowId:101,sourceId:'TC1',cells:['TC1','Mở bản vẽ'],resultStatus:'NG',canUpdateResult:true}]});
 const issue=vi.fn(({row})=><button>Ticket của {row.sourceId}</button>);
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} renderIssueAction={issue}/>);
 await screen.findByRole('columnheader',{name:'Trạng thái',exact:true});
 expect(screen.queryByRole('columnheader',{name:'Ticket',exact:true})).not.toBeInTheDocument();
 expect(screen.getByRole('columnheader',{name:'Trạng thái',exact:true})).toBeInTheDocument();
 const issueCell=screen.getByRole('button',{name:'Ticket của TC1'}).closest('td');
 expect(within(issueCell).getByRole('button',{name:'Kết quả test case TC1'})).toBeInTheDocument();
 expect(within(issueCell).queryByRole('button',{name:'Lịch sử Status'})).not.toBeInTheDocument();
 expect(issue).toHaveBeenCalledWith(expect.objectContaining({projectId:1,featureId:2,documentId:9,row:expect.objectContaining({rowId:101,steps:'Mở bản vẽ'})}));
});

test('lets the keyboard resize a content column without changing case data',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','Các bước test'],columns:{sourceId:0,stepsVi:1},rows:[{rowId:101,sourceId:'TC1',cells:['TC1','Mở bản vẽ'],resultStatus:'NG'}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 const handle=await screen.findByRole('separator',{name:'Độ rộng cột Các bước test'});
 const initial=Number(handle.getAttribute('aria-valuenow'));
 fireEvent.keyDown(handle,{key:'ArrowRight'});
 expect(handle).toHaveAttribute('aria-valuenow',String(initial+16));
 fireEvent.keyDown(handle,{key:'ArrowLeft'});
 expect(handle).toHaveAttribute('aria-valuenow',String(initial));
 expect(screen.getByText('Mở bản vẽ')).toBeVisible();expect(testCasesApi.updateDocumentResult).not.toHaveBeenCalled();
});

test('keeps a deleted version visible on its old case but unavailable for selection',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},testVersions:[{id:12,name:'Active version',createdAt:'2026-01-02T00:00:00Z'}],headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'1',cells:['1'],resultStatus:'NG',resultVersion:3,canUpdateResult:true,testVersionId:11,testVersionName:'Old version',executedOn:'2026-01-05'}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 const rowVersion=await screen.findByRole('combobox',{name:'Version test · case 1'});
 expect(rowVersion).toHaveTextContent('Old version (đã xóa)');fireEvent.click(rowVersion);
 expect(screen.getByRole('option',{name:'Old version (đã xóa)'})).toBeDisabled();
 fireEvent.keyDown(screen.getByRole('searchbox',{name:'Tìm Version test · case 1'}),{key:'Escape'});fireEvent.click(screen.getByRole('combobox',{name:'Version test áp dụng',exact:true}));expect(screen.queryByRole('option',{name:/Old version/})).not.toBeInTheDocument();
 expect(testCasesApi.updateDocumentResult).not.toHaveBeenCalled();
});

test('stamps the chosen version and execution date only on the case whose status is saved',async()=>{
 const versions=[{id:11,name:'iPad 1.0 (133)',createdAt:'2026-01-01T00:00:00Z'},{id:12,name:'iPad 1.1 (134)',createdAt:'2026-01-02T00:00:00Z'}];
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},testVersions:versions,headers:['ID','Ghi chú thực thi&'],columns:{sourceId:0,executionNote:1},rows:[1,2].map(n=>({rowId:100+n,sourceId:String(n),cells:[String(n),'Original note'],resultStatus:'UNEXECUTED',resultVersion:0,canUpdateResult:true}))});
 testCasesApi.updateDocumentResult.mockResolvedValue({rowId:101,status:'OK',version:1,testVersionId:11,testVersionName:'iPad 1.0 (133)',executedOn:'2026-01-01'});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);
 const version=await screen.findByRole('combobox',{name:'Version test áp dụng',exact:true});
 fireEvent.change(screen.getByLabelText('Ngày thực hiện'),{target:{value:'2026-01-01'}});
 expect(version).toHaveTextContent('iPad 1.0 (133)');
 fireEvent.click(screen.getByRole('button',{name:'Kết quả test case 1'}));
 await waitFor(()=>expect(testCasesApi.updateDocumentResult).toHaveBeenCalledWith(1,9,101,expect.objectContaining({testVersionId:11,executedOn:'2026-01-01',status:'OK'})));
 const row1=screen.getByRole('button',{name:'1',exact:true}).closest('tr');
 await waitFor(()=>expect(within(row1).getByText('iPad 1.0 (133)')).toBeInTheDocument());
 const row2=screen.getByRole('button',{name:'2',exact:true}).closest('tr');
 expect(within(row2).getByRole('combobox',{name:'Version test · case 2'})).toHaveTextContent('Chưa ghi version');
 choose(version,'iPad 1.1 (134)');
 expect(within(row1).getByText('iPad 1.0 (133)')).toBeInTheDocument();
 expect(testCasesApi.updateDocumentResult).toHaveBeenCalledTimes(1);
});
test('corrects one case version without changing its status, execution date or neighboring case',async()=>{
 const versions=[{id:11,name:'Version A',createdAt:'2026-01-01T00:00:00Z'},{id:12,name:'Version B',createdAt:'2026-01-02T00:00:00Z'}];
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},testVersions:versions,headers:['ID'],columns:{sourceId:0},rows:[1,2].map(n=>({rowId:100+n,sourceId:String(n),cells:[String(n)],resultStatus:'NG',resultVersion:3,canUpdateResult:true,testVersionId:11,testVersionName:'Version A',executedOn:'2026-01-05'}))});
 featuresApi.updateExecutionContext.mockResolvedValue({rowId:101,contextVersion:1,testVersionId:12,testVersionName:'Version B'});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 choose(await screen.findByRole('combobox',{name:'Version test · case 1'}),'Version B');
 await waitFor(()=>expect(featuresApi.updateExecutionContext).toHaveBeenCalledWith(1,9,101,expect.objectContaining({expectedContextVersion:0,testVersionId:12})));
 await waitFor(()=>expect(screen.getByRole('combobox',{name:'Version test · case 1'})).toHaveTextContent('Version B'));
 expect(screen.getByRole('combobox',{name:'Version test · case 2'})).toHaveTextContent('Version A');
 expect(screen.getByRole('button',{name:'Kết quả test case 1'})).toHaveTextContent('NG');
 expect(testCasesApi.updateDocumentResult).not.toHaveBeenCalled();expect(screen.queryByText(/Ngày thực hiện:/)).not.toBeInTheDocument();expect(screen.queryByText(/Version\/ngày áp dụng/)).not.toBeInTheDocument();
});
test('a rejected version correction keeps the saved version visible and requires reload',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},testVersions:[{id:11,name:'Version A',createdAt:'2026-01-01T00:00:00Z'},{id:12,name:'Version B',createdAt:'2026-01-02T00:00:00Z'}],headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'1',cells:['1'],resultStatus:'NG',resultVersion:3,canUpdateResult:true,testVersionId:11,executedOn:'2026-01-05'}]});
 featuresApi.updateExecutionContext.mockRejectedValueOnce(new Error('Case đã được người khác cập nhật'));
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 choose(await screen.findByRole('combobox',{name:'Version test · case 1'}),'Version B');
 await screen.findByRole('alert');
 expect(screen.getByRole('combobox',{name:'Version test · case 1'})).toHaveTextContent('Version A');
 expect(screen.getByRole('combobox',{name:'Version test · case 1'})).toBeDisabled();
 expect(screen.getByRole('button',{name:"Thử lại thông tin case"})).toBeEnabled();
});
vi.mock('../../services/api/testCases',()=>({testCasesApi:{getDocument:vi.fn(),updateDocumentResult:vi.fn(),editDocumentCell:vi.fn(),exportDocument:vi.fn(),documentCellHistory:vi.fn(),documentResultHistory:vi.fn()}}));

test('edits an empty supplementary cell displayed as a dash and reloads the saved text',async()=>{
 const data={canManage:true,document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','Quan điểm test'],columns:{sourceId:0,viewpoint:1},rows:[{rowId:101,caseId:201,revisionId:301,sourceId:'TC1',cells:['TC1',''],resultStatus:'NG'}]};
 testCasesApi.getDocument.mockResolvedValue(data);testCasesApi.documentCellHistory.mockResolvedValue([]);
 testCasesApi.editDocumentCell.mockImplementation(async()=>{testCasesApi.getDocument.mockResolvedValue({...data,rows:[{...data.rows[0],cells:['TC1','Kiểm tra ô trống']}]});});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 const empty=await screen.findByRole('button',{name:'Sửa Quan điểm test · case TC1'});expect(empty).toHaveTextContent('—');fireEvent.click(empty);
 expect(screen.getByLabelText('Nội dung')).toHaveValue('');fireEvent.change(screen.getByLabelText('Nội dung'),{target:{value:'Kiểm tra ô trống'}});
 fireEvent.click(screen.getByRole('button',{name:'Lưu nội dung'}));
 await waitFor(()=>expect(screen.queryByRole('dialog')).not.toBeInTheDocument());expect(screen.getByText('Kiểm tra ô trống')).toBeInTheDocument();
 expect(testCasesApi.editDocumentCell).toHaveBeenCalledWith(1,9,101,1,{value:'Kiểm tra ô trống',expectedVersion:0,expectedRevisionId:301});
});
vi.mock('../auth/AuthProvider',()=>({useAuth:()=>({hasRole:role=>role==='TESTER'})}));
vi.mock('../projects/ProjectProvider',()=>({useProject:()=>({currentProject:{id:1,name:'Dự án',projectRole:'TESTER'}})}));
test('keeps each case identified by its source ID row header when source columns are reordered',async()=>{
 const token='https://example.test/'+('LongToken'.repeat(40));
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Reordered.xlsx'},headers:['Nội dung','ID','Steps'],columns:{sourceId:1,titleVi:0,stepsVi:2},canManage:false,rows:[{rowId:101,sourceId:'TC-Đăng nhập',cells:[token,'TC-Đăng nhập','Bước 1\nBước 2'],resultStatus:'UNEXECUTED',canUpdateResult:false}]});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);
 const identity=await screen.findByRole('rowheader',{name:'TC-Đăng nhập'}),row=within(identity.closest('tr'));
 expect(within(identity).getByRole('button',{name:'TC-Đăng nhập'})).toBeEnabled();
 expect(row.getByRole('cell',{name:token})).toHaveTextContent(token);
 expect(row.getByRole('button',{name:'Kết quả test case TC-Đăng nhập'})).toBeDisabled();
 expect(screen.queryByRole('button',{name:/Sửa Nội dung/})).not.toBeInTheDocument();
});
test('counts P and NA as tested and saves Status without run or device inputs',async()=>{
  testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx',version:0},headers:['ID','Nội dung'],columns:{sourceId:0},canManage:false,selfMembershipId:10,cellVersions:{},rows:['UNEXECUTED','UNEXECUTED','OK','P','NA'].map((resultStatus,index)=>({rowId:101+index,caseId:201+index,sourceId:String(index+1),cells:[String(index+1),'Case thử'],resultStatus,resultVersion:0,canUpdateResult:true}))});
  testCasesApi.updateDocumentResult.mockResolvedValue({rowId:101,status:'OK',version:1});
  render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);
  expect(await screen.findByText('3/5 case · 60%')).toBeInTheDocument();
  expect(screen.getByRole('progressbar',{name:'Tiến độ file'})).toHaveAttribute('aria-valuenow','3');
  fireEvent.click(screen.getByRole('button',{name:'Kết quả test case 1'}));
  await waitFor(()=>expect(testCasesApi.updateDocumentResult).toHaveBeenCalledWith(1,9,101,expect.objectContaining({status:'OK',expectedVersion:0})));
  await waitFor(()=>expect(screen.getByRole('progressbar',{name:'Tiến độ file'})).toHaveAttribute('aria-valuenow','4'));
  fireEvent.change(screen.getByRole('combobox',{name:'Lọc trạng thái',exact:true}),{target:{value:'UNEXECUTED'}});
  expect(screen.getByRole('progressbar',{name:'Tiến độ file'})).toHaveAttribute('aria-valuetext','4/5 case · 80%');
  expect(screen.queryByText('Đợt kiểm thử')).not.toBeInTheDocument();
});
test('opens the page containing the linked row and marks that case',async()=>{
  testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:Array.from({length:25},(_,index)=>({rowId:101+index,caseId:201+index,sourceId:`CASE-${index+1}`,cells:[`CASE-${index+1}`],resultStatus:'UNEXECUTED'}))});
  render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} caseId="125" onBack={()=>{}}/>);
  const linked=await screen.findByRole('button',{name:'CASE-25'});
  expect(linked.closest('tr')).toHaveAttribute('aria-current','true');
  expect(linked.closest('tr')).toHaveFocus();
});
test('a single cell tap opens its editor for a manager',async()=>{
  testCasesApi.documentCellHistory.mockResolvedValue([]);
  testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','Content'],columns:{sourceId:0,titleVi:1},canManage:true,rows:[{rowId:101,caseId:201,revisionId:301,sourceId:'TC1',cells:['TC1','Editable cell'],resultStatus:'UNEXECUTED'}]});
  render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);
  fireEvent.click(await screen.findByText('Editable cell'));
  expect(await screen.findByRole('dialog')).toBeInTheDocument();
  expect(screen.getByRole('textbox',{name:'Nội dung'})).not.toHaveAttribute('maxlength');
});
test('shows current assignment names while hiding imported first and latest tester source cells',async()=>{
  testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','Imported first','Imported latest','Imported status'],columns:{sourceId:0,tester:1,latestTester:2,result:3},rows:[{rowId:101,caseId:201,sourceId:'TC1',cells:['TC1','Imported first tester','Imported latest tester','OLD_IMPORT_STATUS'],resultStatus:'NG',firstTesterName:'Assigned first',latestTesterName:'Assigned latest'}]});
  render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);
  expect(await screen.findByText('Assigned first')).toBeInTheDocument();expect(screen.queryByText('Assigned latest')).not.toBeInTheDocument();
  expect(screen.queryByText('Imported first tester')).not.toBeInTheDocument();
  expect(screen.queryByText('Imported latest tester')).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole('button',{name:'TC1'}));
  const dialog=within(await screen.findByRole('dialog'));
  expect(dialog.queryByText('Imported first tester')).not.toBeInTheDocument();expect(dialog.queryByText('Imported latest tester')).not.toBeInTheDocument();expect(dialog.queryByText('OLD_IMPORT_STATUS')).not.toBeInTheDocument();
  expect(dialog.getByText('NG')).toBeInTheDocument();expect(dialog.getByText('Assigned first')).toBeInTheDocument();expect(dialog.queryByText('Assigned latest')).not.toBeInTheDocument();
});
test('browses adjacent filtered cases in the detail dialog and returns to the selected case',async()=>{
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID','Nội dung'],columns:{sourceId:0,titleVi:1},rows:[['TC1','Giữ'],['TC2','Ẩn'],['TC3','Giữ']].map(([sourceId,text],index)=>({rowId:101+index,sourceId,cells:[sourceId,text],resultStatus:'UNEXECUTED'}))});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);
 await screen.findByRole('button',{name:'TC1'});fireEvent.change(screen.getByLabelText('Tìm trong file'),{target:{value:'Giữ'}});fireEvent.click(screen.getByRole('button',{name:'TC1'}));
 let dialog=within(screen.getByRole('dialog'));expect(dialog.getByRole('button',{name:'‹ Trước'})).toBeDisabled();expect(dialog.getByRole('button',{name:'Tiếp ›'})).toBeEnabled();
 fireEvent.click(dialog.getByRole('button',{name:'Tiếp ›'}));expect(screen.getByRole('dialog')).toHaveAccessibleName('Chi tiết test case TC3');
 dialog=within(screen.getByRole('dialog'));expect(dialog.getByRole('button',{name:'Tiếp ›'})).toBeDisabled();fireEvent.click(dialog.getByRole('button',{name:'Đóng chi tiết tài liệu'}));
 await waitFor(()=>expect(screen.getByRole('button',{name:'TC3'})).toHaveFocus());
});
test('explains that another Status is disabled while the current result is saving',async()=>{
 let finish;testCasesApi.updateDocumentResult.mockImplementationOnce(()=>new Promise(resolve=>{finish=resolve;}));
 testCasesApi.getDocument.mockResolvedValue({document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[1,2].map(n=>({rowId:100+n,sourceId:String(n),cells:[String(n)],resultStatus:'UNEXECUTED',resultVersion:0,canUpdateResult:true}))});
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9} onBack={()=>{}}/>);fireEvent.click(await screen.findByRole('button',{name:'Kết quả test case 1'}));await screen.findByText('Đang lưu Status…');
 expect(screen.getByRole('button',{name:'Kết quả test case 2'})).toHaveAttribute('title','Đang lưu Status. Vui lòng chờ.');await act(async()=>finish({status:'OK',version:1}));
});
test('reloads a saved Status after a lost response without writing again',async()=>{
 const document={document:{id:9,featureId:2,fileName:'Cases.xlsx'},headers:['ID'],columns:{sourceId:0},rows:[{rowId:101,sourceId:'1',cells:['1'],resultStatus:'UNEXECUTED',resultVersion:0,canUpdateResult:true}]};
 testCasesApi.getDocument.mockResolvedValueOnce(document).mockResolvedValueOnce({...document,rows:[{...document.rows[0],resultStatus:'OK',resultVersion:1,resultUpdatedBy:'Actual USER'}]});
 testCasesApi.updateDocumentResult.mockRejectedValueOnce(new Error('Response lost after commit'));
 render(<TestingDocumentPage projectId={1} featureId={2} documentId={9}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Kết quả test case 1'}));await screen.findByRole('alert');
 refreshEvent.focus(window);
 await waitFor(()=>expect(screen.getByRole('button',{name:'Kết quả test case 1'})).toHaveTextContent('OK'));
 expect(testCasesApi.updateDocumentResult).toHaveBeenCalledTimes(1);expect(testCasesApi.getDocument).toHaveBeenCalledTimes(2);
});
