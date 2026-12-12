import React from 'react';
import {render,screen,fireEvent,waitFor} from '@testing-library/react';
import {describe,it,expect,vi} from 'vitest';
import {TestDashboards,periodRange} from './TestDashboards';

describe('test dashboards',()=>{
 it('shows status counts inside each cycle progress without losing Fixed or NA',async()=>{
  const api={analytics:vi.fn().mockResolvedValue({activity:[],allocation:[],returns:[]})};
  render(<TestDashboards projectId={9} api={api} summary={{features:[{id:1,name:'Cycle A',caseCount:20,testedCaseCount:15,progressPercent:75,ok:8,ng:3,pending:2,fixed:1,na:1}],issues:[]}}/>);
  expect(screen.queryByText('OK: 8')).toBeNull();
  expect(screen.getByRole('button',{name:'Tổng quan',exact:true})).toHaveAttribute('aria-pressed','true');
  fireEvent.click(screen.getByRole('button',{name:'Chi tiết',exact:true}));
  for(const label of ['OK: 8','NG: 3','Pending: 2','Fixed: 1','NA: 1','Chưa test: 5'])expect(screen.getByText(label)).toBeVisible();
  const bar=screen.getByRole('progressbar',{name:'Tiến độ Cycle A'});
  expect(bar).toHaveAttribute('aria-valuenow','75');
  expect(bar.querySelector('[title="OK: 8"]')).toHaveStyle({width:'40%'});
  fireEvent.click(screen.getByRole('button',{name:'Tổng quan',exact:true}));
  expect(screen.queryByText('OK: 8')).toBeNull();
  expect(bar.querySelector('[title="Đã test: 15"]')).toHaveStyle({width:'75%'});
  await screen.findByText('Chưa ghi nhận hoạt động test trong kỳ này.');
 });
 it('uses rolling month ranges and clamps the last day',()=>{
  expect(periodRange('1','2026-12-12')).toEqual({from:'2026-11-12',to:'2026-12-12'});
  expect(periodRange('1','2024-03-31')).toEqual({from:'2024-02-29',to:'2024-03-31'});
  expect(periodRange('3','2026-12-12')).toEqual({from:'2026-09-12',to:'2026-12-12'});
  expect(periodRange('6','2026-12-12')).toEqual({from:'2026-06-12',to:'2026-12-12'});
  expect(periodRange('all','2026-12-12')).toEqual({from:'1000-01-01',to:'2026-12-12'});
 });
 it('shows one bar per tester and distinct returned tickets, with period filters',async()=>{
  const api={analytics:vi.fn().mockResolvedValue({activity:[{actorId:'a',actorName:'Tester A',tested:10,defective:2}],allocation:[{actorId:'',actorName:'Chưa phân công',assigned:4,tested:1}],returns:[{id:1,ticketId:3,ticketNo:3,title:'Lỗi A',kind:'reopened'},{id:2,ticketId:3,ticketNo:3,title:'Lỗi A',kind:'rejected'}]})};
  render(<TestDashboards projectId={9} api={api} summary={{features:[],issues:[]}}/>);
  await screen.findByText('Tester A');
  expect(screen.queryByText('2 / 10 case có lỗi · 20%')).toBeNull();
  expect(screen.getByTitle('Case có Bug: 2')).toHaveTextContent('2');
  expect(screen.getByTitle('Case chưa có Bug: 8')).toHaveTextContent('8');
  expect(screen.getAllByRole('img',{name:/Tester A/})).toHaveLength(1);
  expect(screen.getByText('1 ticket khác nhau · 2 lần mở lại/trả lại')).toBeInTheDocument();
  fireEvent.click(screen.getByRole('button',{name:'3 tháng'}));
  await waitFor(()=>expect(api.analytics).toHaveBeenCalledTimes(2));
 });
 it('clears old activity on scope change and ignores stale responses',async()=>{
  let finish;
  const api={analytics:vi.fn().mockReturnValueOnce(new Promise(resolve=>{finish=resolve;})).mockResolvedValue({activity:[],allocation:[],returns:[]})};
  const view=render(<TestDashboards projectId={9} featureId="15" api={api} summary={{}}/>);
  view.rerender(<TestDashboards projectId={9} featureId="14" api={api} summary={{}}/>);
  await screen.findByText('Chưa ghi nhận hoạt động test trong kỳ này.');
  finish({activity:[{actorId:'old',actorName:'Old scope',tested:9,defective:3}],allocation:[],returns:[]});
  await waitFor(()=>expect(screen.queryByText('Old scope')).toBeNull());
 });
 it('supports all time and custom dates without requesting an inverted range',async()=>{
  const api={analytics:vi.fn().mockResolvedValue({activity:[],allocation:[],returns:[]})};
  render(<TestDashboards projectId={9} api={api} summary={{}}/>);
  await screen.findByText('Chưa ghi nhận hoạt động test trong kỳ này.');
  fireEvent.click(screen.getByRole('button',{name:'Toàn bộ',exact:true}));
  await waitFor(()=>expect(api.analytics).toHaveBeenLastCalledWith(9,expect.objectContaining({from:'1000-01-01'}),expect.anything()));
  expect(screen.getByLabelText('Từ ngày')).toHaveValue('');
  fireEvent.change(screen.getByLabelText('Từ ngày'),{target:{value:'9999-01-01'}});
  expect(await screen.findByRole('alert')).toHaveTextContent('Chọn ngày bắt đầu');
  expect(api.analytics).toHaveBeenCalledTimes(2);
  fireEvent.change(screen.getByLabelText('Từ ngày'),{target:{value:'2026-01-01'}});
  await waitFor(()=>expect(api.analytics).toHaveBeenCalledTimes(3));
  expect(screen.getByRole('button',{name:'Toàn bộ',exact:true})).toHaveAttribute('aria-pressed','false');
 });
 it('reports failed reads and allows retry',async()=>{
  const api={analytics:vi.fn().mockRejectedValueOnce(new Error('Mất kết nối')).mockResolvedValue({activity:[],allocation:[],returns:[]})};
  render(<TestDashboards projectId={9} api={api} summary={{}}/>);
  expect(await screen.findByRole('alert')).toHaveTextContent('Mất kết nối');
  fireEvent.click(screen.getByRole('button',{name:'Tải lại dashboard'}));
  expect(await screen.findByText('Chưa ghi nhận hoạt động test trong kỳ này.')).toBeVisible();
 });
});
