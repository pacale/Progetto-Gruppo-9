package it.unisa.diem.oop.controller;

import java.util.List;
import it.unisa.diem.oop.model.Aula;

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
     * @pre  aule != null, senza elementi null
     * 
     * @post la tabella mostra gli elementi di aule nello stesso ordine; se la lista è vuota la tabella è vuota.
     * @post la lista passata non viene modificata.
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
     * @pre  nessuna.
     *
     * @post il form è aperto: precompilato con i dati di aulaDaModificare se non è null, con campi vuoti altrimenti.
     * @post alla conferma del form la vista invoca AulaController#salvaAula passando come codiceOriginale
     *       il codice di aulaDaModificare (null per un inserimento) e i testi digitati;
     *       se salvaAula restituisce true il form si chiude, se restituisce false resta aperto con i campi compilati.
     *
     * @see #mostraErroreForm
     * @see it.unisa.diem.oop.controller.AulaController#salvaAula
     */
    void apriFormAula(Aula aulaDaModificare);
    
    /*!
     * @brief Mostra un messaggio di errore all'interno del form aula aperto.
     *
     * @param[in] messaggio testo dell'errore da mostrare all'utente.
     *
     * @pre  il form è stato aperto tramite apriFormAula(Aula) e non è stato chiuso
     * @pre  messaggio != null
     *
     * @post il form resta aperto, mostra messaggio e mantiene i dati digitati.
     */
    void mostraErroreForm(String messaggio);
}
