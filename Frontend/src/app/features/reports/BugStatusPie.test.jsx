import React from 'react';
import {render,screen,fireEvent} from '@testing-library/react';
import {it,expect} from 'vitest';
import {BugStatusPie} from './BugStatusPie';

it('shows proportional slices with exact counts and percentages',()=>{
 render(<BugStatusPie items={[{label:'New',total:3,color:'#d98282'},{label:'Closed',total:1,color:'#44755b'}]}/>);
 expect(screen.getByRole('img').querySelectorAll('.test-analytics-donut-slice path')).toHaveLength(2);
 expect(screen.getByRole('img').querySelector('linearGradient stop')).toHaveAttribute('stop-color','#d98282');
 expect(screen.getByLabelText('Closed: 1 lỗi (25%)')).toBeInTheDocument();
 expect(screen.getByLabelText('Tổng: 4 lỗi')).toBeVisible();
 expect(screen.getByLabelText('New: 3 lỗi (75%)').getAttribute('d')).toContain('A70,70');
 fireEvent.focus(screen.getByRole('button',{name:'New: 3 lỗi, 75%'}));
 expect(screen.getByText('75% tổng lỗi')).toBeVisible();
 fireEvent.blur(screen.getByRole('button',{name:'New: 3 lỗi, 75%'}));
 expect(screen.getByLabelText('Tổng: 4 lỗi')).toBeVisible();
});
it('renders a full ring for one state and no chart for zero totals',()=>{
 const view=render(<BugStatusPie items={[{label:'New',total:4,color:'#d98282'}]}/>);
 expect(screen.getByLabelText('New: 4 lỗi (100%)').tagName).toBe('circle');
 expect(screen.getByLabelText('New: 4 lỗi (100%)')).toHaveAttribute('fill','none');
 expect(screen.getByLabelText('New: 4 lỗi (100%)')).toHaveAttribute('stroke-width','40');
 view.rerender(<BugStatusPie items={[{label:'New',total:0,color:'#d98282'}]}/>);
 expect(screen.queryByRole('img')).toBeNull();
 expect(screen.getByText('Chưa có lỗi trong phạm vi này.')).toBeVisible();
});
