/**
 * @file FileArchivioRepository.java
 * @brief Implementazione della persistenza tramite serializzazione binaria su file.
 *
 * Garantisce la scrittura atomica mediante file temporaneo per evitare corruzioni
 * in caso di errori di I/O (NFR3).
 * @author Gruppo 18 Damiano Calabrese
 * @date 2026-30-11
 * @version 2.0
 */

package com.mycompany.aulaflow_gruppo_18.persistence;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.ArchivioDati;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * @brief Implementazione della persistenza tramite serializzazione binaria su file.
 * @invariant percorsoFile != null && !percorsoFile.trim().isEmpty()
 */
public class FileArchivioRepository implements ArchivioRepository {
    
     private final String percorsoFile; ///< Percorso su file system dell'archivio binario.

    /**
     * @brief Costruisce il repository associato a uno specifico percorso file.
     * @param[in] percorsoFile Percorso del file su cui salvare e da cui caricare i dati.
     * @pre percorsoFile != null && !percorsoFile.trim().isEmpty()
     */
    public FileArchivioRepository(String percorsoFile) {
        if (percorsoFile == null || percorsoFile.trim().isEmpty()) {
            throw new IllegalArgumentException("Il percorso del file non può essere nullo o vuoto.");
        }
        this.percorsoFile = percorsoFile.trim();
    } 
    /**
     * @brief Salva l'archivio su file in modo atomico tramite file temporaneo (NFR3).
     * @param[in] archivio Archivio dati da serializzare.
     * @throws AulaFlowException In caso di errore di scrittura su disco.
     * @pre archivio != null
     * @post Il file di destinazione contiene l'archivio aggiornato senza stati parziali.
     * @see carica()
     */
    @Override
    public void salva(ArchivioDati archivio) throws AulaFlowException {
        if (archivio == null) {
            throw new AulaFlowException("Impossibile salvare un archivio dati nullo.");
        }
        File destinazione = new File(percorsoFile);
        
        File temporaneo = new File(percorsoFile + ".tmp");

        try {
            if (destinazione.getParentFile() != null) {
                destinazione.getParentFile().mkdirs();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(temporaneo))) {
                oos.writeObject(archivio);
            }
            
                        Files.move(temporaneo.toPath(), destinazione.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
           
            temporaneo.delete();
           
            throw new AulaFlowException("Errore durante il salvataggio dell'archivio su file.", e);
        }
    }
    
    /**
     * @brief Carica l'archivio dal file configurato; se inesistente restituisce un archivio vuoto.
     * @return ArchivioDati caricato dal file.
     * @throws AulaFlowException Se il file risulta corrotto o incompatibile.
     * @post Restituisce un ArchivioDati non nullo.
     * @see salva(ArchivioDati)
     */
    @Override
    public ArchivioDati carica() throws AulaFlowException {
       
        File sorgente = new File(percorsoFile);

        if (!sorgente.exists()) {
          
            return new ArchivioDati();
        }
          try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(sorgente))) {
           
              Object letto = ois.readObject();
           
            if (!(letto instanceof ArchivioDati)) {
                
                throw new AulaFlowException("Il file dell'archivio non contiene dati validi.");
            }
            return (ArchivioDati) letto;
       
          } catch (IOException | ClassNotFoundException | ClassCastException e) {
            
              throw new AulaFlowException("Errore durante il caricamento dell'archivio: file corrotto o illeggibile.", e);
        }
   
    
    
    
    }
    
    
    
    
    
    
    

   
}