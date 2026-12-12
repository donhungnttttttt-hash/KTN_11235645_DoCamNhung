import React from 'react';
import {fireEvent,render,screen,waitFor} from '@testing-library/react';
import {beforeEach,expect,test,vi} from 'vitest';
import {DocumentDownloads} from './DocumentDownloads';
import {testCasesApi} from '../../services/api/testCases';
import {downloadWorkbook} from '../test-cases/documentDownload';
vi.mock('../../services/api/testCases',()=>({testCasesApi:{exportDocument:vi.fn()}}));
vi.mock('../test-cases/documentDownload',async importOriginal=>({...await importOriginal(),downloadWorkbook:vi.fn()}));
beforeEach(()=>vi.resetAllMocks());
test('downloads the saved workbook and original workbook with the correct document scope',async()=>{
 const blob=new Blob(['workbook']);testCasesApi.exportDocument.mockResolvedValue(blob);
 render(<DocumentDownloads projectId={9} document={{id:33,fileName:'Cases.xlsx',hasSourceFile:true}}/>);
 fireEvent.click(screen.getByRole('button',{name:'Xuất Excel · Cases.xlsx'}));
 await waitFor(()=>expect(downloadWorkbook).toHaveBeenCalledTimes(1));expect(testCasesApi.exportDocument).toHaveBeenLastCalledWith(9,33,false);
 fireEvent.click(screen.getByRole('button',{name:'Tải file gốc · Cases.xlsx'}));
 await waitFor(()=>expect(downloadWorkbook).toHaveBeenCalledTimes(2));expect(testCasesApi.exportDocument).toHaveBeenLastCalledWith(9,33,true);
 expect(downloadWorkbook).toHaveBeenLastCalledWith(blob,'Cases.xlsx');
});
test('reports failed downloads without saving a file and lets the user retry',async()=>{
 testCasesApi.exportDocument.mockRejectedValueOnce(new Error('Không tải được file')).mockResolvedValueOnce(new Blob(['file']));
 render(<DocumentDownloads projectId={9} document={{id:33,fileName:'Cases.xlsx'}}/>);
 fireEvent.click(screen.getByRole('button',{name:'Xuất Excel · Cases.xlsx'}));expect(await screen.findByRole('alert')).toHaveTextContent('Không tải được file');expect(downloadWorkbook).not.toHaveBeenCalled();
 fireEvent.click(screen.getByRole('button',{name:'Xuất Excel · Cases.xlsx'}));await waitFor(()=>expect(downloadWorkbook).toHaveBeenCalledOnce());expect(screen.queryByRole('alert')).not.toBeInTheDocument();
});
