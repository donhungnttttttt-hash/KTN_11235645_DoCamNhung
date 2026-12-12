import {fireEvent as refreshEvent} from '@testing-library/react';
import React from 'react';
import {render,screen,fireEvent,waitFor,act,within} from '@testing-library/react';
import {it,expect,vi} from 'vitest';
import {FeatureIssueDetail} from './FeatureIssueDetail';
const ticketDefaults=()=>({responsibilities:vi.fn().mockResolvedValue({canManage:false,members:[{membershipId:11,userId:'u11',displayName:'Eligible User',projectRole:'USER',systemRole:'USER',duties:[],version:0}]})});

it.each(['Current Developer',null])('identifies the current assignee separately from the creator for read-only viewers (%s)',async(assignee)=>{
 const item={id:7,key:'P-7',title:'Read only',type:'BUG',creator:'Reporting Tester',createdAt:'2026-10-17T08:20:21Z',assignee,canAssign:false};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 const assignment=await screen.findByLabelText('Phân công hiện tại');
 expect(within(screen.getByRole('region',{name:'Ghi chú bổ sung'})).getByLabelText('Phân công hiện tại')).toBe(assignment);
 expect(assignment).toHaveTextContent('Người phụ trách');
 expect(assignment).toHaveTextContent(assignee||'Chưa phân công');
 expect(assignment).not.toHaveTextContent('Reporting Tester');
 if(assignee)expect(within(assignment).getByRole('img',{name:`Ảnh đại diện ${assignee}`})).toHaveTextContent('CD');
 else expect(within(assignment).queryByRole('img')).not.toBeInTheDocument();
 const creator=within(screen.getByRole('region',{name:'Ghi chú bổ sung'})).getByRole('group',{name:'Thông tin người tạo'});
 expect(creator).toHaveTextContent('Reporting Tester');
 expect(creator).not.toHaveTextContent('Ngày tạo');
 const heading=screen.getByRole('heading',{name:'P-7 · Read only'}).closest('header');
 expect(within(heading).getByText(/Ngày tạo/)).toHaveTextContent('Ngày tạo 15:20:21 17/10/2026');
 expect(screen.queryByLabelText('Người phụ trách')).not.toBeInTheDocument();
 expect(api.responsibilities).not.toHaveBeenCalled();
});

it('shows the assigned person photo with a fallback and refreshes it after reassignment',async()=>{
 const item={id:7,key:'P-7',title:'Assigned Ticket',type:'BUG',creator:'Reporting Tester',assignee:'Nguyễn An',assigneeMembershipId:10,assigneeAvatarUrl:'/api/v1/projects/1/issues/7/assignee-avatar?membershipId=10&v=1'};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValueOnce(item).mockResolvedValue({...item,assignee:'Trần Bình',assigneeMembershipId:11,assigneeAvatarUrl:'/api/v1/projects/1/issues/7/assignee-avatar?membershipId=11&v=2'}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 const avatar=await screen.findByRole('img',{name:'Ảnh đại diện Nguyễn An'});
 expect(avatar.querySelector('img')).toHaveAttribute('src',item.assigneeAvatarUrl);
 fireEvent.error(avatar.querySelector('img'));
 expect(avatar).toHaveTextContent('NA');expect(avatar.querySelector('img')).toBeNull();
 refreshEvent.focus(window);
 const updated=await screen.findByRole('img',{name:'Ảnh đại diện Trần Bình'});
 expect(updated.querySelector('img')).toHaveAttribute('src','/api/v1/projects/1/issues/7/assignee-avatar?membershipId=11&v=2');
 expect(screen.queryByRole('img',{name:'Ảnh đại diện Nguyễn An'})).not.toBeInTheDocument();
});

it('shows the saved assignee without changing assignment on comments, then reflects a confirmed reassignment',async()=>{
 const item={id:7,key:'P-7',title:'Assigned Ticket',type:'BUG',creator:'Reporting Tester',assignee:'Current Developer',assigneeMembershipId:10,version:2,canAssign:true,canComment:true};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([]),action:vi.fn().mockResolvedValueOnce({...item,version:3}).mockResolvedValue({...item,assignee:'Eligible User',assigneeMembershipId:11,version:4})};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 fireEvent.focus(await screen.findByLabelText('Ghi chú Ticket'));
 await screen.findByRole('option',{name:'Eligible User'});
 const select=screen.getByLabelText('Người phụ trách');
 expect(within(select).getByRole('option',{name:'Giữ nguyên: Current Developer'})).toHaveValue('');
 expect(screen.getByRole('button',{name:'Đăng'})).toBeDisabled();
 fireEvent.change(screen.getByLabelText('Ghi chú Ticket'),{target:{value:'A note'}});
 fireEvent.click(screen.getByRole('button',{name:'Đăng'}));
 await screen.findByText('Đã lưu cập nhật Ticket.');
 expect(api.action.mock.calls[0][2]).not.toHaveProperty('assigneeMembershipId');
 fireEvent.change(select,{target:{value:'11'}});
 expect(screen.getByLabelText('Phân công hiện tại')).toHaveTextContent('Current Developer');
 fireEvent.click(screen.getByRole('button',{name:'Đăng'}));
 fireEvent.click(screen.getByRole('button',{name:'Xác nhận cập nhật'}));
 await waitFor(()=>expect(screen.getByLabelText('Phân công hiện tại')).toHaveTextContent('Eligible User'));
 expect(api.action.mock.calls[1][2]).toMatchObject({assigneeMembershipId:11,expectedVersion:3});
 expect(within(select).getByRole('option',{name:'Giữ nguyên: Eligible User'})).toHaveValue('');
});

