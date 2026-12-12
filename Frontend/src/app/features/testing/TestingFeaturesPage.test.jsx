import React from 'react';
import {act,render,screen,fireEvent,waitFor} from '@testing-library/react';
import {afterEach,beforeEach,expect,test,vi} from 'vitest';
import {TestingFeaturesPage} from './TestingFeaturesPage';
import {featuresApi} from '../../services/api/features';
vi.mock('../../services/api/features',()=>({featuresApi:{list:vi.fn(),create:vi.fn(),archive:vi.fn(),restore:vi.fn(),update:vi.fn()}}));
vi.mock('../auth/AuthProvider',()=>({useAuth:()=>({hasRole:role=>role==='ADMIN'})}));
vi.mock('../projects/ProjectProvider',()=>({useProject:()=>({currentProject:{id:1,name:'Dự án thử',projectRole:'PM'}})}));
afterEach(()=>{vi.unstubAllEnvs();vi.useRealTimers();});
beforeEach(()=>{vi.resetAllMocks();featuresApi.list.mockResolvedValue({items:[{id:21,name:'Kiểm thử tháng10',environment:'Server riêng',description:'Đợt kiểm thử',createdAt:'2026-10-18T17:30:00Z',version:0,caseCount:5,testedCaseCount:3}],totalItems:1,totalPages:1});});
test('shows saved environment and version instead of legacy environment text',async()=>{
 featuresApi.list.mockResolvedValue({items:[{id:21,name:'Đợt A',environment:'Legacy QA',selectedEnvironmentName:'idec-test1',selectedTestVersionName:'1.2.0(101)',caseCount:0,testedCaseCount:0}],totalItems:1,totalPages:1});
 render(<TestingFeaturesPage projectId={1}/>);
 expect(await screen.findByText('idec-test1')).toBeVisible();
 expect(screen.getByText('Version: 1.2.0(101)')).toBeVisible();
 expect(screen.queryByText('Legacy QA')).not.toBeInTheDocument();
});

test('opens the chosen test round from project Đợt kiểm thử',async()=>{
  const open=vi.fn();render(<TestingFeaturesPage projectId={1} onOpenFeature={open}/>);
  fireEvent.click(await screen.findByRole('button',{name:'Kiểm thử tháng10'}));
  expect(open).toHaveBeenCalledWith(21);
});
test('keeps Đợt kiểm thử fields when saving fails',async()=>{
  featuresApi.create.mockRejectedValue(new Error('Mạng chưa ổn định'));
  render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
  fireEvent.click(screen.getByRole('button',{name:'Tạo Đợt kiểm thử'}));
  fireEvent.change(screen.getByLabelText('Tên Đợt kiểm thử'),{target:{value:'Đợt đang nhập'}});
  fireEvent.change(screen.getByLabelText('Môi trường / server'),{target:{value:'Server tự do'}});
  fireEvent.click(screen.getByRole('button',{name:'Lưu Đợt kiểm thử'}));
  expect(await screen.findByRole('alert')).toHaveTextContent('Mạng chưa ổn định');
  expect(screen.getByLabelText('Tên Đợt kiểm thử')).toHaveValue('Đợt đang nhập');expect(screen.getByLabelText('Môi trường / server')).toHaveValue('Server tự do');
});
test('shows measurable Đợt kiểm thử progress without marking a nearly finished scope complete',async()=>{
 featuresApi.list.mockResolvedValue({items:[{id:21,name:'Gần hoàn tất',version:0,caseCount:200,testedCaseCount:199}],totalItems:1,totalPages:1});
 render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
 const progress=await screen.findByRole('progressbar',{name:'Tiến độ Gần hoàn tất'});
 expect(progress).toHaveAttribute('aria-valuenow','199');expect(progress).toHaveAttribute('aria-valuemax','200');
 expect(progress).toHaveAttribute('aria-valuetext','199/200 case · 99.5%');
 expect(screen.queryByText(/100%/)).not.toBeInTheDocument();
});

