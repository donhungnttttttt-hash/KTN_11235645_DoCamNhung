import {apiRequest} from './client';

const base=p=>`/projects/${p}`;
async function write(path,body,method='POST') {
  const csrf=await apiRequest('/auth/csrf');
  return apiRequest(path,{method,headers:{[csrf.headerName]:csrf.token},...(body?{body:JSON.stringify(body)}:{})});
}
export const featuresApi={
  selectCatalogues:(p,f,input)=>write(`${base(p)}/features/${f}/catalogue-selection`,input,'PUT'),
  testEnvironments:(p,f)=>apiRequest(`${base(p)}/features/${f}/test-environments`),
  createTestEnvironment:(p,f,input)=>write(`${base(p)}/features/${f}/test-environments`,input),
  deleteTestEnvironment:(p,f,id)=>write(`${base(p)}/features/${f}/test-environments/${id}`,null,'DELETE'),
  updateExecutionContext:(p,d,row,input)=>write(`${base(p)}/test-documents/${d}/rows/${row}/execution-context`,input,'PUT'),
  testVersions:(p,f)=>apiRequest(`${base(p)}/features/${f}/test-versions`),
  createTestVersion:(p,f,input)=>write(`${base(p)}/features/${f}/test-versions`,input),
  deleteTestVersion:(p,f,id)=>write(`${base(p)}/features/${f}/test-versions/${id}`,null,'DELETE'),
  list:(p,{page=0,keyword='',archived=false,createdFrom='',createdTo='',sort='created-desc'}={})=>apiRequest(`${base(p)}/features?${new URLSearchParams({page:String(page),size:'20',keyword,archived:String(archived),sort,...(createdFrom?{createdFrom}:{}),...(createdTo?{createdTo}:{})})}`),
  get:(p,f)=>apiRequest(`${base(p)}/features/${f}`),
  create:(p,input)=>write(`${base(p)}/features`,input),
  update:(p,f,input)=>write(`${base(p)}/features/${f}`,input,'PUT'),
  archive:(p,f,input)=>write(`${base(p)}/features/${f}/archive`,input),
  restore:(p,f,input)=>write(`${base(p)}/features/${f}/restore`,input),
  documents:(p,f,{page=0,size=20,keyword='',archived=false}={})=>apiRequest(`${base(p)}/features/${f}/documents?${new URLSearchParams({page:String(page),size:String(size),keyword,...(archived?{archived:'true'}:{})})}`),
  hideDocument:(p,f,d,input)=>write(`${base(p)}/features/${f}/documents/${d}/archive`,input),
  restoreDocument:(p,f,d,input)=>write(`${base(p)}/features/${f}/documents/${d}/restore`,input),
  preview:async(p,f,file)=>{const csrf=await apiRequest('/auth/csrf');const body=new FormData();body.append('file',file);return apiRequest(`${base(p)}/features/${f}/import-previews`,{method:'POST',body,headers:{[csrf.headerName]:csrf.token}});},
  commit:(p,f,id)=>write(`${base(p)}/features/${f}/import-previews/${id}/commit`),
  assignments:(p,d)=>apiRequest(`${base(p)}/test-documents/${d}/assignments`),
  assign:(p,d,input)=>write(`${base(p)}/test-documents/${d}/assignments`,input,'PUT'),
  claim:(p,d,input)=>write(`${base(p)}/test-documents/${d}/self-assignment`,input,'PUT'),
  owners:(p,d)=>apiRequest(`${base(p)}/test-documents/${d}/owners`),
  setOwners:(p,d,input)=>write(`${base(p)}/test-documents/${d}/owners`,input,'PUT'),
  history:(p,d,before=0)=>apiRequest(`${base(p)}/test-documents/${d}/assignment-history?before=${before}`),
};
