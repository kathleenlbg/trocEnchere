const form = document.getElementById("form-mes-filtres");

if (form) {
    const radioAchats = document.getElementById("radio-achats");
    const selectAchats = document.getElementById("select-achats");
    const selectVentes = document.getElementById("select-ventes");

    function mettreAJourMenus() {
        selectAchats.disabled = !radioAchats.checked;
        selectVentes.disabled = radioAchats.checked;
    }

    mettreAJourMenus();

    form.addEventListener("change", () => {
        mettreAJourMenus();
        form.requestSubmit();
    });
}