/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

/**
 * @author francesco cioffi
 */

/**
 * @brief Operazioni di dialogo con l'utente usate da tutti i controller.
 *
 * Disaccoppia i controller da JavaFX: nei test JUnit si può fornire
 * un'implementazione fittizia che registra i messaggi o risponde sempre "sì"
 * alle conferme (V9).
 *
 * @see it.unisa.diem.oop.view.MainFrame
 */

public interface VistaMessaggi {
    
    /**
     * @brief Mostra un messaggio di errore all'utente.
     * 
     * @param[in] messaggio testo dell'errore in italiano.
     * 
     * @pre  messaggio != null
     * 
     * @post l'utente ha visualizzato il messaggio (chiamata bloccante finché non viene chiuso).
     */
    void mostraErrore(String messaggio);
    
    /**
     * @brief Mostra un messaggio informativo.
     * 
     * @param[in] messaggio testo informativo in italiano.
     * 
     * @pre  messaggio != null
     */
    void mostraInfo(String messaggio);
    
    /**
     * @brief Chiede all'utente di confermare un'operazione.
     *
     * @param[in] titolo    titolo della finestra di conferma.
     * @param[in] messaggio domanda da porre all'utente.
     *
     * @pre  titolo != null && messaggio != null
     *
     * @return true se l'utente conferma, false se annulla o chiude la finestra.
     */
    boolean chiediConferma(String titolo, String messaggio);
}
