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
     * @post alla conferma del form, la vista invoca it.unisa.diem.oop.controller.DocenteController#salvaDocente con i dati inseriti.
     *
     * @see it.unisa.diem.oop.controller.DocenteController#salvaDocente
     */
    void apriFormDocente(Docente docenteDaModificare);
    
    /*!
    * @brief Mostra un messaggio di errore all'interno del form docente aperto.
    *
    * @param[in] messaggio descrizione del campo o del vincolo violato.
    *
    * @pre il form è stato aperto tramite apriFormDocente
    * @post alla successiva visualizzazione il form mostra messaggio e mantiene i dati digitati.
    */
    void mostraErroreForm(String messaggio);
}

