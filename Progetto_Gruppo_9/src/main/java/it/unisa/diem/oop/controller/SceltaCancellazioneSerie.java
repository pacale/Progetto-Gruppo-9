/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

/**
 * @author francesco cioffi
 */

/*!
 * @brief Risposta dell'utente quando cancella un'occorrenza di una serie ricorrente.
 *
 * @invariant descrizione != null per ogni valore
 *
 * @see it.unisa.diem.oop.controller.VistaPrenotazioni#chiediModalitaCancellazioneSerie
 * @see it.unisa.diem.oop.controller.PrenotazioneController#cancellaPrenotazione
 */
public enum SceltaCancellazioneSerie {

    SOLO_OCCORRENZA("Solo questa occorrenza"),                        ///< Cancella solo l'occorrenza selezionata.
    OCCORRENZE_SUCCESSIVE("Questa e tutte le occorrenze successive"), ///< Cancella l'occorrenza e le successive della serie.
    ANNULLA("Annulla");                                               ///< Nessuna cancellazione.

    /// @brief Testo del pulsante mostrato nel dialogo.
    private final String descrizione;

    /*!
     * @brief Costruttore privato dell'enum: associa il testo del pulsante al valore.
     * 
     * @param[in] descrizione testo da mostrare all'utente.
     * 
     * @pre  descrizione != null
     */
    private SceltaCancellazioneSerie(String descrizione) {
        this.descrizione = descrizione;
    }
    
    /*!
     * @brief Restituisce il testo del pulsante associato alla scelta.
     *
     * @return testo da mostrare all'utente nel dialogo di cancellazione.
     */
    public String getDescrizione() {
        return descrizione;
    }
}