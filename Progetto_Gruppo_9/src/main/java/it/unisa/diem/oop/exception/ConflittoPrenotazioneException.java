
package it.unisa.diem.oop.exception;

import java.time.LocalDate;

/**
 * @brief Segnala che una prenotazione candidata si sovrappone a una già registrata.
 *
 * Oltre al messaggio, conserva la prima data in cui si verifica il conflitto
 * e la risorsa coinvolta (aula o docente), così che il controller possa
 * costruire un messaggio preciso. Per le serie ricorrenti il conflitto su una
 * sola occorrenza provoca il rifiuto dell'intera serie.
 *
 * @invariant dataConflitto != null
 * @invariant risorsaInConflitto != null && !risorsaInConflitto.isEmpty()
 *
 * @see it.unisa.diem.oop.model.Prenotazione#confliggeCon(it.unisa.diem.oop.model.Prenotazione)
 */
public class ConflittoPrenotazioneException extends DominioException {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /// @brief Prima data (in ordine cronologico) in cui si verifica la sovrapposizione. 
    private final LocalDate dataConflitto;

    /// @brief Descrizione della risorsa contesa (es. "Aula P3" o "Docente m.rossi@unisa.it"). 
    private final String risorsaInConflitto;

    /*!
     * @brief Costruisce l'eccezione con i dettagli del conflitto.
     * 
     * @param[in] messaggio          descrizione in italiano del conflitto.
     * @param[in] dataConflitto      prima data in cui si verifica la sovrapposizione.
     * @param[in] risorsaInConflitto aula o docente su cui si verifica la sovrapposizione.
     * 
     * @pre  messaggio != null && !messaggio.isEmpty() && dataConflitto != null && risorsaInConflitto != null && !risorsaInConflitto.isEmpty()
     * @post getMessage().equals(messaggio)
     * @post getDataConflitto().equals(dataConflitto)
     * @post getRisorsaInConflitto().equals(risorsaInConflitto)
     */
    public ConflittoPrenotazioneException(String messaggio, LocalDate dataConflitto, String risorsaInConflitto) {
        super(messaggio);
        this.dataConflitto = dataConflitto;
        this.risorsaInConflitto = risorsaInConflitto;
    }

    /**
     * @brief Restituisce la prima data in cui si verifica il conflitto.
     * @return data del primo conflitto, mai null.
     */
    public LocalDate getDataConflitto() {
        return dataConflitto;
    }

    /**
     * @brief Restituisce la risorsa (aula o docente) su cui si verifica il conflitto.
     * @return descrizione della risorsa in conflitto, mai null.
     */
    public String getRisorsaInConflitto() {
        return risorsaInConflitto;
    }
}
