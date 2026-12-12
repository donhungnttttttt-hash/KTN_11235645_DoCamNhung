import React from 'react';
import {ticketClosureLabel} from './ticketWorkflow';
import {TicketAssigneeAvatar} from './TicketAssigneeAvatar';
import {ticketInitials} from './ticketPresentation';

function NoteRow({label,children,wide=false,ariaLabel}){
 return <div className={`ticket-note-row${wide?' is-wide':''}`} role={ariaLabel?'group':undefined} aria-label={ariaLabel}><dt>{label}</dt><dd>{children}</dd></div>;
}

export function TicketSupplementaryNotes({item,projectId,editing,editField}){
 const featureName=item.featureName?.trim()||`Đợt kiểm thử #${item.featureId}`;
 return <section className="ticket-supplementary-notes ticket-content-section" aria-label="Ghi chú bổ sung">
  <h4>Ghi chú bổ sung</h4>
  {item.featureId&&<section aria-label="Thông tin Đợt kiểm thử hiện tại">
   <dl className="ticket-notes-fields">
    <NoteRow label="Tên Đợt kiểm thử"><a aria-label={`Mở Đợt kiểm thử ${featureName}`} href={`#/board/testing/features/${item.featureId}?projectId=${projectId}`}>{featureName}</a></NoteRow>
    <NoteRow label="Môi trường / server">{item.featureEnvironment?.trim()||'Chưa ghi môi trường / server'}</NoteRow>
    <NoteRow label="Mô tả Đợt kiểm thử" wide>{item.featureDescription?.trim()||'Chưa có mô tả Đợt kiểm thử'}</NoteRow>
   </dl>
  </section>}
  <section aria-label="Nguồn lúc phát hiện">
   <dl className="ticket-notes-fields">
    <NoteRow label="Version lúc phát hiện"><span className="ticket-note-value">{item.testVersionName||'Chưa ghi version lúc phát hiện'}</span></NoteRow>
    <NoteRow label="Ngày thực hiện">{item.executedOn||'Chưa ghi'}</NoteRow>
    <NoteRow label="Đối tượng test">{item.testObject||'Chưa ghi'}</NoteRow>
    <NoteRow label="Case tham chiếu">{item.monkey?'Monkey độc lập':item.featureId&&item.documentId&&item.rowId?<a aria-label={`Mở case ${item.caseReference||item.caseNo||`#${item.rowId}`}`} href={`#/board/testing/features/${item.featureId}/documents/${item.documentId}?projectId=${projectId}&caseId=${item.rowId}`}>{item.caseReference||item.caseNo||`#${item.rowId}`}</a>:item.caseReference||'Chưa ghi'}</NoteRow>
    {!item.monkey&&item.featureId&&item.documentId&&<NoteRow label="File test case"><a aria-label={`Mở file ${item.fileName||`#${item.documentId}`}`} href={`#/board/testing/features/${item.featureId}/documents/${item.documentId}?projectId=${projectId}`}>{item.fileName||`#${item.documentId}`}</a></NoteRow>}
    <NoteRow label="Người phụ trách" ariaLabel="Phân công hiện tại"><span className="ticket-note-person">{item.assignee?.trim()&&<TicketAssigneeAvatar key={`${item.assigneeMembershipId}/${item.assigneeAvatarUrl}`} name={item.assignee} url={item.assigneeAvatarUrl}/>}<span>{item.assignee?.trim()||'Chưa phân công'}</span></span></NoteRow>
   </dl>
  </section>
  <dl className="ticket-notes-fields">
   {[['frequency','Tần suất tái hiện'],['environment','Môi trường phát hiện'],['device','Thiết bị phát hiện']].map(([key,label])=><NoteRow key={key} label={label}>{editing?editField(key,label):item[key]||'Chưa ghi'}</NoteRow>)}
   <NoteRow label="Người tạo" ariaLabel="Thông tin người tạo"><div className="ticket-note-person ticket-note-creator"><span className="ticket-person-avatar" aria-hidden="true">{ticketInitials(item.creator)}</span><span>{item.creator||'Chưa ghi người tạo'}</span></div></NoteRow>
  </dl>
  {item.legacyWorkflow&&<p role="status">Ticket lịch sử cần đối chiếu. Không suy diễn lý do đóng hay bằng chứng Đã sửa.</p>}
  {item.awaitingVerification&&<p className="ticket-awaiting">Đang chờ tester xác nhận · Chưa hoàn tất</p>}
  {item.finalized&&!item.legacyWorkflow&&<p>Đã hoàn tất · {ticketClosureLabel(item.closureReason)}</p>}
  {item.convertedFromQa&&<p className="wi-note">Chuyển từ QA. Bằng chứng Bug còn thiếu được giữ nguyên để bổ sung dần.</p>}
 </section>;
}
