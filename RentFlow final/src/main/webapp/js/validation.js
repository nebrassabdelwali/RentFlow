/* Amélioration progressive : mêmes règles que le serveur, messages en français.
   Le formulaire fonctionne sans JS ; le serveur reste l'autorité.
   Activation : <form novalidate data-validate>. */
(function () {
  'use strict';

  var EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$/;

  function telephoneValide(v) {
    var t = v.trim();
    var chiffres = 0;
    for (var i = 0; i < t.length; i++) {
      var c = t.charAt(i);
      if (c >= '0' && c <= '9') { chiffres++; }
      else if (c === '+' && i === 0) { continue; }
      else if (c !== ' ' && c !== '.' && c !== '-') { return false; }
    }
    return chiffres >= 8 && chiffres <= 15;
  }

  function motDePasseConforme(v) {
    return v.length >= 8 && v.length <= 128 && /[a-z]/.test(v) && /[A-Z]/.test(v) && /[0-9]/.test(v);
  }

  /** Renvoie un message d'erreur, ou '' si le champ est valide. */
  function verifier(champ, form) {
    var valeur = champ.value;
    var vide = valeur.trim() === '';

    if (champ.required && vide) { return 'Ce champ est obligatoire.'; }
    if (vide) { return ''; } // champ facultatif vide : rien à contrôler

    if (champ.type === 'email' && !EMAIL.test(valeur.trim())) {
      return 'Adresse email invalide.';
    }
    if (champ.maxLength > 0 && valeur.length > champ.maxLength) {
      return 'Maximum ' + champ.maxLength + ' caractères.';
    }

    switch (champ.getAttribute('data-rule')) {
      case 'telephone':
        if (!telephoneValide(valeur)) { return 'Téléphone invalide (8 à 15 chiffres).'; }
        break;
      case 'motdepasse':
        if (!motDePasseConforme(valeur)) {
          return 'Au moins 8 caractères, avec une minuscule, une majuscule et un chiffre.';
        }
        break;
      case 'prix':
        var n = parseFloat(valeur.replace(',', '.'));
        if (isNaN(n) || n <= 0 || n > 99999.99) { return 'Le prix doit être supérieur à 0 et inférieur à 100 000.'; }
        break;
      case 'date-fin':
        var debut = form.querySelector(champ.getAttribute('data-debut'));
        if (debut && debut.value && valeur <= debut.value) {
          return 'La date de fin doit être postérieure à la date de début.';
        }
        break;
      default:
        break;
    }
    return '';
  }

  function messageDe(champ) {
    var id = champ.id + '-erreur';
    var el = document.getElementById(id);
    if (!el) {
      el = document.createElement('p');
      el.id = id;
      el.className = 'field-error';
      champ.insertAdjacentElement('afterend', el);
    }
    return el;
  }

  function afficher(champ, message) {
    if (!champ.id) { return; } // l'association aria-describedby exige un id
    var el = messageDe(champ);
    if (message) {
      el.textContent = message;
      el.hidden = false;
      champ.classList.add('is-invalid');
      champ.setAttribute('aria-invalid', 'true');
      champ.setAttribute('aria-describedby', el.id);
    } else {
      el.textContent = '';
      el.hidden = true;
      champ.classList.remove('is-invalid');
      champ.removeAttribute('aria-invalid');
      champ.removeAttribute('aria-describedby');
    }
  }

  function champsDe(form) {
    return Array.prototype.filter.call(form.elements, function (c) {
      return c.name && !c.disabled && c.type !== 'hidden' && c.type !== 'submit' && c.type !== 'button';
    });
  }

  function initialiser(form) {
    champsDe(form).forEach(function (champ) {
      champ.addEventListener('blur', function () { afficher(champ, verifier(champ, form)); });
      champ.addEventListener('input', function () {
        if (champ.classList.contains('is-invalid')) { afficher(champ, verifier(champ, form)); }
      });
    });

    form.addEventListener('submit', function (e) {
      var premier = null;
      champsDe(form).forEach(function (champ) {
        var message = verifier(champ, form);
        afficher(champ, message);
        if (message && !premier) { premier = champ; }
      });
      if (premier) {
        e.preventDefault();
        premier.focus();
      }
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('form[data-validate]').forEach(initialiser);
  });
})();