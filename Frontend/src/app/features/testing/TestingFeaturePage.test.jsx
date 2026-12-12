import React from 'react';
import {render,screen,fireEvent,within} from '@testing-library/react';
import {expect,test,vi} from 'vitest';
import {TestingFeaturePage} from './TestingFeaturePage';
import {featuresApi} from '../../services/api/features';

vi.mock('../../services/api/features',()=>({featuresApi:{get:vi.fn(),documents:vi.fn(),hideDocument:vi.fn(),restoreDocument:vi.fn(),selectCatalogues:vi.fn(),testEnvironments:vi.fn().mockResolvedValue([]),testVersions:vi.fn().mockResolvedValue([])}}));
vi.mock('../auth/AuthProvider',()=>({useAuth:()=>({hasRole:role=>role==='ADMIN'})}));
vi.mock('../projects/ProjectProvider',()=>({useProject:()=>({currentProject:{id:1,name:'Dự án thử',projectRole:'PM'}})}));
vi.mock('../test-cases/ImportExcelDialog',()=>({ImportExcelDialog:({onSuccess})=><div role="dialog" aria-label="Nhập test case từ Excel"><button onClick={()=>onSuccess({id:77})}>Hoàn tất nhập một file</button><button onClick={()=>onSuccess({documents:[{id:77},{id:78}]})}>Hoàn tất nhập nhiều file</button></div>}));

test('shows download actions and current case assignees directly on each file row',async()=>{
 featuresApi.get.mockResolvedValue({id:2,name:'Đợt A'});
 featuresApi.documents.mockResolvedValue({items:[{id:33,fileName:'Cases.xlsx',hasSourceFile:true,assignees:[],caseAssignees:[{userId:'tester',name:'Minh Anh'}]},{id:34,fileName:'Legacy.xlsx',hasSourceFile:false,assignees:[]}],totalItems:2,totalPages:1});
 render(<TestingFeaturePage projectId={1} featureId={2}/>);
 const row=(await screen.findByRole('button',{name:'Cases.xlsx',exact:true})).closest('tr');
 expect(within(row).getByText('Minh Anh')).toBeVisible();expect(within(row).queryByText('Chưa phân công')).not.toBeInTheDocument();
 expect(within(row).getByRole('button',{name:'Xuất Excel · Cases.xlsx'})).toBeVisible();expect(within(row).getByRole('button',{name:'Tải file gốc · Cases.xlsx'})).toBeVisible();
 expect(screen.queryByRole('button',{name:'Tải file gốc · Legacy.xlsx'})).not.toBeInTheDocument();
});

