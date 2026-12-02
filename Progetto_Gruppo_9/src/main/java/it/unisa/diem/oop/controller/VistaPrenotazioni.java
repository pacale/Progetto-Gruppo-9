/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

/**
 * @author francesco cioffi
 */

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
     * @brief Svuota tutti i filtri (aula, docente, data, fascia oraria).
     */
    void pulisciFiltri();

    /*!
     * @brief Chiede all'utente come cancellare un'occorrenza appartenente a una serie.
     *
     * @param[in] prenotazione occorrenza selezionata.
     *
     * @pre  prenotazione != null && prenotazione.isRicorrente()
     *
     * @return la scelta dell'utente; ANNULLA se chiude il dialogo.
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
     * @pre  !aule.isEmpty() && !docenti.isEmpty()
     * 
     * @post alla conferma del form, la vista invoca it.unisa.diem.oop.controller.PrenotazioneController#salvaPrenotazione.
     *
     * @see it.unisa.diem.oop.controller.PrenotazioneController#salvaPrenotazione
     */
    void apriFormPrenotazione(List<Aula> aule, List<Docente> docenti);
    
    /*!
     * @brief Mostra un messaggio di errore all'interno del form prenotazione aperto.
    *
    * @param[in] messaggio descrizione del campo o del vincolo violato.
    *
    * @pre il form è stato aperto tramite apriFormPrenotazione
    * @post alla successiva visualizzazione il form mostra messaggio e mantiene i dati digitati.
    */
    void mostraErroreForm(String messaggio);
}