it('edits content in its existing detail sections and cancels without saving',async()=>{
 const item={id:7,key:'P-7',title:'Original title',description:'Original description',type:'BUG',steps:'Steps',expectedResult:'Expected',actualResult:'Actual',environment:'Staging',version:2,canEdit:true};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([]),update:vi.fn()};
 const {container}=render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Sửa nội dung Ticket'}));
 const title=screen.getByLabelText('Tiêu đề Ticket'),description=screen.getByLabelText('Mô tả Ticket');
 expect(title.closest('.ticket-detail-heading')).not.toBeNull();
 expect(description.closest('.ticket-content-section')).not.toBeNull();
 expect(screen.getByLabelText('Môi trường phát hiện').closest('.ticket-detail-content')).not.toBeNull();
 expect(screen.getByRole('region',{name:'Ghi chú bổ sung'})).toBeVisible();
 expect(screen.queryByText('Thông tin kiểm thử và nguồn phát hiện')).not.toBeInTheDocument();
 expect(screen.queryByText('Original description',{selector:'p'})).not.toBeInTheDocument();
 expect(container.querySelector('fieldset legend')).toBeNull();
 fireEvent.change(title,{target:{value:'Unsaved title'}});
 fireEvent.change(description,{target:{value:'Unsaved description'}});
 fireEvent.click(screen.getByRole('button',{name:'Hủy sửa'}));
 expect(screen.getByRole('heading',{name:'P-7 · Original title'})).toBeVisible();
 expect(screen.getByText('Original description')).toBeVisible();
 expect(screen.queryByLabelText('Tiêu đề Ticket')).not.toBeInTheDocument();
 expect(api.update).not.toHaveBeenCalled();
 expect(screen.getByRole('button',{name:'Sửa nội dung Ticket'})).toHaveFocus();
});

it('lets a comment-only creator send a note without an empty change panel or change instructions',async()=>{
 const item={id:7,key:'P-7',title:'Assigned to another User',type:'BUG',monkey:true,version:5,canComment:true,canAssign:false,canConvertToBug:false,allowedTransitions:[]};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([]),action:vi.fn().mockResolvedValue({...item,version:6})};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 const note=await screen.findByLabelText('Ghi chú Ticket');
 expect(screen.queryByRole('group',{name:'Thay đổi cùng bình luận'})).not.toBeInTheDocument();
 expect(screen.queryByText(/Bỏ trống lựa chọn để giữ nguyên/)).not.toBeInTheDocument();
 expect(screen.queryByRole('combobox')).not.toBeInTheDocument();
 fireEvent.change(note,{target:{value:'Creator follow-up'}});fireEvent.click(screen.getByRole('button',{name:'Đăng'}));
 await waitFor(()=>expect(api.action).toHaveBeenCalledTimes(1));
 expect(api.action.mock.calls[0][2]).toEqual({expectedVersion:5,body:'Creator follow-up',requestKey:expect.any(String)});
 expect(api.responsibilities).not.toHaveBeenCalled();await waitFor(()=>expect(note).toHaveValue(''));
});