test('automatically applies combined server filters from page zero and resets them with an icon',async()=>{
 const original={id:21,name:'Đợt kiểm thử ban đầu',version:0,caseCount:5,testedCaseCount:3};
 featuresApi.list.mockImplementation(async(p,filters)=>filters.createdFrom
  ? {items:[{...original,id:99,name:'Đợt kiểm thử ngày đã chọn'}],totalItems:1,totalPages:1}
  : {items:[original],totalItems:41,totalPages:3});
 render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
 await screen.findByRole('button',{name:'Đợt kiểm thử ban đầu'});
 fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));
 await screen.findByText('Trang 2/3');
 expect(screen.queryByRole('button',{name:'Áp dụng'})).not.toBeInTheDocument();
 fireEvent.change(screen.getByLabelText('Tìm Đợt kiểm thử'),{target:{value:'Server thử'}});
 fireEvent.change(screen.getByLabelText('Tạo từ ngày'),{target:{value:'2026-10-01'}});
 fireEvent.change(screen.getByLabelText('Đến hết ngày'),{target:{value:'2026-10-19'}});
 fireEvent.change(screen.getByLabelText('Sắp xếp'),{target:{value:'name-asc'}});
 fireEvent.click(screen.getByLabelText('Đã lưu trữ'));
 expect(await screen.findByRole('button',{name:'Đợt kiểm thử ngày đã chọn'})).toBeVisible();
 expect(featuresApi.list).toHaveBeenLastCalledWith(1,{page:0,keyword:'Server thử',archived:true,createdFrom:'2026-10-01',createdTo:'2026-10-19',sort:'name-asc'});
 expect(screen.getByText('Trang 1/1')).toBeVisible();
 expect(screen.getByRole('button',{name:'Khôi phục'})).toBeVisible();
 const reset=screen.getByRole('button',{name:'Xóa bộ lọc'});
 expect(reset).toHaveTextContent('');
 fireEvent.click(reset);
 expect(await screen.findByRole('button',{name:'Đợt kiểm thử ban đầu'})).toBeVisible();
 expect(screen.getByLabelText('Tìm Đợt kiểm thử')).toHaveValue('');
 expect(screen.getByLabelText('Tạo từ ngày')).toHaveValue('');
 expect(screen.getByLabelText('Đến hết ngày')).toHaveValue('');
 expect(screen.getByLabelText('Đã lưu trữ')).not.toBeChecked();
 expect(screen.getByLabelText('Sắp xếp')).toHaveValue('created-desc');
 expect(screen.getByText('Trang 1/3')).toBeVisible();
});

test('rejects a reversed date range without requesting or replacing the visible list',async()=>{
 render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
 await screen.findByRole('button',{name:'Kiểm thử tháng10'});
 fireEvent.change(screen.getByLabelText('Tạo từ ngày'),{target:{value:'2026-10-19'}});
 await waitFor(()=>expect(featuresApi.list).toHaveBeenCalledTimes(2));
 await screen.findByRole('button',{name:'Kiểm thử tháng10'});
 fireEvent.change(screen.getByLabelText('Đến hết ngày'),{target:{value:'2026-10-01'}});
 expect(await screen.findByRole('alert')).toHaveTextContent('Ngày bắt đầu không được sau ngày kết thúc');
 expect(screen.getByLabelText('Tạo từ ngày')).toHaveAttribute('aria-invalid','true');
 expect(screen.getByLabelText('Đến hết ngày')).toHaveAttribute('aria-invalid','true');
 expect(featuresApi.list).toHaveBeenCalledTimes(2);
 expect(screen.getByRole('button',{name:'Kiểm thử tháng10'})).toBeVisible();
 fireEvent.change(screen.getByLabelText('Đến hết ngày'),{target:{value:'2026-10-25'}});
 await waitFor(()=>expect(featuresApi.list).toHaveBeenLastCalledWith(1,expect.objectContaining({createdFrom:'2026-10-19',createdTo:'2026-10-25'})));
 expect(screen.queryByRole('alert')).not.toBeInTheDocument();
});

