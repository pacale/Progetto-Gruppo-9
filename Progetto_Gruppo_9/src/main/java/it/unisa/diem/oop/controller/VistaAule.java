/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

import java.util.List;
import it.unisa.diem.oop.model.Aula;
/**
 * @author francesco cioffi
 */

/*!
 * @brief Operazioni della vista Aule invocate da AulaController.
 *
 * @see it.unisa.diem.oop.controller.AulaController
 * @see it.unisa.diem.oop.view.AulePanel
 */

public interface VistaAule {
    
    /*!
     * @brief Sostituisce il contenuto della tabella con l'elenco fornito.
     * 
     * @param[in] aule aule da visualizzare.
     * 
     * @pre  aule != null
     * 
     * @post la tabella mostra esattamente gli elementi di aule.
     */
    void mostraAule(List<Aula> aule);
    
    /*!
     * @brief Svuota i campi di ricerca della sezione.
     * 
     * @post i campi nome, codice e capienza minima sono vuoti.
     */
    void pulisciFiltri();
    
    /*!
     * @brief Apre il form di inserimento o di modifica di un'aula.
     *
     * @param[in] aulaDaModificare aula da precompilare, oppure null per un nuovo inserimento.
     *
     * @post alla conferma del form, la vista invoca it.unisa.diem.oop.controller.AulaController#salvaAula con i dati inseriti.
     *
     * @see it.unisa.diem.oop.controller.AulaController#salvaAula
     */
    void apriFormAula(Aula aulaDaModificare);
    
    /*!
     * @brief Mostra un messaggio di errore all'interno del form aula aperto.
    *
    * @param[in] messaggio descrizione del campo o del vincolo violato.
    *
    * @pre il form è stato aperto tramite apriFormAula
    * @post alla successiva visualizzazione il form mostra messaggio e mantiene i dati digitati.
    */
    void mostraErroreForm(String messaggio);
}
