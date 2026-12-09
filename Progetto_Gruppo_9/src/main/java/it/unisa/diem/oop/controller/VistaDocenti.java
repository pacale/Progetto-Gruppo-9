/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

import java.util.List;
import it.unisa.diem.oop.model.Docente;

/*!
 * @brief Operazioni della vista Docenti invocate da DocenteController.
 *
 * @see it.unisa.diem.oop.controller.DocenteController
 * @see it.unisa.diem.oop.view.DocentiPanel
 */
public interface VistaDocenti {

    /*!
     * @brief Sostituisce il contenuto della tabella con l'elenco fornito, nell'ordine ricevuto.
     * 
     * @param[in] docenti docenti da visualizzare (già ordinati per cognome e nome).
     * 
     * @pre  docenti != null
     * 
     * @post la tabella mostra esattamente gli elementi di docenti, nello stesso ordine.
     */
    void mostraDocenti(List<Docente> docenti);

    /*!
     * @brief Svuota i campi di ricerca della sezione.
     * 
     * @post i campi cognome ed e-mail sono vuoti.
     */
    void pulisciFiltri();

    /*!
     * @brief Apre il form di inserimento o di modifica di un docente.
     *
     * @param[in] docenteDaModificare docente da precompilare, oppure null per un nuovo inserimento.
     *
     * @pre  nessuna.
     *
     * @post il form è aperto: precompilato con i dati di docenteDaModificare se non è null, con campi vuoti altrimenti.
     * @post alla conferma del form la vista invoca DocenteController#salvaDocente passando come emailOriginale
     *       l'e-mail di docenteDaModificare (null per un inserimento) e i testi digitati;
     *       se salvaDocente restituisce true il form si chiude, se restituisce false resta aperto con i campi compilati.
     *
     * @see it.unisa.diem.oop.controller.DocenteController#salvaDocente
     * @see #mostraErroreForm(String)
     */
    void apriFormDocente(Docente docenteDaModificare);
    
    /*!
     * @brief Mostra un messaggio di errore all'interno del form docente aperto.
     *
     * @param[in] messaggio testo dell'errore da mostrare all'utente.
     *
     * @pre  il form è stato aperto tramite apriFormDocente(Docente) e non è stato chiuso
     * @pre  messaggio != null
     *
     * @post il form resta aperto, mostra messaggio e mantiene i dati digitati.
     */
    void mostraErroreForm(String messaggio);
}

