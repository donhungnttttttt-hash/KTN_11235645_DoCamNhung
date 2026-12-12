import React from 'react';
import {render,screen} from '@testing-library/react';
import {it,expect,vi} from 'vitest';
import {Sidebar} from './Sidebar';
const access=vi.hoisted(()=>({role:'USER',projectRole:'USER'}));
vi.mock('../features/auth/AuthProvider',()=>({useAuth:()=>({hasRole:role=>role===access.role})}));
vi.mock('../features/projects/ProjectProvider',()=>({useProject:()=>({currentProject:{id:1,projectRole:access.projectRole}})}));
it.each([['USER','USER',true],['USER',null,false],['PM','PM',true],['GUEST','GUEST',false]])('analysis navigation for %s/%s', (role,projectRole,visible)=>{
 access.role=role;access.projectRole=projectRole;
 render(<Sidebar activeRoute="/analysis" navigate={()=>{}} onToggle={()=>{}}/>);
 expect(!!screen.queryByText('Tổng hợp & Phân tích')).toBe(visible);
});
