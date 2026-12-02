/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.view;

import it.unisa.diem.oop.controller.AulaController;
import it.unisa.diem.oop.controller.VistaAule;
import it.unisa.diem.oop.model.Aula;
import java.io.IOException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;


/**
 *
 * @author francesco cioffi
 */
public class AulaPanel extends VBox implements VistaAule {
    
    @FXML private TextField campoNome;
    @FXML private TextField campoCodice;
    @FXML private TextField campoCapienzaMin;
    @FXML private TableView<Aula> tabellaAule;
    @FXML private TableColumn<Aula, String>  colCodice;
    @FXML private TableColumn<Aula, String>  colNome;
    @FXML private TableColumn<Aula, String>  colEdificio;
    @FXML private TableColumn<Aula, Integer> colPiano;
    @FXML private TableColumn<Aula, Integer> colCapienza;
    
    private AulaController controller;
    
    public AulaPanel() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AulaPanel.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare AulePanel.fxml", e);
        }
    }
    
    @FXML
    private void initialize() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
    }
    
    public void setController(AulaController controller) {
        this.controller = controller;
    }

    public Aula getAulaSelezionata() {
        return tabellaAule.getSelectionModel().getSelectedItem();
    }

    //gestori degli eventi (agganciati dall'FXML)
    @FXML private void onCerca(){
        controller.cercaAule(campoNome.getText(), campoCodice.getText(), campoCapienzaMin.getText());
    }
    @FXML private void onRipristina(){ 
        controller.ripristinaFiltri(); 
    }
    @FXML private void onInserisci(){ 
        controller.apriFormInserimento(); 
    }
    @FXML private void onModifica(){ 
        controller.apriFormModifica(getAulaSelezionata()); 
    }
    @FXML private void onCancella(){ 
        controller.cancellaAula(getAulaSelezionata()); 
    }

    //VistaAule: metodi chiamati dal controller
    @Override
    public void mostraAule(List<Aula> aule) {
        tabellaAule.setItems(FXCollections.observableArrayList(aule));
    }
    
    public void mostraErroreForm(String messaggio){
        
    }

    @Override
    public void pulisciFiltri() {
        campoNome.clear();
        campoCodice.clear();
        campoCapienzaMin.clear();
    }

    @Override
    public void apriFormAula(Aula aulaDaModificare) {
        // da implementare con AulaFormDialog
    }
}
    
