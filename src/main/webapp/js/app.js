/*
 * Petits comportements côté navigateur. Aucun n'est indispensable : toute règle est aussi
 * vérifiée côté serveur (validation des formulaires, rôles, conflits).
 */
(function () {
    'use strict';

    var MARINE = '#0b2a5b';
    var ANIS = '#a6c43a';
    var PALETTE = ['#0b2a5b', '#a6c43a', '#2C6FB7', '#1B7F51', '#E0A526', '#6C4AB6', '#5c6672'];

    function formatMad(valeur) {
        return new Intl.NumberFormat('fr-FR', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(valeur) + ' MAD';
    }

    // Confirmation avant les actions destructrices : <form data-confirmer="Supprimer… ?">
    document.querySelectorAll('form[data-confirmer]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            if (!window.confirm(form.getAttribute('data-confirmer'))) {
                e.preventDefault();
            }
        });
    });

    // Bouton qui indique un traitement long (réentraînement du modèle)
    document.querySelectorAll('[data-attente]').forEach(function (bouton) {
        bouton.form.addEventListener('submit', function (e) {
            if (!e.defaultPrevented) {
                bouton.disabled = true;
                bouton.textContent = bouton.getAttribute('data-attente');
            }
        });
    });

    // Soumission automatique d'un select (choix de l'année du tableau de bord)
    document.querySelectorAll('[data-soumettre-auto]').forEach(function (select) {
        select.addEventListener('change', function () { select.form.submit(); });
    });

    // Impression de la facture
    document.querySelectorAll('[data-imprimer]').forEach(function (b) {
        b.addEventListener('click', function () { window.print(); });
    });

    // Filtre texte d'un tableau : <input data-filtre="#idTable">
    document.querySelectorAll('[data-filtre]').forEach(function (champ) {
        var table = document.querySelector(champ.getAttribute('data-filtre'));
        if (!table) { return; }
        champ.addEventListener('input', function () {
            var q = champ.value.trim().toLowerCase();
            table.querySelectorAll('tbody tr').forEach(function (tr) {
                tr.style.display = tr.textContent.toLowerCase().indexOf(q) >= 0 ? '' : 'none';
            });
        });
    });

    // Formulaire de compte (admin) : n'afficher que les champs du rôle choisi
    var choixRole = document.querySelector('[data-bascule-role]');
    var roleCourant = choixRole ? choixRole.value : (document.querySelector('input[name="role"]') || {}).value;
    function basculerRole(role) {
        document.querySelectorAll('.champ-role').forEach(function (bloc) {
            bloc.style.display = bloc.getAttribute('data-role') === role ? '' : 'none';
        });
    }
    if (roleCourant) {
        basculerRole(roleCourant);
    }
    if (choixRole) {
        choixRole.addEventListener('change', function () { basculerRole(choixRole.value); });
    }

    // Estimation du prix pendant la réservation (indicative ; la facture est calculée côté serveur)
    var formRes = document.getElementById('formReservation');
    if (formRes) {
        var tarif = parseFloat(formRes.getAttribute('data-tarif'));
        var debut = document.getElementById('dateDebut');
        var fin = document.getElementById('dateFin');
        var estimer = function () {
            var d = new Date(debut.value), f = new Date(fin.value);
            if (isNaN(d) || isNaN(f) || f < d) {
                document.getElementById('estJours').textContent = '–';
                document.getElementById('estTotal').textContent = '–';
                return;
            }
            var jours = Math.max(1, Math.round((f - d) / 86400000));
            var options = 0;
            formRes.querySelectorAll('.option:checked').forEach(function (c) {
                options += parseFloat(c.getAttribute('data-prix'));
            });
            document.getElementById('estJours').textContent = jours;
            document.getElementById('estTotal').textContent = formatMad(jours * (tarif + options));
        };
        formRes.addEventListener('input', estimer);
        formRes.addEventListener('change', estimer);
        estimer();
    }

    // Graphiques du tableau de bord (Chart.js), données lues dans les attributs data-*
    if (window.Chart) {
        Chart.defaults.font.family = "'Montserrat', sans-serif";
        // Valeur affichée au-dessus de chaque barre (ex. « 345 k »)
        var valeursAuDessus = {
            id: 'valeursAuDessus',
            afterDatasetsDraw: function (chart) {
                var ctx = chart.ctx;
                ctx.save();
                ctx.font = "600 11px 'Montserrat', sans-serif";
                ctx.fillStyle = MARINE;
                ctx.textAlign = 'center';
                ctx.textBaseline = 'bottom';
                chart.getDatasetMeta(0).data.forEach(function (barre, i) {
                    var v = chart.data.datasets[0].data[i];
                    if (v > 0) {
                        var texte = v >= 1000 ? new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 0 }).format(v / 1000) + ' k' : String(v);
                        ctx.fillText(texte, barre.x, barre.y - 4);
                    }
                });
                ctx.restore();
            }
        };
        var mois = document.getElementById('graphiqueMois');
        if (mois) {
            new Chart(mois, {
                plugins: [valeursAuDessus],
                type: 'bar',
                data: {
                    labels: JSON.parse(mois.dataset.libelles),
                    datasets: [{
                        label: "Chiffre d'affaires HT (MAD)",
                        data: JSON.parse(mois.dataset.valeurs),
                        backgroundColor: MARINE,
                        hoverBackgroundColor: ANIS,
                        borderRadius: { topLeft: 6, topRight: 6 },
                        borderSkipped: 'bottom',
                        maxBarThickness: 48
                    }]
                },
                options: {
                    plugins: {
                        legend: { display: false },
                        tooltip: { callbacks: { label: function (c) { return formatMad(c.parsed.y); } } }
                    },
                    layout: { padding: { top: 22 } },
                    scales: { x: { grid: { display: false } }, y: { beginAtZero: true, grace: '12%', ticks: { callback: function (v) { return new Intl.NumberFormat('fr-FR').format(v); } } } }
                }
            });
        }
        var cats = document.getElementById('graphiqueCategories');
        if (cats) {
            new Chart(cats, {
                type: 'doughnut',
                data: {
                    labels: JSON.parse(cats.dataset.libelles),
                    datasets: [{ data: JSON.parse(cats.dataset.valeurs), backgroundColor: PALETTE, borderWidth: 2 }]
                },
                options: {
                    plugins: {
                        legend: { position: 'bottom' },
                        tooltip: { callbacks: { label: function (c) { return c.label + ' : ' + formatMad(c.parsed); } } }
                    }
                }
            });
        }
    }
})();
