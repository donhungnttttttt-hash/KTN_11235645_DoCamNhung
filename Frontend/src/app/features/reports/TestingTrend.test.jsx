import React from 'react';
import {render,screen,fireEvent} from '@testing-library/react';
import {it,expect} from 'vitest';
import {TestingTrend,trendPoints} from './TestingTrend';

it('inserts zero days between activity without allocating the all-time sentinel range',()=>{
 const points=trendPoints([{day:'2026-12-01',ok:3,bugs:1},{day:'2026-12-05',ok:1,bugs:0}],'1000-01-01','2026-12-12');
 expect(points[0].day).toBe('2026-12-01');
 expect(points.find(p=>p.day==='2026-12-02')).toEqual({day:'2026-12-02',ok:0,ng:0});
 expect(points.at(-1).day).toBe('2026-12-12');expect(points.length).toBeLessThan(10);
});
it('shows only OK and NG results and ignores Bug/Pending/NA values in scale and tooltip',()=>{
 render(<TestingTrend rows={[{day:'2026-12-01',ok:5,ng:8,bugs:200,pending:80,na:120}]} from="2026-12-01" to="2026-12-01"/>);
 const chart=screen.getByRole('img',{name:'Số case OK và NG theo ngày'});
 expect(chart.querySelectorAll('polyline')).toHaveLength(2);
 expect(chart.querySelector('polyline[stroke="#11867b"]')).toHaveAttribute('points','470,122.5');
 expect(chart.querySelector('polyline[stroke="#d34646"]')).toHaveAttribute('points','470,40');
 expect(chart.querySelector('polyline')).toHaveAttribute('stroke-width','1.5');
 fireEvent.focus(screen.getByLabelText('01/12/2026 · Case OK: 5'));
 expect(screen.getByText('01/12/2026 · Case OK: 5 · Case NG: 8')).toBeVisible();
 expect(chart.querySelector('.testing-trend-crosshair')).toHaveAttribute('stroke-width','1');
 expect(chart.querySelector('.testing-trend-hover')).toHaveTextContent('Case NG: 8');
 expect(screen.queryByText('Bug mới')).toBeNull();
 expect(screen.queryByText('Case Pending')).toBeNull();
 expect(screen.queryByText('Case NA')).toBeNull();
 fireEvent.pointerLeave(chart);
 expect(chart.querySelector('.testing-trend-crosshair')).toBeNull();
});
it('does not substitute Bug counts for missing NG results',()=>{
 const {container}=render(<TestingTrend rows={[{day:'2026-12-01',ok:5,bugs:2}]} from="2026-12-01" to="2026-12-02"/>);
 expect(container.querySelectorAll('polyline')).toHaveLength(2);
 for(const line of container.querySelectorAll('polyline'))expect(line.getAttribute('points')).not.toMatch(/NaN|undefined/);
 fireEvent.focus(screen.getByLabelText('01/12/2026 · Case NG: 0'));
 expect(container.querySelector('.testing-trend-hover')).toHaveTextContent('Case NG: 0');
 expect(screen.getByLabelText('02/12/2026 · Case NG: 0')).toBeInTheDocument();
});
it('shows an empty state instead of invented observations',()=>{
 render(<TestingTrend rows={[]} from="2026-12-01" to="2026-12-31"/>);
 expect(screen.getByText('Chưa có dữ liệu lỗi hoặc kết quả test trong kỳ này.')).toBeVisible();
});
