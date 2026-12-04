/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.service.GestioneDocenti;
import it.unisa.diem.oop.exception.DominioException;
/*!
 * @brief Gestisce le interazioni della sezione Docenti delegando la logica a GestioneDocenti.
 *
 * Responsabilità: elenco ordinato, ricerca, ripristino filtri, apertura del
 * form di inserimento/modifica tramite VistaDocenti, salvataggio, conferma ed
 * esecuzione della cancellazione. Dipende solo dalle interfacce VistaDocenti e
 * VistaMessaggi, non da JavaFX.
 *
 * @invariant gestioneDocenti != null && vistaMessaggi != null && vista != null
 *
 * @see it.unisa.diem.oop.service.GestioneDocenti
 * @see it.unisa.diem.oop.controller.VistaDocenti
 * @see it.unisa.diem.oop.controller.VistaMessaggi
 */

public class DocenteController {
    
    /// @brief Servizio con la logica applicativa sui docenti. 
    private final GestioneDocenti gestioneDocenti;
    /// @brief Canale per errori, informazioni e conferme verso l'utente. 
    private final VistaMessaggi vistaMessaggi;
    /// @brief Vista della sezione Docenti. 
    private final VistaDocenti vista;
    
    /*!
     * @brief Crea il controller collegandolo al servizio e alle viste.
     *
     * @param[in] gestioneDocenti servizio docenti.
     * @param[in] vistaMessaggi   vista per i messaggi all'utente.
     * @param[in] vista           vista della sezione Docenti.
     *
     * @pre  tutti i parametri != null
     */
    public DocenteController(GestioneDocenti gestioneDocenti, VistaMessaggi vistaMessaggi, VistaDocenti vista) {
        this.gestioneDocenti = gestioneDocenti;
        this.vistaMessaggi = vistaMessaggi;
        this.vista = vista;
    }
    
    /*!
     * @brief Mostra nella vista l'elenco dei docenti ordinato per cognome e nome.
     * 
     * @see it.unisa.diem.oop.service.GestioneDocenti#elencaOrdinati()
     */
    public void caricaDocenti() {
        vista.mostraDocenti(gestioneDocenti.elencaOrdinati());
    }
    
    /*!
     * @brief Esegue la ricerca per cognome e/o e-mail.
     *
     * @param[in] cognome filtro sul cognome, eventualmente vuoto.
     * @param[in] email   filtro sull'e-mail, eventualmente vuoto.
     *
     * @post la vista mostra i docenti che soddisfano i filtri, ordinati per cognome e nome.
     *
     * @see it.unisa.diem.oop.service.GestioneDocenti#cerca
     */
    public void cercaDocenti(String cognome, String email) {
        vista.mostraDocenti(gestioneDocenti.cerca(cognome, email));
    }
    
    /*!
     * @brief Azzera i filtri e mostra di nuovo l'elenco completo.
     * 
     * @see it.unisa.diem.oop.controller.VistaDocenti#pulisciFiltri()
     */
    public void ripristinaFiltri() {
        vista.pulisciFiltri();
        caricaDocenti();    
    }
    
    /*!
     * @brief Apre il form vuoto per l'inserimento di un nuovo docente.
     * 
     * @see it.unisa.diem.oop.controller.VistaDocenti#apriFormDocente
     */
    public void apriFormInserimento() {
        vista.apriFormDocente(null);
    }
    
    /*!
     * @brief Apre il form precompilato per la modifica del docente selezionato.
     *
     * @param[in] docenteSelezionato docente selezionato in tabella, oppure null se nessuno.
     *
     * @post se docenteSelezionato è null viene mostrato un errore; altrimenti il form è aperto e precompilato.
     */
    public void apriFormModifica(Docente docenteSelezionato) {
         if (docenteSelezionato == null) {
            vistaMessaggi.mostraErrore("Selezionare un docente dalla tabella.");
            return;
        }
        vista.apriFormDocente(docenteSelezionato);
    }

    /*!
     * @brief Chiede conferma e cancella il docente selezionato.
     *
     * @param[in] docenteSelezionato docente da cancellare, oppure null se nessuno.
     *
     * @post se l'utente conferma e l'operazione è consentita, il docente è rimosso e la tabella aggiornata;
     *       altrimenti viene mostrato il motivo del rifiuto.
     *
     * @see it.unisa.diem.oop.service.GestioneDocenti#cancella
     */
    public void cancellaDocente(Docente docenteSelezionato) {
        if (docenteSelezionato == null) {
            vistaMessaggi.mostraErrore("Selezionare un docente dalla tabella.");
            return;
        }
        String email = docenteSelezionato.getEmail();
        // controllo anticipato: inutile chiedere conferma per un'operazione che verrebbe rifiutata
        if (gestioneDocenti.hasPrenotazioniAttive(email)) {
            vistaMessaggi.mostraErrore("Impossibile cancellare il docente " + email + ": ha prenotazioni in corso o future.");
            return;
        }
        if (!vistaMessaggi.chiediConferma("Cancellazione docente",
                "Confermi la cancellazione del docente " + docenteSelezionato.getCognome() + " "
                + docenteSelezionato.getNome() + " (" + email + ")?"))
            return;
        try {
            gestioneDocenti.cancella(email);
            notificaAggiornamentoVista();
            vistaMessaggi.mostraInfo("Docente " + email + " cancellato.");
        } catch (DominioException e) {
            vistaMessaggi.mostraErrore(e.getMessage());
        }
    }

    /*!
     * @brief Crea il docente dai dati del form e lo inserisce o lo modifica.
     *
     * @param[in] emailOriginale e-mail del docente in modifica, oppure null per un inserimento.
     * @param[in] nome           nome digitato.
     * @param[in] cognome        cognome digitato.
     * @param[in] email          e-mail digitata.
     *
     * @post in caso di successo l'archivio è aggiornato e la tabella riordinata;
     *       in caso di errore l'archivio è invariato e viene mostrato il motivo.
     *
     * @see it.unisa.diem.oop.service.GestioneDocenti#inserisci
     * @see it.unisa.diem.oop.service.GestioneDocenti#modifica
     */
    public boolean salvaDocente(String emailOriginale, String nome, String cognome, String email) {
        try {
            Docente docente = new Docente(email, nome, cognome);
            if (emailOriginale == null) gestioneDocenti.inserisci(docente);
            else gestioneDocenti.modifica(emailOriginale, docente);
            notificaAggiornamentoVista();
            vistaMessaggi.mostraInfo(emailOriginale == null ? "Docente " + docente.getEmail() + " inserito."
                                                            : "Docente " + docente.getEmail() + " modificato.");
            return true;
        } catch (DominioException e) {
            vista.mostraErroreForm(e.getMessage());
            return false;
        }
    }

    /*!
     * @brief Ricarica la tabella dopo un'operazione andata a buon fine.
     */
    private void notificaAggiornamentoVista() {
        ripristinaFiltri(); 
    }
}