test('persists selected environment together with the saved version and restores after remount',async()=>{
 const feature={id:2,name:'Đợt A',version:3,selectedTestVersionId:8,selectedTestVersionName:'1.2.0'};
 featuresApi.get.mockResolvedValue(feature);
 featuresApi.documents.mockResolvedValue({items:[],totalItems:0,totalPages:0});
 featuresApi.testEnvironments.mockResolvedValue([{id:7,name:'idec-test1'}]);
 featuresApi.selectCatalogues.mockImplementation(async()=>{
  featuresApi.get.mockResolvedValue({...feature,version:4,selectedEnvironmentId:7,selectedEnvironmentName:'idec-test1'});
 });
 const view=render(<TestingFeaturePage projectId={1} featureId={2}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Thêm môi trường'}));
 fireEvent.click(await screen.findByRole('button',{name:'idec-test1',exact:true}));
 await screen.findByRole('button',{name:'idec-test1',expanded:false});
 expect(featuresApi.selectCatalogues).toHaveBeenCalledWith(1,2,{expectedVersion:3,environmentId:7,testVersionId:8});
 view.unmount();render(<TestingFeaturePage projectId={1} featureId={2}/>);
 expect(await screen.findByRole('button',{name:'idec-test1',expanded:false})).toBeVisible();
 expect(screen.getByRole('button',{name:'1.2.0',expanded:false})).toBeVisible();
 featuresApi.testEnvironments.mockResolvedValue([]);
});

test.each(['một','nhiều'])('stays on the refreshed active file list after importing %s file',async(kind)=>{
 featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A',archivedAt:null});
 featuresApi.documents.mockResolvedValue({items:[],totalItems:0,totalPages:0});
 const open=vi.fn();render(<TestingFeaturePage projectId={1} featureId={2} onOpenDocument={open}/>);
 await screen.findByRole('button',{name:'Thêm Testcase'});
 if(kind==='nhiều'){
  fireEvent.change(screen.getByLabelText('Tìm file'),{target:{value:'old'}});
  fireEvent.change(await screen.findByLabelText('Hiển thị file'),{target:{value:'hidden'}});
 }
 fireEvent.click(await screen.findByRole('button',{name:'Thêm Testcase'}));
 featuresApi.documents.mockResolvedValue({items:[{id:77,fileName:'New.xlsx',caseCount:10,testedCaseCount:0}],totalItems:1,totalPages:1});
 fireEvent.click(screen.getByRole('button',{name:`Hoàn tất nhập ${kind} file`}));
 expect(await screen.findByRole('button',{name:'New.xlsx'})).toBeVisible();
 expect(screen.queryByRole('dialog',{name:'Nhập test case từ Excel'})).not.toBeInTheDocument();
 expect(screen.getByLabelText('Tìm file')).toHaveValue('');
 expect(screen.getByLabelText('Hiển thị file')).toHaveValue('active');
 expect(featuresApi.documents).toHaveBeenLastCalledWith(1,2,{page:0,size:5,keyword:'',archived:false});
 expect(open).not.toHaveBeenCalled();
 fireEvent.click(screen.getByRole('button',{name:'New.xlsx'}));expect(open).toHaveBeenCalledWith(77);
});

test('shows five files per page with continuous row numbers and resets numbering after search',async()=>{
 const files=Array.from({length:6},(_,i)=>({id:i+1,fileName:`File ${i+1}.xlsx`,caseCount:1,testedCaseCount:0}));
 featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A'});
 featuresApi.documents.mockImplementation(async(p,f,{page,size=20,keyword})=>{
  const found=files.filter(d=>!keyword||d.fileName.includes(keyword));
  return {items:found.slice(page*size,(page+1)*size),totalItems:found.length,totalPages:Math.ceil(found.length/size)};
 });
 render(<TestingFeaturePage projectId={1} featureId={2}/>);
 await screen.findByRole('button',{name:'File 1.xlsx'});
 expect(screen.getByRole('columnheader',{name:'STT'})).toBeVisible();
 expect(screen.queryByRole('button',{name:'File 6.xlsx'})).not.toBeInTheDocument();
 expect(screen.getAllByRole('row')).toHaveLength(6);
 expect(within(screen.getByRole('button',{name:'File 5.xlsx'}).closest('tr')).getAllByRole('cell')[0]).toHaveTextContent(/^5$/);
 fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));
 const last=await screen.findByRole('button',{name:'File 6.xlsx'});
 expect(within(last.closest('tr')).getAllByRole('cell')[0]).toHaveTextContent(/^6$/);
 expect(screen.getByRole('button',{name:'Trang sau'})).toBeDisabled();
 fireEvent.change(screen.getByLabelText('Tìm file'),{target:{value:'File 6'}});
 const result=await screen.findByRole('button',{name:'File 6.xlsx'});
 expect(within(result.closest('tr')).getAllByRole('cell')[0]).toHaveTextContent(/^1$/);
 expect(screen.getByText('Trang 1/1')).toBeVisible();
});

test('uses current file case counts for progress and still opens the selected workbook',async()=>{
 featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A',archivedAt:null});
 featuresApi.documents.mockResolvedValue({items:[{id:3,fileName:'Case.xlsx',caseCount:200,testedCaseCount:199,progressPercent:100},{id:4,fileName:'Empty.xlsx',caseCount:0,testedCaseCount:0,progressPercent:0}],totalItems:2,totalPages:1});
 const open=vi.fn();render(<TestingFeaturePage projectId={1} featureId={2} onOpenDocument={open} onBack={()=>{}}/>);
 const progress=await screen.findByRole('progressbar',{name:'Tiến độ Case.xlsx'});
 expect(progress).toHaveAttribute('aria-valuenow','199');expect(progress).toHaveAttribute('aria-valuemax','200');expect(progress).toHaveAttribute('aria-valuetext','199/200 case · 99.5%');
 expect(screen.getByRole('progressbar',{name:'Tiến độ Empty.xlsx'})).toHaveAttribute('aria-valuetext','Chưa có case');
 fireEvent.click(screen.getByRole('button',{name:'Case.xlsx'}));expect(open).toHaveBeenCalledWith(3);
});

