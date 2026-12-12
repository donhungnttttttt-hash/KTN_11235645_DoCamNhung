import React from 'react';
import {fireEvent,render,screen,waitFor} from '@testing-library/react';
import {it,expect,vi} from 'vitest';
import {CaseTicketPicker} from './CaseTicketPicker';

it('blocks open QA on OK cases while allowing finalized QA and Bugs',async()=>{
 const api={caseLinks:vi.fn().mockResolvedValue({linkedIds:[],caseResultStatus:'OK'}),list:vi.fn().mockResolvedValue({items:[{id:1,key:'QA-1',type:'QA',finalized:false},{id:2,key:'QA-2',type:'QA',finalized:true},{id:3,key:'BUG-3',type:'BUG',finalized:false}],totalPages:1})};
 render(<CaseTicketPicker projectId={1} featureId={2} documentId={3} rowId={4} api={api} authorized/>);
 expect(await screen.findByRole('checkbox',{name:/QA-1/})).toBeDisabled();
 expect(screen.getByRole('checkbox',{name:/QA-2/})).toBeEnabled();
 expect(screen.getByRole('checkbox',{name:/BUG-3/})).toBeEnabled();
});

it('keeps multiple choices across search/pages, skips existing links, and preserves choices on a failed save',async()=>{
 const api={caseLinks:vi.fn().mockResolvedValue({linkedIds:[1]}),list:vi.fn().mockImplementation((_p,{page,keyword})=>Promise.resolve({items:page||keyword?[{id:3,key:'P-3',title:'Third',statusLabel:'Chờ kiểm tra lại'}]:[{id:1,key:'P-1',title:'First'},{id:2,key:'P-2',title:'Second'}],totalPages:2})),linkCases:vi.fn().mockRejectedValueOnce(new Error('Mất kết nối')).mockResolvedValue({})};
 const saved=vi.fn();const props={projectId:1,featureId:2,documentId:3,rowId:4,api,authorized:true,onSaved:saved};
 const view=render(<CaseTicketPicker {...props}/>);
 expect(await screen.findByRole('checkbox',{name:/P-1/})).toBeChecked();expect(screen.getByRole('checkbox',{name:/P-1/})).toBeDisabled();
 fireEvent.click(screen.getByRole('checkbox',{name:/P-2/}));fireEvent.click(screen.getByRole('button',{name:'Tiếp'}));
 fireEvent.click(await screen.findByRole('checkbox',{name:/P-3/}));
 fireEvent.change(screen.getByLabelText('Tìm Ticket theo mã hoặc nội dung'),{target:{value:'Third'}});
 expect(await screen.findByRole('checkbox',{name:/P-3/})).toBeChecked();
 await waitFor(()=>expect(screen.getByRole('button',{name:'Liên kết Ticket'})).toBeEnabled());
 fireEvent.click(screen.getByRole('button',{name:'Liên kết Ticket'}));expect(await screen.findByRole('alert')).toHaveTextContent('Mất kết nối');
 expect(api.linkCases).toHaveBeenCalledWith(1,{featureId:2,documentId:3,rowId:4,ticketIds:[2,3]});expect(saved).not.toHaveBeenCalled();
 view.rerender(<CaseTicketPicker {...props} authorized={false}/>);expect(screen.getByRole('button',{name:'Liên kết Ticket'})).toBeDisabled();
 view.rerender(<CaseTicketPicker {...props}/>);fireEvent.click(screen.getByRole('button',{name:'Liên kết Ticket'}));await waitFor(()=>expect(saved).toHaveBeenCalledOnce());
});