it('renders the restored Monkey history event in Vietnamese',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Restored Monkey',type:'BUG',monkey:true}),comments:vi.fn().mockResolvedValue([]),history:vi.fn().mockResolvedValue([{id:3,eventType:'RESTORE',actorName:'Project PM',createdAt:'2026-11-03T12:00:00Z'}])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);fireEvent.click(await screen.findByRole('button',{name:'Xem lịch sử Ticket'}));
 expect(await screen.findByText(/· Khôi phục/)).toBeVisible();expect(screen.queryByText(/· RESTORE/)).not.toBeInTheDocument();
});


it.each(['BUG','QA'])('shows current Đợt kiểm thử information for %s and refreshes it without changing an Ticket draft',async(type)=>{
 const item={id:7,key:'P-7',title:'Ticket',type,monkey:type==='BUG',featureId:8,featureName:'Test 25 tháng 10',featureEnvironment:'idec-test100',featureDescription:'Sử dụng test ST app Duolingo\nDòng thứ hai',description:'Ticket description',canComment:true};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValueOnce(item).mockResolvedValue({...item,featureName:'Updated Đợt kiểm thử',featureEnvironment:'staging-200',featureDescription:'<script>plain text</script>'}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={42} id={7} api={api}/>);
 const context=within(await screen.findByRole('region',{name:'Thông tin Đợt kiểm thử hiện tại'}));
 expect(context.getByText('Test 25 tháng 10')).toBeInTheDocument();
 expect(context.getByText('Môi trường / server')).toBeInTheDocument();
 expect(context.getByText('idec-test100')).toBeInTheDocument();
 expect(context.getByText(/Sử dụng test ST app Duolingo/)).toHaveTextContent('Dòng thứ hai');
 const note=screen.getByLabelText('Ghi chú Ticket');fireEvent.change(note,{target:{value:'Unsaved note'}});
 refreshEvent.focus(window);
 expect(await context.findByText('staging-200')).toBeInTheDocument();
 expect(context.getByText('Updated Đợt kiểm thử')).toBeInTheDocument();
 expect(context.getByText('<script>plain text</script>')).toBeInTheDocument();
 expect(context.queryByText('idec-test100')).not.toBeInTheDocument();
 expect(screen.getByText('Ticket description')).toBeInTheDocument();expect(note).toHaveValue('Unsaved note');
 expect(document.querySelector('.feature-issue-context script')).toBeNull();
});

it.each([undefined,'  '])('labels missing Đợt kiểm thử information explicitly (%s)',async(missing)=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Ticket',type:'QA',featureId:8,featureName:missing,featureEnvironment:missing,featureDescription:null}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={42} id={7} api={api}/>);
 const context=within(await screen.findByRole('region',{name:'Thông tin Đợt kiểm thử hiện tại'}));
 expect(context.getByText('Đợt kiểm thử #8')).toBeInTheDocument();
 expect(context.getByText('Chưa ghi môi trường / server')).toBeInTheDocument();
 expect(context.getByText('Chưa có mô tả Đợt kiểm thử')).toBeInTheDocument();
});

it('links a source Ticket back to its Đợt kiểm thử, file and case without unrelated management fields',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Linked',type:'BUG',featureId:8,featureName:'Login',documentId:9,fileName:'Login.xlsx',rowId:10,caseNo:'TC-001',priority:'HIGH'}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={42} id={7} api={api}/>);
 expect(await screen.findByRole('link',{name:'Mở case TC-001'})).toHaveAttribute('href','#/board/testing/features/8/documents/9?projectId=42&caseId=10');
 expect(screen.getByRole('link',{name:'Mở Đợt kiểm thử Login'})).toHaveAttribute('href','#/board/testing/features/8?projectId=42');
 expect(screen.getByRole('link',{name:'Mở file Login.xlsx'})).toHaveAttribute('href','#/board/testing/features/8/documents/9?projectId=42');
 expect(within(screen.getByRole('region',{name:'Ghi chú bổ sung'})).queryByText('Mức ưu tiên')).not.toBeInTheDocument();
});