test('debounces typing and cancels a pending search when filters are reset',async()=>{
 render(<TestingFeaturesPage projectId={1}/>);
 await screen.findByRole('button',{name:'Kiểm thử tháng10'});
 vi.useFakeTimers();
 const search=screen.getByLabelText('Tìm Đợt kiểm thử');
 fireEvent.change(search,{target:{value:'Se'}});
 await act(async()=>{vi.advanceTimersByTime(200);});
 fireEvent.change(search,{target:{value:' Server thử '}});
 await act(async()=>{vi.advanceTimersByTime(299);});
 expect(featuresApi.list).toHaveBeenCalledTimes(1);
 await act(async()=>{vi.advanceTimersByTime(1);});
 expect(featuresApi.list).toHaveBeenCalledTimes(2);
 expect(featuresApi.list).toHaveBeenLastCalledWith(1,expect.objectContaining({keyword:'Server thử'}));
 fireEvent.change(search,{target:{value:'Không được gửi'}});
 fireEvent.click(screen.getByRole('button',{name:'Xóa bộ lọc'}));
 await act(async()=>{vi.advanceTimersByTime(500);});
 expect(search).toHaveValue('');
 expect(featuresApi.list).toHaveBeenCalledTimes(3);
 expect(featuresApi.list).toHaveBeenLastCalledWith(1,expect.objectContaining({keyword:''}));
});

test('does not request a partially entered year outside date bounds and clears its error on reset',async()=>{
 render(<TestingFeaturesPage projectId={1}/>);
 await screen.findByRole('button',{name:'Kiểm thử tháng10'});
 fireEvent.change(screen.getByLabelText('Tạo từ ngày'),{target:{value:'0002-10-19'}});
 expect(await screen.findByRole('alert')).toHaveTextContent('Nhập ngày hợp lệ');
 expect(featuresApi.list).toHaveBeenCalledTimes(1);
 fireEvent.click(screen.getByRole('button',{name:'Xóa bộ lọc'}));
 expect(screen.queryByRole('alert')).not.toBeInTheDocument();
 expect(screen.getByLabelText('Tạo từ ngày')).toHaveValue('');
 expect(screen.getByRole('button',{name:'Kiểm thử tháng10'})).toBeVisible();
});

test('holds a pending search while archiving then applies it after the mutation finishes',async()=>{
 let finishArchive;
 featuresApi.archive.mockImplementation(()=>new Promise(resolve=>{finishArchive=resolve;}));
 render(<TestingFeaturesPage projectId={1}/>);
 await screen.findByRole('button',{name:'Kiểm thử tháng10'});
 vi.useFakeTimers();
 fireEvent.change(screen.getByLabelText('Tìm Đợt kiểm thử'),{target:{value:'Server'}});
 fireEvent.click(screen.getByRole('button',{name:'Lưu trữ'}));
 await act(async()=>{vi.advanceTimersByTime(500);});
 expect(featuresApi.list).toHaveBeenCalledTimes(1);
 await act(async()=>{finishArchive({});});
 expect(featuresApi.list).toHaveBeenCalledTimes(2);
 await act(async()=>{vi.advanceTimersByTime(300);});
 expect(featuresApi.list).toHaveBeenCalledTimes(3);
 expect(featuresApi.list).toHaveBeenLastCalledWith(1,expect.objectContaining({keyword:'Server'}));
 expect(screen.getByLabelText('Tìm Đợt kiểm thử')).toBeEnabled();
});

