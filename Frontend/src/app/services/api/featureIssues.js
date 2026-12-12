import {apiRequest,createApiClient} from './client';
const fileRequest=createApiClient({timeoutMs:60000});
const base=p=>`/projects/${p}/issues`;
const query=values=>new URLSearchParams(Object.entries(values).filter(([,v])=>v!==''&&v!=null));
async function write(path,body,method='POST',options={}) {
 const csrf=await apiRequest('/auth/csrf',options);
 return apiRequest(path,{...options,method,headers:{[csrf.headerName]:csrf.token},...(body==null?{}:{body:JSON.stringify(body)})});
}
export const featureIssuesApi={
 caseLinks:(p,filters={},options={})=>apiRequest(`${base(p)}/case-links?${query(filters)}`,options),
 linkCases:(p,body,options={})=>write(`${base(p)}/case-links`,body,'POST',options),
 list:(p,filters={},options={})=>apiRequest(`${base(p)}?${query(filters)}`,options),
 board:(p,filters={},options={})=>apiRequest(`${base(p)}/board?${query(filters)}`,options),
 options:(p,type,{assigneeMembershipId,...options}={})=>apiRequest(`${base(p)}/options?${query({type,assigneeMembershipId})}`,options),
 action:(p,id,body,options={})=>write(`${base(p)}/${id}/actions`,body,'POST',options),
 actionWithFiles:async(p,id,body,files,options={})=>{
  const csrf=await apiRequest('/auth/csrf',options),form=new FormData();
  form.append('action',new Blob([JSON.stringify(body)],{type:'application/json'}));files.forEach(file=>form.append('files',file));
  return fileRequest(`${base(p)}/${id}/actions-with-files`,{...options,method:'POST',headers:{[csrf.headerName]:csrf.token},body:form});
 },
 attachment:(p,id,fileId,options={})=>fileRequest(`${base(p)}/${id}/attachments/${fileId}`,{...options,responseType:'blob'}),
 responsibilities:(p,options={})=>apiRequest(`/projects/${p}/ticket-responsibilities`,options),
 updateResponsibilities:(p,membershipId,body,options={})=>write(`/projects/${p}/ticket-responsibilities/${membershipId}`,body,'PUT',options),
 notifications:(filters={},options={})=>apiRequest(`/me/ticket-notifications?${query(filters)}`,options),
 readNotification:(id,options={})=>write(`/me/ticket-notifications/${id}/read`,null,'PUT',options),
 context:(p,featureId,documentId,rowId,options={})=>apiRequest(`${base(p)}/context?${query({featureId,documentId,rowId})}`,options),
 get:(p,id,options={})=>apiRequest(`${base(p)}/${id}`,options),
 create:(p,body,options={})=>write(base(p),body,'POST',options),
 update:(p,id,body,options={})=>write(`${base(p)}/${id}`,body,'PUT',options),
 transition:(p,id,body,options={})=>write(`${base(p)}/${id}/status`,body,'PUT',options),
 remove:(p,id,expectedVersion,options={})=>write(`${base(p)}/${id}?expectedVersion=${expectedVersion}`,null,'DELETE',options),
 restore:(p,id,body,options={})=>write(`${base(p)}/${id}/restore`,body,'POST',options),
 history:(p,id,options={})=>apiRequest(`${base(p)}/${id}/history`,options),
 comments:(p,id,options={})=>apiRequest(`${base(p)}/${id}/comments`,options),
 comment:(p,id,body,options={})=>write(`${base(p)}/${id}/comments`,body,'POST',options),
};
