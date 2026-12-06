/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

import java.util.List;
import it.unisa.diem.oop.model.Aula;

/*!
 * @brief Operazione della vista Ricerca disponibilità invocata da PrenotazioneController.
 *
 * @see it.unisa.diem.oop.controller.PrenotazioneController#cercaAuleDisponibili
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
     * @post la tabella mostra esattamente gli elementi di auleDisponibili.
     */
    void mostraAuleDisponibili(List<Aula> auleDisponibili);
    
    /*!
     * @brief Svuota tutti i filtri (aula, docente, data, fascia oraria).
     */
    void pulisciFiltri();
}

