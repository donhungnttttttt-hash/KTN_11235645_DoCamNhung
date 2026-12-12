import React,{useState} from 'react';
import {ticketInitials} from './ticketPresentation';

export function TicketAssigneeAvatar({name,url}){
 const [failed,setFailed]=useState(false);
 return <span className="ticket-person-avatar ticket-assignee-avatar" role="img" aria-label={`Ảnh đại diện ${name}`}>
  {url&&!failed?<img src={url} alt="" onError={()=>setFailed(true)}/>:ticketInitials(name)}
 </span>;
}