it('keeps a manual retest note when saving fails and sends the current issue version',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Ticket',type:'BUG',status:'open',version:2,canComment:true}),comments:vi.fn().mockResolvedValue([]),action:vi.fn().mockRejectedValue(new Error('Chưa lưu ghi chú'))};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 const input=await screen.findByLabelText('Ghi chú Ticket');
 fireEvent.change(input,{target:{value:'Đã xác nhận kiểm thử lại, case hiện OK'}});
 fireEvent.click(screen.getByRole('button',{name:'Đăng'}));
 expect(await screen.findByRole('alert')).toHaveTextContent('Chưa lưu ghi chú');
 expect(input).toHaveValue('Đã xác nhận kiểm thử lại, case hiện OK');
 expect(api.action).toHaveBeenCalledWith(1,7,expect.objectContaining({expectedVersion:2,body:'Đã xác nhận kiểm thử lại, case hiện OK'}),expect.anything());
 fireEvent.click(screen.getByRole('button',{name:'Đăng'}));await waitFor(()=>expect(api.action).toHaveBeenCalledTimes(2));
 expect(api.action.mock.calls[0][2].requestKey).toBe(api.action.mock.calls[1][2].requestKey);
});

it('accepts a newly requested allowed status while the same detail remains open',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Ticket',type:'BUG',status:'open',canTransition:true,allowedTransitions:[{state:'IN_PROGRESS',columnId:'progress',label:'Đang xử lý'},{state:'CLOSED',closureReason:'PROCESSED',columnId:'processed',label:'Đã xử lý'}]}),comments:vi.fn().mockResolvedValue([])};
 const view=render(<FeatureIssueDetail projectId={1} id={7} api={api} initialStatus="progress"/>);expect(await screen.findByLabelText('Trạng thái mới')).toHaveValue('IN_PROGRESS');
 view.rerender(<FeatureIssueDetail projectId={1} id={7} api={api} initialStatus="processed"/>);expect(screen.getByLabelText('Trạng thái mới')).toHaveValue('CLOSED');
});

it('keeps the edit draft and blocks a write until a failed assignment directory is retried',async()=>{

 const item={id:7,key:'P-7',title:'Original',type:'BUG',version:2,steps:'Steps',expectedResult:'Expected',actualResult:'Actual',priority:'MEDIUM',canComment:true,canEdit:true,canAssign:true};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([]),action:vi.fn().mockResolvedValue({...item,assigneeMembershipId:11,version:3})};
 api.responsibilities.mockRejectedValueOnce(new Error('Chưa tải người nhận'));
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);await screen.findByText('Chưa tải người nhận');
 fireEvent.change(screen.getByLabelText('Ghi chú Ticket'),{target:{value:'Draft comment'}});expect(screen.getByLabelText('Người phụ trách')).toBeDisabled();expect(api.action).not.toHaveBeenCalled();
 refreshEvent.focus(window);await screen.findByRole('option',{name:'Eligible User'});expect(screen.getByLabelText('Ghi chú Ticket')).toHaveValue('Draft comment');
 fireEvent.change(screen.getByLabelText('Người phụ trách'),{target:{value:'11'}});fireEvent.click(screen.getByRole('button',{name:'Đăng'}));expect(api.action).not.toHaveBeenCalled();fireEvent.click(screen.getByRole('button',{name:'Xác nhận cập nhật'}));
 await waitFor(()=>expect(api.action).toHaveBeenCalledWith(1,7,expect.objectContaining({assigneeMembershipId:11,body:'Draft comment',expectedVersion:2}),expect.anything()));
});

