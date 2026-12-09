package it.unisa.diem.oop.controller;

import java.util.List;
import it.unisa.diem.oop.model.Aula;

/**
 * @brief Contratto della vista Ricerca disponibilità, usato da PrenotazioneController.
 *
 * Il controller non dipende dall'implementazione grafica (JavaFX): chiama solo
 * i metodi di questa interfaccia.
 *
 * @see PrenotazioneController#cercaAuleDisponibili
 * @see PrenotazioneController#ripristinaFiltriDisponibilita()
 * @see it.unisa.diem.oop.view.DisponibilitaPanel
 */
public interface VistaDisponibilita {

    /*!
     * @brief Aggiorna la tabella dei risultati con le aule libere trovate.
     * 
     * @param[in] auleDisponibili aule libere nella data e fascia oraria cercate.
     * 
     * @pre  auleDisponibili != null
     * 
     * @post la tabella mostra gli elementi di auleDisponibili, nello stesso ordine;
     *       se la lista è vuota la tabella è vuota.
     * @post la lista passata non viene modificata.
     */
    void mostraAuleDisponibili(List<Aula> auleDisponibili);
    
    /**
     * @brief Svuota i campi di ricerca della sezione (data, fascia oraria, capienza minima).
     *
     * @pre  nessuna.
     *
     * @post i campi di ricerca della vista sono vuoti.
     */
    void pulisciFiltri();
}

