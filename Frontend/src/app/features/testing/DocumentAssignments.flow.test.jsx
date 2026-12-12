import React from 'react';
import {fireEvent,render,screen,waitFor,within} from '@testing-library/react';
import {beforeEach,expect,test,vi} from 'vitest';
import {DocumentAssignments} from './DocumentAssignments';
import {featuresApi} from '../../services/api/features';
vi.mock('../../services/api/features',()=>({featuresApi:{claim:vi.fn(),assignments:vi.fn()}}));
const data={document:{version:0},selfUserId:'me',rows:[
 {rowId:101,assigneeUserId:'me',assigneeName:'Minh Anh'},
 {rowId:105,assigneeUserId:null},
 {rowId:109,assigneeUserId:'me',assigneeName:'Minh Anh'},
 {rowId:120,assigneeUserId:'other',assigneeName:'Thu Hà'},
 {rowId:135,assigneeUserId:null},
]};
beforeEach(()=>{vi.resetAllMocks();featuresApi.claim.mockImplementation(async(p,d,input)=>({version:input.expectedVersion+1,items:data.rows.map(r=>input.rowIds.includes(r.rowId)?{...r,assigneeUserId:'me',assigneeName:'Minh Anh'}:r.assigneeUserId==='me'?{...r,assigneeUserId:null,assigneeName:null}:r)}));});
test('shows current people and compact case positions above a blank input',()=>{
 render(<DocumentAssignments projectId={1} documentId={2} data={data} onClose={()=>{}} onSaved={()=>{}}/>);
 const summary=screen.getByRole('region',{name:'Phân công hiện tại'}),input=screen.getByLabelText('Phạm vi case');
 expect(summary).toHaveTextContent('Minh Anh');expect(summary).toHaveTextContent('Case 1, 3');expect(summary).toHaveTextContent('Thu Hà');expect(summary).toHaveTextContent('Case 4');
 expect(summary.compareDocumentPosition(input)&Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
 expect(input).toHaveValue('');expect(screen.getByRole('button',{name:'Lưu phân công'})).toBeDisabled();
});
test('adds successive ranges, announces success, clears the input and keeps existing assignments',async()=>{
 const close=vi.fn(),saved=vi.fn();render(<DocumentAssignments projectId={1} documentId={2} data={data} onClose={close} onSaved={saved}/>);
 const input=screen.getByLabelText('Phạm vi case');
 fireEvent.change(input,{target:{value:'2'}});fireEvent.click(screen.getByRole('button',{name:'Lưu phân công'}));
 await waitFor(()=>expect(screen.getByRole('status')).toHaveTextContent('Phân công thành công'));
 expect(featuresApi.claim).toHaveBeenLastCalledWith(1,2,expect.objectContaining({expectedVersion:0,rowIds:[101,105,109]}));
 expect(input).toHaveValue('');expect(close).not.toHaveBeenCalled();expect(screen.getByRole('region',{name:'Phân công hiện tại'})).toHaveTextContent('Case 1-3');
 fireEvent.change(input,{target:{value:'5'}});fireEvent.click(screen.getByRole('button',{name:'Lưu phân công'}));
 await waitFor(()=>expect(featuresApi.claim).toHaveBeenCalledTimes(2));
 expect(featuresApi.claim).toHaveBeenLastCalledWith(1,2,expect.objectContaining({expectedVersion:1,rowIds:[101,105,109,135]}));
 expect(featuresApi.claim.mock.calls[0][2].requestKey).not.toBe(featuresApi.claim.mock.calls[1][2].requestKey);
});
test('requires an explicit confirmed action to release existing cases',async()=>{
 render(<DocumentAssignments projectId={1} documentId={2} data={data} onClose={()=>{}} onSaved={()=>{}}/>);
 expect(screen.getByRole('button',{name:'Lưu phân công'})).toBeDisabled();
 fireEvent.click(screen.getByRole('button',{name:'Nhả các case của tôi'}));expect(featuresApi.claim).not.toHaveBeenCalled();
 fireEvent.click(within(screen.getByRole('dialog',{name:'Nhả các case đã nhận?'})).getByRole('button',{name:'Nhả case'}));
 await waitFor(()=>expect(featuresApi.claim).toHaveBeenCalledWith(1,2,expect.objectContaining({rowIds:[]})));
});