it('shows read-only content without mutation controls when the API grants no capabilities',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Read only',type:'QA',canEdit:false,canAssign:false,canDelete:false,allowedTransitions:[],canComment:false}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);await screen.findByText('P-7 · Read only');
 for(const name of ['Sửa nội dung Ticket','Xóa Bug monkey','Đăng'])expect(screen.queryByRole('button',{name})).not.toBeInTheDocument();expect(api.responsibilities).not.toHaveBeenCalled();
});

it('does not erase an appended note when an earlier comments read completes late',async()=>{

 let finishRead;const item={id:7,key:'P-7',title:'Ticket',type:'BUG',version:2,canComment:true};
 const api={get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockImplementationOnce(()=>new Promise(resolve=>{finishRead=resolve;})).mockResolvedValue([{id:3,body:'Saved note'}]),action:vi.fn().mockResolvedValue({...item,version:3})};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);const input=await screen.findByLabelText('Ghi chú Ticket');fireEvent.change(input,{target:{value:'Saved note'}});fireEvent.click(screen.getByRole('button',{name:'Đăng'}));await screen.findByText('Saved note');
 await act(async()=>finishRead([]));expect(screen.getByText('Saved note')).toBeInTheDocument();expect(input).toHaveValue('');
});

it('ignores a late command result after the detail changes to another issue',async()=>{
 let finish;const changed=vi.fn(),api={...ticketDefaults(),get:vi.fn((_p,id)=>Promise.resolve({id,key:'P-'+id,title:'Ticket '+id,type:'BUG',version:0,canComment:true})),comments:vi.fn().mockResolvedValue([]),action:vi.fn(()=>new Promise(resolve=>{finish=resolve;}))};
 const view=render(<FeatureIssueDetail projectId={1} id={7} api={api} onChanged={changed}/>);fireEvent.change(await screen.findByLabelText('Ghi chú Ticket'),{target:{value:'Old submission'}});fireEvent.click(screen.getByRole('button',{name:'Đăng'}));
 view.rerender(<FeatureIssueDetail projectId={1} id={8} api={api} onChanged={changed}/>);await screen.findByText('P-8 · Ticket 8');await act(async()=>finish({id:10,body:'Old submission',version:1}));
 expect(screen.queryByText('Old submission')).not.toBeInTheDocument();expect(changed).not.toHaveBeenCalled();expect(api.get).toHaveBeenCalledTimes(2);
});

it('retains a newer note draft and advances the version after atomic action success even if comments refresh fails',async()=>{

 let finish;const item={id:7,key:'P-7',title:'Ticket',type:'BUG',version:2,canComment:true};
 const api={get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValueOnce([]).mockRejectedValueOnce(new Error('Chưa tải ghi chú mới')).mockResolvedValue([{id:4,body:'Next note'}]),action:vi.fn().mockImplementationOnce(()=>new Promise(resolve=>{finish=resolve;})).mockResolvedValue({...item,version:4})};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);const input=await screen.findByLabelText('Ghi chú Ticket');fireEvent.change(input,{target:{value:'Submitted note'}});fireEvent.click(screen.getByRole('button',{name:'Đăng'}));
 fireEvent.change(input,{target:{value:'Next note'}});await act(async()=>finish({...item,version:3}));
 expect(await screen.findByRole('alert')).toHaveTextContent('Chưa tải ghi chú mới');expect(input).toHaveValue('Next note');expect(screen.getByText('Đã lưu cập nhật Ticket.')).toBeInTheDocument();
 fireEvent.click(screen.getByRole('button',{name:'Đăng'}));await waitFor(()=>expect(api.action).toHaveBeenLastCalledWith(1,7,expect.objectContaining({body:'Next note',expectedVersion:3}),expect.anything()));
});

it('retries only a failed comments read while retaining the unsaved note',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Ticket',type:'BUG',version:2,canComment:true}),comments:vi.fn().mockRejectedValueOnce(new Error('Chưa tải ghi chú')).mockResolvedValue([{id:1,body:'Existing note',actorName:'Tester'}])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);const input=await screen.findByLabelText('Ghi chú Ticket');fireEvent.change(input,{target:{value:'My unsaved note'}});await screen.findByText('Chưa tải ghi chú');
 fireEvent.click(screen.getByRole('button',{name:"Thử lại ghi chú"}));expect(await screen.findByText('Existing note')).toBeInTheDocument();expect(input).toHaveValue('My unsaved note');expect(api.get).toHaveBeenCalledTimes(1);
});

