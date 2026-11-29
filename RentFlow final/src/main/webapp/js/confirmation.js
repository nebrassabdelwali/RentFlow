/* Confirmation avant action destructrice : <form data-confirm="Message ?">.
   Boîte <dialog> accessible (focus piégé par showModal, Échap pour annuler),
   repli sur window.confirm() si <dialog> n'est pas disponible. */
(function () {
  'use strict';

  var supporteDialog = typeof HTMLDialogElement === 'function';

  function creerDialogue(message, auConfirme) {
    var dialogue = document.createElement('dialog');
    dialogue.className = 'confirm-dialog';
    dialogue.setAttribute('aria-labelledby', 'confirm-titre');

    var titre = document.createElement('h2');
    titre.id = 'confirm-titre';
    titre.textContent = 'Confirmation';

    var texte = document.createElement('p');
    texte.textContent = message; // textContent : pas d'injection HTML

    var actions = document.createElement('div');
    actions.className = 'form-actions';

    var annuler = document.createElement('button');
    annuler.type = 'button';
    annuler.className = 'btn btn--secondaire';
    annuler.textContent = 'Annuler';

    var confirmer = document.createElement('button');
    confirmer.type = 'button';
    confirmer.className = 'btn btn--danger';
    confirmer.textContent = 'Confirmer';

    actions.appendChild(annuler);
    actions.appendChild(confirmer);
    dialogue.appendChild(titre);
    dialogue.appendChild(texte);
    dialogue.appendChild(actions);
    document.body.appendChild(dialogue);

    function fermer() {
      if (dialogue.open) { dialogue.close(); }
      dialogue.remove();
    }
    annuler.addEventListener('click', fermer);
    dialogue.addEventListener('cancel', function () { dialogue.remove(); }); // touche Échap
    confirmer.addEventListener('click', function () {
      fermer();
      auConfirme();
    });

    dialogue.showModal();
    annuler.focus(); // le choix par défaut est le plus sûr : annuler
  }

  document.addEventListener('submit', function (e) {
    var form = e.target;
    if (!(form instanceof HTMLFormElement) || !form.hasAttribute('data-confirm')) { return; }

    var message = form.getAttribute('data-confirm') || 'Confirmer cette action ?';
    e.preventDefault();

    if (supporteDialog) {
      // form.submit() ne redéclenche pas l'événement « submit » : pas de boucle.
      creerDialogue(message, function () { form.submit(); });
    } else if (window.confirm(message)) {
      form.submit();
    }
  }, true);
})();