/* Sidebar, alertes, repli des images, estimation du prix, aperçu de photo.
   Compatible CSP : aucun style en ligne, uniquement des classes et l'attribut hidden. */
(function () {
  'use strict';

  // ---- Repli des images : « error » ne remonte pas, d'où la phase de capture (D10) ----
  document.addEventListener('error', function (e) {
    var img = e.target;
    if (img && img.tagName === 'IMG' && img.dataset.fallback && img.dataset.fallbackApplique !== '1') {
      img.dataset.fallbackApplique = '1'; // évite une boucle si le repli échoue aussi
      img.src = img.dataset.fallback;
    }
  }, true);

  // Images déjà en erreur avant l'installation de l'écouteur
  document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('img[data-fallback]').forEach(function (img) {
      if (img.complete && img.naturalWidth === 0 && img.dataset.fallbackApplique !== '1') {
        img.dataset.fallbackApplique = '1';
        img.src = img.dataset.fallback;
      }
    });
  });


  // ---- Thème clair / sombre, mémorisé localement ----
  function initialiserTheme() {
    var sombre = false;
    try { sombre = localStorage.getItem('rentflow-theme') === 'dark'; } catch (e) { /* stockage désactivé */ }
    document.body.classList.toggle('rf-dark', sombre);
    document.querySelectorAll('[data-theme-toggle]').forEach(function (button) {
      button.textContent = sombre ? '☀ Mode clair' : '☾ Mode sombre';
      button.addEventListener('click', function () {
        sombre = !document.body.classList.contains('rf-dark');
        document.body.classList.toggle('rf-dark', sombre);
        button.textContent = sombre ? '☀ Mode clair' : '☾ Mode sombre';
        document.querySelectorAll('[data-theme-toggle]').forEach(function (other) { other.textContent = button.textContent; });
        try { localStorage.setItem('rentflow-theme', sombre ? 'dark' : 'light'); } catch (e) { /* stockage désactivé */ }
      });
    });
  }
  document.addEventListener('DOMContentLoaded', initialiserTheme);

  // ---- Sidebar et alertes (délégation d'événements) ----
  function fermerSidebar() {
    document.body.classList.remove('sidebar-open');
    var bouton = document.querySelector('[data-sidebar-toggle]');
    if (bouton) { bouton.setAttribute('aria-expanded', 'false'); }
  }

  document.addEventListener('click', function (e) {
    var cible = e.target;
    if (!(cible instanceof Element)) { return; }

    var toggle = cible.closest('[data-sidebar-toggle]');
    if (toggle) {
      var ouvert = document.body.classList.toggle('sidebar-open');
      toggle.setAttribute('aria-expanded', ouvert ? 'true' : 'false');
      return;
    }

    var fermer = cible.closest('[data-alert-close]');
    if (fermer) {
      var alerte = fermer.closest('.alert');
      if (alerte) { alerte.remove(); }
      return;
    }

    // Clic en dehors de la sidebar ouverte (sur la zone assombrie) : on la ferme
    if (document.body.classList.contains('sidebar-open') && !cible.closest('#sidebar')) {
      fermerSidebar();
    }
  });

  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') { fermerSidebar(); }
  });

  // ---- Estimation du prix d'une location (indicative : le serveur recalcule toujours) ----
  function initialiserEstimation(form) {
    var selectVehicule = form.querySelector('[data-role="vehicule"]');
    var debut = form.querySelector('[data-role="debut"]');
    var fin = form.querySelector('[data-role="fin"]');
    var sortie = form.querySelector('[data-estimation-sortie]');
    if (!selectVehicule || !debut || !fin || !sortie) { return; }

    function jours(d1, d2) {
      var a = Date.parse(d1 + 'T00:00:00Z');
      var b = Date.parse(d2 + 'T00:00:00Z');
      if (isNaN(a) || isNaN(b)) { return null; }
      return Math.round((b - a) / 86400000);
    }

    function calculer() {
      var option = selectVehicule.options[selectVehicule.selectedIndex];
      var prix = option ? parseFloat(option.getAttribute('data-prix')) : NaN;
      var n = jours(debut.value, fin.value);
      if (isNaN(prix) || n === null || n <= 0) {
        sortie.textContent = 'Choisissez un véhicule et des dates valides pour obtenir une estimation.';
        return;
      }
      var total = (prix * n).toFixed(2).replace('.', ',');
      sortie.textContent = 'Estimation : ' + n + ' jour(s) × ' + prix.toFixed(2).replace('.', ',')
        + ' MAD = ' + total + ' MAD (le prix définitif est calculé côté serveur).';
    }

    [selectVehicule, debut, fin].forEach(function (champ) {
      champ.addEventListener('change', calculer);
      champ.addEventListener('input', calculer);
    });
    calculer();
  }

  // ---- Aperçu de la photo d'un véhicule (chemin relatif saisi) ----
  function initialiserApercu(champ) {
    var apercu = document.querySelector('[data-photo-preview]');
    if (!apercu) { return; }
    var base = apercu.getAttribute('data-base') || '';
    var defaut = apercu.getAttribute('data-fallback') || '';

    function maj() {
      var valeur = champ.value.trim();
      // Garde-fou minimal côté navigateur ; la vraie validation (D4) reste celle du serveur.
      var locale = valeur !== '' && valeur.indexOf('..') === -1 && valeur.charAt(0) !== '/'
        && valeur.indexOf(':') === -1 && /\.(jpe?g|png|webp|svg)$/i.test(valeur);
      var commons = /^https:\/\/upload\.wikimedia\.org\/wikipedia\/commons\/[A-Za-z0-9_\/-]+\.(jpe?g|png|webp)$/i.test(valeur)
        && valeur.indexOf('..') === -1;
      apercu.dataset.fallbackApplique = '0';
      apercu.src = commons ? valeur : (locale ? base + valeur : defaut);
    }
    champ.addEventListener('input', maj);
  }

  document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('form[data-estimation]').forEach(initialiserEstimation);
    document.querySelectorAll('input[data-photo-input]').forEach(initialiserApercu);
  });
})();