it('clears the previous issue editor, comments and history when navigating to another issue',async()=>{
 const api={...ticketDefaults(),get:vi.fn((_p,id)=>Promise.resolve({id,key:'P-'+id,title:'Ticket '+id,type:'BUG',version:0,canEdit:true,canComment:true})),comments:vi.fn((_p,id)=>Promise.resolve([{id,body:'Note '+id,actorName:'Tester'}])),history:vi.fn().mockResolvedValue([{id:1,eventType:'CREATE',actorName:'Old actor'}])};
 const view=render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);fireEvent.click(await screen.findByRole('button',{name:'Sửa nội dung Ticket'}));
 fireEvent.change(screen.getByLabelText('Tiêu đề Ticket'),{target:{value:'Unsaved previous title'}});fireEvent.click(screen.getByRole('button',{name:'Xem lịch sử Ticket'}));await screen.findByText('Old actor');
 view.rerender(<FeatureIssueDetail projectId={1} id={8} api={api}/>);await screen.findByText('P-8 · Ticket 8');
 expect(screen.queryByDisplayValue('Unsaved previous title')).not.toBeInTheDocument();expect(screen.queryByText('Old actor')).not.toBeInTheDocument();expect(screen.queryByText('Note 7')).not.toBeInTheDocument();expect(await screen.findByText('Note 8')).toBeInTheDocument();
});

it('retries a failed detail read without closing the drawer',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockRejectedValueOnce(new Error('Không tải được Ticket')).mockResolvedValue({id:7,key:'P-7',title:'Recovered',type:'BUG'}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);expect(await screen.findByRole('alert')).toHaveTextContent('Không tải được Ticket');
 refreshEvent.focus(window);expect(await screen.findByText('P-7 · Recovered')).toBeInTheDocument();
});

it('lets a user compare fresh content after a version conflict while retaining the draft for explicit resubmission',async()=>{
 const item={id:7,key:'P-7',title:'Original',type:'BUG',steps:'Steps',expectedResult:'Expected',actualResult:'Actual',version:2,canEdit:true};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValueOnce(item).mockResolvedValue({...item,title:'Changed by teammate',version:3}),comments:vi.fn().mockResolvedValue([]),update:vi.fn().mockRejectedValueOnce(new Error('Ticket đã thay đổi')).mockResolvedValue({...item,title:'My draft',version:4})};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);fireEvent.click(await screen.findByRole('button',{name:'Sửa nội dung Ticket'}));fireEvent.change(screen.getByLabelText('Tiêu đề Ticket'),{target:{value:'My draft'}});fireEvent.click(screen.getByRole('button',{name:'Lưu nội dung Ticket'}));await screen.findByRole('alert');
 refreshEvent.focus(window);await screen.findByText('P-7 · Changed by teammate');expect(screen.getByLabelText('Tiêu đề Ticket')).toHaveValue('My draft');
 fireEvent.click(screen.getByRole('button',{name:'Lưu nội dung Ticket'}));await waitFor(()=>expect(api.update).toHaveBeenLastCalledWith(1,7,expect.objectContaining({title:'My draft',expectedVersion:3}),expect.anything()));
});

it('retries history reads and shows the event reason, actor, time and plain text content',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Ticket',type:'BUG'}),comments:vi.fn().mockResolvedValue([]),history:vi.fn().mockRejectedValueOnce(new Error('Chưa tải lịch sử')).mockResolvedValue([{id:2,eventType:'STATUS',actorName:'Project PM',createdAt:'2026-10-18T18:00:00Z',reason:'<script>literal note</script>',before:{status:'open'},after:{status:'closed'}}])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Xem lịch sử Ticket'}));
 expect(await screen.findByRole('alert')).toHaveTextContent('Chưa tải lịch sử');
 fireEvent.click(screen.getByRole('button',{name:'Thử lại lịch sử'}));
 expect(await screen.findByText('Project PM')).toBeInTheDocument();expect(screen.getByText('<script>literal note</script>')).toBeInTheDocument();expect(screen.getByText(/19\/10\/2026/)).toBeInTheDocument();expect(screen.getByText(/Chưa xử lý → Hoàn thành/)).toBeInTheDocument();
});