test('allows filtering during a read and ignores an older response arriving last',async()=>{
 let finishOlder;
 featuresApi.list.mockImplementation((p,filters)=>filters.sort==='name-asc'
  ? new Promise(resolve=>{finishOlder=resolve;})
  : Promise.resolve({items:[{id:21,name:filters.archived?'Đợt đã lưu trữ':'Đợt đang sử dụng'}],totalItems:1,totalPages:1}));
 render(<TestingFeaturesPage projectId={1}/>);
 await screen.findByRole('button',{name:'Đợt đang sử dụng'});
 fireEvent.change(screen.getByLabelText('Sắp xếp'),{target:{value:'name-asc'}});
 await screen.findByRole('status');
 fireEvent.change(screen.getByLabelText('Sắp xếp'),{target:{value:'created-asc'}});
 fireEvent.click(screen.getByLabelText('Đã lưu trữ'));
 await screen.findByRole('button',{name:'Đợt đã lưu trữ'});
 await act(async()=>{finishOlder({items:[{id:22,name:'Phản hồi cũ'}],totalItems:1,totalPages:1});});
 expect(screen.queryByRole('button',{name:'Phản hồi cũ'})).not.toBeInTheDocument();
 expect(screen.getByRole('button',{name:'Đợt đã lưu trữ'})).toBeVisible();
});

test('shows the creation timestamp in Vietnam time to match the date filter',async()=>{
 render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
 expect(await screen.findByText(/19\/10\/2026/)).toHaveTextContent('00:30');
});

test('treats the actual timezone-less UTC backend timestamp as UTC',async()=>{
 vi.stubEnv('TZ','Asia/Ho_Chi_Minh');
 featuresApi.list.mockResolvedValue({items:[{id:21,name:'Ngày UTC',createdAt:'2026-10-18T17:30:00.000000',caseCount:0,testedCaseCount:0}],totalItems:1,totalPages:1});
 render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
 expect(await screen.findByText(/19\/10\/2026/)).toHaveTextContent('00:30');
});

test('keeps pagination locked while archiving and reloads the same applied page',async()=>{
 let finishArchive;
 featuresApi.archive.mockImplementation(()=>new Promise(resolve=>{finishArchive=resolve;}));
 featuresApi.list.mockResolvedValue({items:[{id:21,name:'Đợt kiểm thử đang lưu trữ',version:0,caseCount:0,testedCaseCount:0}],totalItems:60,totalPages:3});
 render(<TestingFeaturesPage projectId={1} onOpenFeature={()=>{}}/>);
 await screen.findByRole('button',{name:'Đợt kiểm thử đang lưu trữ'});
 fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));
 await screen.findByText('Trang 2/3');
 fireEvent.click(screen.getByRole('button',{name:'Lưu trữ'}));
 expect(screen.getByLabelText('Tìm Đợt kiểm thử')).toBeDisabled();
 expect(screen.getByLabelText('Đã lưu trữ')).toBeDisabled();
 expect(screen.getByRole('button',{name:'Xóa bộ lọc'})).toBeDisabled();
 expect(screen.getByRole('button',{name:'Trang trước'})).toBeDisabled();
 expect(screen.getByRole('button',{name:'Trang sau'})).toBeDisabled();
 fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));
 expect(featuresApi.list).toHaveBeenCalledTimes(2);
 finishArchive({});
 await waitFor(()=>expect(featuresApi.list).toHaveBeenCalledTimes(3));
 expect(featuresApi.list).toHaveBeenLastCalledWith(1,{page:1,keyword:'',archived:false,createdFrom:'',createdTo:'',sort:'created-desc'});
 await waitFor(()=>expect(screen.getByRole('button',{name:'Trang sau'})).toBeEnabled());
 expect(screen.getByText('Trang 2/3')).toBeVisible();
});
test('returns to the remaining page after archiving the last item on page two',async()=>{
 let archived=false;featuresApi.archive.mockImplementation(async()=>{archived=true;});
 featuresApi.list.mockImplementation(async(p,{page})=>({items:archived&&page===1?[]:[{id:21,name:'Remaining feature',version:0}],totalItems:archived?20:21,totalPages:archived?1:2}));
 render(<TestingFeaturesPage projectId={1}/>);await screen.findByRole('button',{name:'Remaining feature'});
 fireEvent.click(screen.getByRole('button',{name:'Trang sau'}));await screen.findByText('Trang 2/2');
 fireEvent.click(screen.getByRole('button',{name:'Lưu trữ'}));
 await screen.findByText('Trang 1/1');expect(screen.getByRole('button',{name:'Remaining feature'})).toBeVisible();
});
