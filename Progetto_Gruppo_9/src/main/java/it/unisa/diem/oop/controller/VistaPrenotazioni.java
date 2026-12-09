/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

import java.util.List;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;

/*!
 * @brief Operazioni della vista Prenotazioni invocate da PrenotazioneController.
 *
 * @see it.unisa.diem.oop.controller.PrenotazioneController
 * @see it.unisa.diem.oop.view.PrenotazioniPanel
 */
public interface VistaPrenotazioni {

    /*!
     * @brief Sostituisce il contenuto della tabella con le prenotazioni fornite.
     * 
     * @param[in] prenotazioni prenotazioni da visualizzare, già in ordine cronologico.
     * 
     * @pre  prenotazioni != null
     */
    void mostraPrenotazioni(List<Prenotazione> prenotazioni);

    /*!
     * @brief Aggiorna le voci dei selettori di filtro per aula e docente.
     *
     * @param[in] aule    aule attualmente in archivio.
     * @param[in] docenti docenti attualmente in archivio.
     *
     * @pre  aule != null && docenti != null
     */
    void aggiornaSelettoriFiltro(List<Aula> aule, List<Docente> docenti);

    /*!
     * @brief Svuota tutti i filtri (aula, docente, intervallo di date, fascia oraria).
     */
    void pulisciFiltri();

    /*!
     * @brief Chiede all'utente come cancellare un'occorrenza appartenente a una serie.
    *
    * @param[in] prenotazione occorrenza selezionata.
    *
    * @pre  prenotazione != null && prenotazione.isRicorrente()
    *
    * @post la vista non modifica prenotazione né l'archivio.
    *
    * @return la scelta dell'utente (SOLO_OCCORRENZA, OCCORRENZE_SUCCESSIVE oppure ANNULLA),
    *         mai null; ANNULLA se l'utente chiude il dialogo senza scegliere.
    *
     * @see it.unisa.diem.oop.controller.SceltaCancellazioneSerie
     */
    SceltaCancellazioneSerie chiediModalitaCancellazioneSerie(Prenotazione prenotazione);

    /*!
     * @brief Apre il form di inserimento di una nuova prenotazione.
     *
     * @param[in] aule    aule selezionabili nel form.
     * @param[in] docenti docenti selezionabili nel form.
     *
     * @pre  aule != null && docenti != null, senza elementi null
     * @pre  !aule.isEmpty() && !docenti.isEmpty()
     *
     * @post il form è aperto con campi vuoti e con aule e docenti come voci selezionabili.
     * @post alla conferma del form la vista invoca PrenotazioneController#salvaPrenotazione passando
     *       l'aula e il docente scelti (null se nessuno), il tipo di attività, la denominazione,
     *       la data, i testi di ora inizio e ora fine, il flag di ricorrenza e la data di termine;
     *       se salvaPrenotazione restituisce true il form si chiude, se restituisce false resta aperto
     *       con i campi compilati.
     * @post le liste passate non vengono modificate.
     *
     * @see it.unisa.diem.oop.controller.PrenotazioneController#salvaPrenotazione
     * @see #mostraErroreForm
     */
    void apriFormPrenotazione(List<Aula> aule, List<Docente> docenti);
   
    /*!
     * @brief Mostra un messaggio di errore all'interno del form prenotazione aperto.
     *
     * @param[in] messaggio testo dell'errore da mostrare all'utente.
     *
     * @pre  il form è stato aperto tramite apriFormPrenotazione(List, List) e non è stato chiuso
     * @pre  messaggio != null
     *
     * @post il form resta aperto, mostra messaggio e mantiene i dati digitati.
     */
    void mostraErroreForm(String messaggio);
}