it('requires monkey delete confirmation, preserves it on failure, and notifies only after a versioned success',async()=>{
 const item={id:7,key:'P-7',title:'Own monkey',type:'BUG',monkey:true,version:6,canDelete:true};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([]),remove:vi.fn().mockRejectedValueOnce(new Error('Không xóa được')).mockResolvedValue(undefined)};const deleted=vi.fn();
 render(<FeatureIssueDetail projectId={1} id={7} api={api} onDeleted={deleted}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Xóa Bug monkey'}));expect(api.remove).not.toHaveBeenCalled();
 expect(screen.getByText(/Lịch sử Ticket vẫn được giữ/)).toBeInTheDocument();
 fireEvent.click(screen.getByRole('button',{name:'Xác nhận xóa mềm'}));
 expect(await screen.findByRole('alert')).toHaveTextContent('Không xóa được');expect(deleted).not.toHaveBeenCalled();
 fireEvent.click(screen.getByRole('button',{name:'Xác nhận xóa mềm'}));
 await waitFor(()=>expect(deleted).toHaveBeenCalledOnce());expect(api.remove).toHaveBeenLastCalledWith(1,7,6,expect.anything());
});

it('never offers deletion for a case Ticket even if an old response incorrectly grants canDelete',async()=>{
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue({id:7,key:'P-7',title:'Case Ticket',type:'BUG',monkey:false,canDelete:true}),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);await screen.findByText('P-7 · Case Ticket');expect(screen.queryByRole('button',{name:'Xóa Bug monkey'})).not.toBeInTheDocument();
});

it('edits with a version and uses scoped User and PM recipients while content PUT preserves assignment',async()=>{

 const item={id:7,key:'P-7',title:'Old title',description:'Description',type:'BUG',steps:'Steps',expectedResult:'Expected',actualResult:'Actual',priority:'HIGH',assigneeMembershipId:11,version:3,canComment:true,canEdit:true,canAssign:true};
 const api={get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([]),responsibilities:vi.fn().mockResolvedValue({canManage:true,members:[{membershipId:11,userId:'u11',displayName:'Eligible User',projectRole:'USER',systemRole:'USER',duties:[],version:0},{membershipId:12,userId:'pm',displayName:'Project PM',projectRole:'PM',systemRole:'ADMIN',duties:[],version:0}]}),update:vi.fn().mockRejectedValueOnce(new Error('Chưa lưu bản sửa')).mockResolvedValue({...item,title:'Edited title',version:4}),action:vi.fn()};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);fireEvent.focus(await screen.findByLabelText('Ghi chú Ticket'));fireEvent.click(await screen.findByRole('button',{name:'Sửa nội dung Ticket'}));
 await waitFor(()=>expect(screen.getAllByRole('option',{name:'Eligible User'})).toHaveLength(1));
 expect(screen.getAllByRole('option',{name:'Project PM'})).toHaveLength(1);expect(screen.queryByRole('option',{name:'Disabled User'})).not.toBeInTheDocument();
 fireEvent.change(screen.getByLabelText('Tiêu đề Ticket'),{target:{value:'Edited title'}});expect(screen.queryByLabelText('Mức ưu tiên')).not.toBeInTheDocument();
 fireEvent.click(screen.getByRole('button',{name:'Lưu nội dung Ticket'}));expect(await screen.findByRole('alert')).toHaveTextContent('Chưa lưu bản sửa');expect(screen.getByLabelText('Tiêu đề Ticket')).toHaveValue('Edited title');
 expect(api.update).toHaveBeenCalledWith(1,7,expect.objectContaining({title:'Edited title',expectedVersion:3}),expect.anything());expect(api.update.mock.calls[0][2]).not.toHaveProperty('assigneeMembershipId');expect(api.update.mock.calls[0][2]).not.toHaveProperty('priority');
 fireEvent.click(screen.getByRole('button',{name:'Lưu nội dung Ticket'}));await waitFor(()=>expect(screen.queryByLabelText('Tiêu đề Ticket')).not.toBeInTheDocument());
});

