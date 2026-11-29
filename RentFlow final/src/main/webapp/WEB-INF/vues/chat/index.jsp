<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/vues/fragments/header.jsp"/><jsp:include page="/WEB-INF/vues/fragments/messages.jsp"/>
<link rel="stylesheet" href="<c:url value='/css/chat.css'/>"/>
<main class="container rf-chat-page">
  <div class="page-title"><div><p class="rf-chat-kicker">RENTFLOW CONNECT</p><h1>Messagerie</h1><p>Échangez directement avec l'agence ou vos clients.</p></div><span class="rf-chat-status"><i></i> Messagerie privée</span></div>
  <c:if test="${not empty chatErreur}"><div class="rf-chat-alert"><b>Configuration requise</b><p><c:out value="${chatErreur}"/></p><small>PowerShell : .\database\apply_migration.ps1</small></div></c:if>
  <div class="rf-chat-layout">
    <aside class="rf-chat-contacts"><h2>Contacts <span><c:out value="${contacts.size()}"/></span></h2>
      <c:forEach var="contact" items="${contacts}"><a class="rf-chat-contact ${contact.id == selectedContact ? 'active' : ''}" href="?with=${contact.id}"><span class="rf-chat-avatar">✉</span><span><b><c:out value="${contact.email}"/></b><small>Conversation privée</small></span><i>›</i></a></c:forEach>
      <c:if test="${empty contacts}"><p class="rf-chat-no-contact">Aucun contact actif disponible.</p></c:if>
    </aside>
    <section class="rf-chat-window"><div class="rf-chat-head"><span class="rf-chat-avatar">✉</span><div><b>Conversation RentFlow</b><small>Messages privés · Actualisation automatique</small></div><span class="rf-chat-secure">● Sécurisé</span></div>
      <div class="rf-chat-messages" id="chatMessages"><c:forEach var="msg" items="${messages}"><div class="rf-chat-bubble ${msg.senderId == currentUserId ? 'mine' : 'theirs'}" data-message-id="${msg.id}"><p><c:out value="${msg.message}"/></p><small><c:out value="${msg.date}"/></small></div></c:forEach><c:if test="${empty messages}"><div class="rf-chat-empty">Sélectionnez un contact et envoyez votre premier message.</div></c:if></div>
      <c:if test="${not empty selectedContact and empty chatErreur}"><form method="post" action="${pageContext.request.contextPath}/app/${isAdminChat ? 'admin/chat' : 'client/chat'}?with=${selectedContact}" class="rf-chat-compose"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"/><input type="hidden" name="receiverId" value="${selectedContact}"/><textarea name="message" maxlength="2000" rows="2" placeholder="Écrire un message…" required></textarea><button type="submit">Envoyer <span>➤</span></button></form></c:if>
    </section>
  </div>
</main>
<script>
(function(){var box=document.getElementById('chatMessages');if(!box)return;box.scrollTop=box.scrollHeight;var currentUser=Number('${currentUserId}');var selected=Number('${selectedContact != null ? selectedContact : 0}');var last=0;box.querySelectorAll('.rf-chat-bubble').forEach(function(el){var id=Number(el.getAttribute('data-message-id')||0);if(id>last)last=id;});
function refresh(){fetch('?with='+encodeURIComponent(selected)+'&partial=1',{credentials:'same-origin',headers:{'Accept':'application/json'}}).then(function(r){if(!r.ok)throw new Error('refresh');return r.json();}).then(function(rows){var newest=last;rows.forEach(function(m){newest=Math.max(newest,Number(m.id));if(Number(m.id)<=last)return;var bubble=document.createElement('div');bubble.className='rf-chat-bubble '+(Number(m.senderId)===currentUser?'mine':'theirs');bubble.setAttribute('data-message-id',m.id);var p=document.createElement('p');p.textContent=m.message;var small=document.createElement('small');small.textContent=m.date;bubble.appendChild(p);bubble.appendChild(small);box.appendChild(bubble);});if(newest>last){last=newest;box.scrollTop=box.scrollHeight;}}).catch(function(){});}
if(selected>0)window.setInterval(refresh,5000);
})();
</script>
<jsp:include page="/WEB-INF/vues/fragments/footer.jsp"/>