test('filters hidden files before pagination and restores without changing the search',async()=>{
 let restored=false;featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A'});
 featuresApi.documents.mockImplementation(async(p,f,{archived})=>({items:archived&&!restored?[{id:3,fileName:'Hidden.xlsx',version:7,canRestore:true}]:[],totalItems:archived&&!restored?1:0,totalPages:archived&&!restored?1:0}));
 featuresApi.restoreDocument.mockImplementation(async()=>{restored=true;});
 render(<TestingFeaturePage projectId={1} featureId={2}/>);await screen.findByLabelText('Hiển thị file');
 fireEvent.change(screen.getByLabelText('Tìm file'),{target:{value:'Hidden'}});
 fireEvent.change(await screen.findByLabelText('Hiển thị file'),{target:{value:'hidden'}});
 await screen.findByRole('button',{name:'Hidden.xlsx'});fireEvent.click(screen.getByRole('button',{name:/^Khôi phục file/}));
 await screen.findByText('Đã khôi phục file.');expect(featuresApi.restoreDocument).toHaveBeenCalledWith(1,2,3,expect.objectContaining({expectedVersion:7,requestKey:expect.any(String)}));
 expect(screen.getByLabelText('Tìm file')).toHaveValue('Hidden');expect(screen.getByLabelText('Hiển thị file')).toHaveValue('hidden');
});
test('failed restore has an error and reload reads without automatically repeating the write',async()=>{
 featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A'});featuresApi.documents.mockResolvedValue({items:[{id:3,fileName:'Hidden.xlsx',version:7,canRestore:true}],totalItems:1,totalPages:1});featuresApi.restoreDocument.mockReset().mockRejectedValue(new Error('Server refused restore'));
 render(<TestingFeaturePage projectId={1} featureId={2}/>);fireEvent.change(await screen.findByLabelText('Hiển thị file'),{target:{value:'hidden'}});fireEvent.click(await screen.findByRole('button',{name:/^Khôi phục file/}));
 await screen.findByText('Server refused restore');expect(screen.queryByText('Đã khôi phục file.')).not.toBeInTheDocument();fireEvent.click(screen.getByRole('button',{name:"Thử lại danh sách"}));await screen.findByRole('button',{name:/^Khôi phục file/});expect(featuresApi.restoreDocument).toHaveBeenCalledTimes(1);
});
test('returns to the remaining file page after hiding the last file on page two',async()=>{
 let hidden=false;featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A',archivedAt:null});featuresApi.hideDocument.mockImplementation(async()=>{hidden=true;});
 featuresApi.documents.mockImplementation(async(p,f,{page})=>({items:hidden&&page===1?[]:[{id:3,fileName:'Remaining.xlsx',version:0}],totalItems:hidden?20:21,totalPages:hidden?1:2}));
 render(<TestingFeaturePage projectId={1} featureId={2}/>);await screen.findByRole('button',{name:'Remaining.xlsx'});
 fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));await screen.findByText('Trang 2/2');
 fireEvent.click(screen.getByRole('button',{name:/^Xóa khỏi danh sách/}));expect(featuresApi.hideDocument).not.toHaveBeenCalled();fireEvent.click(screen.getByRole('button',{name:'Xác nhận'}));
 await screen.findByText('Trang 1/1');expect(screen.getByRole('button',{name:'Remaining.xlsx'})).toBeVisible();
});
test('returns to the remaining hidden page after restoring its last file',async()=>{
 let restored=false;featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A'});featuresApi.restoreDocument.mockImplementation(async()=>{restored=true;});
 featuresApi.documents.mockImplementation(async(p,f,{page,archived})=>({items:archived&&!(restored&&page===1)?[{id:3,fileName:'Recover.xlsx',version:2,canRestore:true}]:[],totalItems:restored?20:21,totalPages:restored?1:2}));
 render(<TestingFeaturePage projectId={1} featureId={2}/>);fireEvent.change(await screen.findByLabelText('Hiển thị file'),{target:{value:'hidden'}});await screen.findByRole('button',{name:'Recover.xlsx'});fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));await screen.findByText('Trang 2/2');fireEvent.click(screen.getByRole('button',{name:/^Khôi phục file/}));await screen.findByText('Trang 1/1');expect(screen.getByLabelText('Hiển thị file')).toHaveValue('hidden');
});
test('reports current hidden visibility instead of restored success for an old restore replay',async()=>{
 featuresApi.get.mockResolvedValue({id:2,name:'Đợt kiểm thử A'});featuresApi.documents.mockResolvedValue({items:[{id:3,fileName:'Hidden.xlsx',version:7,canRestore:true}],totalItems:1,totalPages:1});featuresApi.restoreDocument.mockResolvedValue({id:3,archived:true,version:9});
 render(<TestingFeaturePage projectId={1} featureId={2}/>);fireEvent.change(await screen.findByLabelText('Hiển thị file'),{target:{value:'hidden'}});fireEvent.click(await screen.findByRole('button',{name:/^Khôi phục file/}));await screen.findByText('Yêu cầu trước đã xử lý; file hiện đã ẩn lại.');expect(screen.queryByText('Đã khôi phục file.')).not.toBeInTheDocument();
});