it('does not fetch or expose assignment and priority without the server capability',async()=>{
 const item={id:7,key:'P-7',title:'Own monkey',type:'BUG',version:1,canEdit:true,canAssign:false};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValue(item),comments:vi.fn().mockResolvedValue([])};
 render(<FeatureIssueDetail projectId={1} id={7} api={api}/>);
 fireEvent.click(await screen.findByRole('button',{name:'Sửa nội dung Ticket'}));
 expect(screen.getByLabelText('Tiêu đề Ticket')).toHaveValue('Own monkey');
 expect(screen.queryByLabelText('Người phụ trách')).not.toBeInTheDocument();expect(screen.queryByLabelText('Mức ưu tiên')).not.toBeInTheDocument();expect(api.responsibilities).not.toHaveBeenCalled();
});

it('uses the requested allowed status, preserves a failed reason, and submits the current version',async()=>{

 const item={id:7,key:'P-7',title:'Ticket',type:'BUG',ticketState:'NEW',version:4,canComment:true,allowedTransitions:[{state:'IN_PROGRESS',columnId:'progress',label:'Đang xử lý'},{state:'CLOSED',closureReason:'PROCESSED',columnId:'processed',label:'Đã xử lý'}]};
 const api={...ticketDefaults(),get:vi.fn().mockResolvedValueOnce(item).mockResolvedValue({...item,title:'Changed by teammate',version:5}),comments:vi.fn().mockResolvedValue([]),action:vi.fn().mockRejectedValueOnce(new Error('Phiên bản đã thay đổi')).mockResolvedValue({...item,ticketState:'CLOSED',closureReason:'PROCESSED',version:6})};
 const changed=vi.fn();render(<FeatureIssueDetail projectId={1} id={7} api={api} initialStatus="processed" onChanged={changed}/>);
 expect(await screen.findByLabelText('Trạng thái mới')).toHaveValue('CLOSED');expect(screen.getByLabelText('Lý do đóng')).toHaveValue('PROCESSED');expect(screen.queryByRole('option',{name:'Fixed'})).not.toBeInTheDocument();
 fireEvent.change(screen.getByLabelText('Ghi chú Ticket'),{target:{value:'Đã kiểm tra lại bên ngoài'}});fireEvent.click(screen.getByRole('button',{name:'Đăng'}));expect(api.action).not.toHaveBeenCalled();fireEvent.click(screen.getByRole('button',{name:'Xác nhận cập nhật'}));
 expect(await screen.findByRole('alert')).toHaveTextContent('Phiên bản đã thay đổi');expect(screen.getByLabelText('Ghi chú Ticket')).toHaveValue('Đã kiểm tra lại bên ngoài');
 expect(api.action).toHaveBeenLastCalledWith(1,7,expect.objectContaining({state:'CLOSED',closureReason:'PROCESSED',body:'Đã kiểm tra lại bên ngoài',expectedVersion:4}),expect.anything());
 expect(screen.getByLabelText('Lý do đóng')).toHaveValue('PROCESSED');expect(api.get).toHaveBeenCalledOnce();expect(api.action).toHaveBeenCalledOnce();
 refreshEvent.focus(window);await screen.findByText('P-7 · Changed by teammate');expect(screen.getByLabelText('Ghi chú Ticket')).toHaveValue('Đã kiểm tra lại bên ngoài');expect(screen.getByLabelText('Lý do đóng')).toHaveValue('PROCESSED');expect(api.action).toHaveBeenCalledOnce();
 fireEvent.click(screen.getByRole('button',{name:'Đăng'}));fireEvent.click(screen.getByRole('button',{name:'Xác nhận cập nhật'}));await waitFor(()=>expect(changed).toHaveBeenCalledWith(expect.objectContaining({version:6})));expect(api.action).toHaveBeenLastCalledWith(1,7,expect.objectContaining({state:'CLOSED',closureReason:'PROCESSED',body:'Đã kiểm tra lại bên ngoài',expectedVersion:5}),expect.anything());
});
